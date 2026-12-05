package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.jcaa.usersmanagement.application.service.dto.export.ReportData;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JsonReportExporterTest {

  @Test
  void shouldSerializeColumnsRowsAndRecordCount() {
    final JsonReportExporter exporter = new JsonReportExporter();
    final ReportData datos = new ReportData(
        "Catalogo disponible", List.of("codigo", "nombre"),
        List.of(List.of("P-001", "Champu")));

    final String json = new String(exporter.export(datos), StandardCharsets.UTF_8);

    assertEquals("JSON", exporter.format());
    assertEquals("json", exporter.extension());
    assertTrue(json.contains("\"registros\" : 1"));
    assertTrue(json.contains("\"codigo\" : \"P-001\""));
    assertTrue(json.contains("\"nombre\" : \"Champu\""));
  }
}
