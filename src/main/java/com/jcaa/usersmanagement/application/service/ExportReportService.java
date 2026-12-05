package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.application.service.dto.export.ExportedReport;
import com.jcaa.usersmanagement.application.service.dto.export.ReportData;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/**
 * Servicio de aplicación que selecciona la estrategia de exportación según el formato.
 * La lógica del negocio no conoce las librerías JSON, POI ni OpenPDF.
 */
public final class ExportReportService {

  private static final DateTimeFormatter Sello = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");

  private final List<ReportExporter> exporters;

  public ExportReportService(final List<ReportExporter> exporters) {
    this.exporters = List.copyOf(Objects.requireNonNull(exporters, "exporters"));
  }

  public ExportedReport export(final ReportData data, final String formato) {
    Objects.requireNonNull(data, "data");
    final ReportExporter exporter = exporters.stream()
        .filter(candidate -> candidate.format().equalsIgnoreCase(formato))
        .findFirst()
        .orElseThrow(() -> new IllegalArgumentException("Formato no soportado: " + formato));
    final byte[] contenido = exporter.export(data);
    final String nombre = String.format(Locale.ROOT, "reporte_%s_%s.%s",
        slug(data.consulta()), LocalDateTime.now().format(Sello), exporter.extension());
    return new ExportedReport(nombre, contenido, data.cantidadRegistros());
  }

  private String slug(final String texto) {
    return texto.toLowerCase(Locale.ROOT)
        .replaceAll("[^a-z0-9]+", "_")
        .replaceAll("^_|_$", "");
  }
}
