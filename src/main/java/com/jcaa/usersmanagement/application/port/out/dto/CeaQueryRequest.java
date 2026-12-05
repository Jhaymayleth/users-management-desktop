package com.jcaa.usersmanagement.application.port.out.dto;

import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryId;

/**
 * Solicitud de ejecución de una consulta del CEA.
 * Los filtros son parametrizados: se envían al adaptador JDBC como valores de PreparedStatement.
 */
public record CeaQueryRequest(
    CeaQueryId id,
    String filtroTexto,
    Integer filtroEntero) {

  public static CeaQueryRequest of(final CeaQueryId id) {
    return new CeaQueryRequest(id, null, null);
  }

  public static CeaQueryRequest withText(final CeaQueryId id, final String filtroTexto) {
    return new CeaQueryRequest(id, filtroTexto, null);
  }

  public static CeaQueryRequest withNumber(final CeaQueryId id, final Integer filtroEntero) {
    return new CeaQueryRequest(id, null, filtroEntero);
  }
}
