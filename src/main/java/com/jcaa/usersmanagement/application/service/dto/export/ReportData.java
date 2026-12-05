package com.jcaa.usersmanagement.application.service.dto.export;

import java.util.List;

/**
 * Datos de un reporte ya ejecutado, listos para ser transformados por un exportador.
 * No contiene contraseñas: el adaptador JDBC solo proyecta columnas públicas del CEA.
 */
public record ReportData(
    String consulta,
    List<String> columnas,
    List<List<String>> filas) {

  public int cantidadRegistros() {
    return filas.size();
  }
}
