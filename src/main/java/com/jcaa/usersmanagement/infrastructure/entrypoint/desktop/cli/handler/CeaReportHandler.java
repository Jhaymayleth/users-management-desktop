package com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.handler;

import com.jcaa.usersmanagement.application.port.in.CeaQueryUseCase;
import com.jcaa.usersmanagement.application.port.out.EmailSenderPort;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRequest;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRow;
import com.jcaa.usersmanagement.application.service.ExportReportService;
import com.jcaa.usersmanagement.application.service.dto.export.ExportedReport;
import com.jcaa.usersmanagement.application.service.dto.export.ReportData;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryId;
import com.jcaa.usersmanagement.domain.model.EmailDestinationModel;
import com.jcaa.usersmanagement.infrastructure.entrypoint.desktop.cli.io.ConsoleIO;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Handler del menú de la Unidad 4: ejecuta una consulta del CEA, la exporta en
 * el formato elegido (Strategy) y notifica por correo sin exponer credenciales.
 *
 * <p>Si falla la base remota se informa y se vuelve al menú. Si falla el correo,
 * el archivo exportado se conserva y se muestran por separado el resultado de la
 * exportación y el estado de la notificación.</p>
 */
public final class CeaReportHandler implements OperationHandler {

  private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
  private static final Path DIRECTORIO_REPORTES = Path.of("reports");

  private final CeaQueryUseCase ceaQueryUseCase;
  private final ExportReportService exportReportService;
  private final EmailSenderPort emailSender;
  private final String correoDestino;
  private final ConsoleIO console;

  public CeaReportHandler(
      final CeaQueryUseCase ceaQueryUseCase,
      final ExportReportService exportReportService,
      final EmailSenderPort emailSender,
      final String correoDestino,
      final ConsoleIO console) {
    this.ceaQueryUseCase = ceaQueryUseCase;
    this.exportReportService = exportReportService;
    this.emailSender = emailSender;
    this.correoDestino = correoDestino;
    this.console = console;
  }

  @Override
  public void handle() {
    console.println("  Consultas del CEA (modelo relacional trabajado en BD):");
    for (final CeaQueryId id : CeaQueryId.values()) {
      console.printf("    [%d] %d. %s%n", id.numero(), id.numero(), id.enunciado());
    }

    final int opcion = console.readInt("\n  Consulta (3, 5, 6, 7 o 16): ");
    final CeaQueryId consulta = resolver(opcion);
    if (consulta == null) {
      console.println("  Consulta inválida. Volviendo al menú.");
      return;
    }

    final CeaQueryRequest request = construirRequest(consulta);
    final List<CeaQueryRow> filas;
    try {
      filas = ceaQueryUseCase.execute(request);
    } catch (final RuntimeException exception) {
      console.println("  Fallo de la base remota: " + exception.getMessage());
      console.println("  No se generó ningún archivo. Volviendo al menú.");
      return;
    }

    imprimirResultado(filas);
    exportarYNotificar(consulta, filas);
  }

  private CeaQueryId resolver(final int opcion) {
    for (final CeaQueryId id : CeaQueryId.values()) {
      if (id.numero() == opcion) {
        return id;
      }
    }
    return null;
  }

  private CeaQueryRequest construirRequest(final CeaQueryId consulta) {
    return switch (consulta) {
      case PRODUCTOS_CON_MARCA ->
          CeaQueryRequest.withText(consulta, console.readRequired("  Marca a filtrar: "));
      case PRODUCTOS_POR_AGOTARSE, PROVEEDORES_POR_AGOTARSE ->
          CeaQueryRequest.withNumber(consulta, console.readInt("  Umbral de stock: "));
      default -> CeaQueryRequest.of(consulta);
    };
  }

  private void imprimirResultado(final List<CeaQueryRow> filas) {
    if (filas.isEmpty()) {
      console.println("  La consulta no devolvió registros.");
      return;
    }
    console.println("  " + String.join(" | ", filas.get(0).columnas()));
    filas.forEach(fila -> console.println("  " + String.join(" | ", fila.valores())));
    console.println("  Registros: " + filas.size());
  }

  private void exportarYNotificar(final CeaQueryId consulta, final List<CeaQueryRow> filas) {
    final List<String> columnas = filas.isEmpty() ? List.of() : filas.get(0).columnas();
    final List<List<String>> valores = filas.stream().map(CeaQueryRow::valores).toList();
    final ReportData datos = new ReportData(consulta.enunciado(), columnas, valores);
    final String formato = console.readRequired("  Formato (JSON/EXCEL/PDF): ").toUpperCase();

    final ExportedReport exportado;
    try {
      exportado = exportReportService.export(datos, formato);
      Files.createDirectories(DIRECTORIO_REPORTES);
      Files.write(DIRECTORIO_REPORTES.resolve(exportado.fileName()), exportado.content());
    } catch (final IOException | RuntimeException exception) {
      console.println("  Exportación FALLIDA: " + exception.getMessage());
      return;
    }

    final Path ruta = DIRECTORIO_REPORTES.resolve(exportado.fileName());
    console.println("  Exportación OK: " + ruta.toAbsolutePath());
    console.println("  Formato: " + formato + " | Registros: " + exportado.registros());

    final String responder = console.readOptional("  ¿Notificar por correo? (s/n): ");
    if (!responder.equalsIgnoreCase("s")) {
      return;
    }
    final String fecha = LocalDateTime.now().format(FECHA);
    final String cuerpo = String.format(
        "<p>Consulta: %s</p><p>Fecha: %s</p><p>Formato: %s</p><p>Registros: %d</p>",
        consulta.enunciado(), fecha, formato, exportado.registros());
    try {
      emailSender.send(new EmailDestinationModel(
          correoDestino, "Docente", "Reporte generado - " + consulta.numero(), cuerpo));
      console.println("  Notificación ENVIADA a " + correoDestino);
    } catch (final RuntimeException exception) {
      console.println("  Notificación FALLIDA: " + exception.getMessage());
      console.println("  El archivo " + ruta.toAbsolutePath() + " se conserva igualmente.");
    }
  }
}
