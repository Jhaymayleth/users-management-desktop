package com.jcaa.usersmanagement.infrastructure.adapter.export;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.jcaa.usersmanagement.application.port.out.ReportExporter;
import com.jcaa.usersmanagement.application.service.dto.export.ReportData;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Estrategia de exportación a JSON usando Jackson. */
public final class JsonReportExporter implements ReportExporter {

  private final ObjectMapper mapper = new ObjectMapper();

  @Override
  public String format() {
    return "JSON";
  }

  @Override
  public String extension() {
    return "json";
  }

  @Override
  public byte[] export(final ReportData data) {
    final Map<String, Object> raiz = new LinkedHashMap<>();
    raiz.put("consulta", data.consulta());
    raiz.put("columnas", data.columnas());
    raiz.put("registros", data.cantidadRegistros());
    final List<Map<String, String>> filas = new ArrayList<>();
    data.filas().forEach(valores -> {
      final Map<String, String> fila = new LinkedHashMap<>();
      for (int i = 0; i < data.columnas().size(); i++) {
        fila.put(data.columnas().get(i), valores.get(i));
      }
      filas.add(fila);
    });
    raiz.put("filas", filas);
    try {
      return mapper.writerWithDefaultPrettyPrinter().writeValueAsBytes(raiz);
    } catch (final JsonProcessingException exception) {
      throw new IllegalStateException("No se pudo generar el JSON del reporte", exception);
    }
  }
}
