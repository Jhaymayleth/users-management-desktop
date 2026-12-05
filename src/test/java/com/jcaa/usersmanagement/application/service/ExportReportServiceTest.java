package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.application.service.dto.export.ReportData;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ExportReportServiceTest {

  private ReportExporter json;
  private ReportExporter pdf;
  private ExportReportService service;
  private ReportData datos;

  @BeforeEach
  void setUp() {
    json = Mockito.mock(ReportExporter.class);
    Mockito.when(json.format()).thenReturn("JSON");
    Mockito.when(json.extension()).thenReturn("json");
    Mockito.when(json.export(Mockito.any())).thenReturn("{}".getBytes(StandardCharsets.UTF_8));

    pdf = Mockito.mock(ReportExporter.class);
    Mockito.when(pdf.format()).thenReturn("PDF");
    Mockito.when(pdf.extension()).thenReturn("pdf");
    Mockito.when(pdf.export(Mockito.any())).thenReturn("%PDF".getBytes(StandardCharsets.UTF_8));

    service = new ExportReportService(List.of(json, pdf));
    datos = new ReportData("Catalogo disponible", List.of("codigo"), List.of(List.of("P-001")));
  }

  @Test
  void shouldSelectExporterByFormat() {
    final var resultado = service.export(datos, "json");

    assertEquals(1, resultado.registros());
    assertTrue(resultado.fileName().endsWith(".json"));
    Mockito.verify(json).export(datos);
    Mockito.verifyNoInteractions(pdf);
  }

  @Test
  void shouldRejectUnsupportedFormat() {
    assertThrows(IllegalArgumentException.class, () -> service.export(datos, "CSV"));
  }
}
