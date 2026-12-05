package com.jcaa.usersmanagement.application.service;

import com.jcaa.usersmanagement.application.port.in.CeaQueryUseCase;
import com.jcaa.usersmanagement.application.port.out.CeaQueryPort;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRequest;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRow;
import com.jcaa.usersmanagement.application.service.dto.query.CeaQueryId;

import java.util.List;
import java.util.Objects;

/**
 * Orquesta la ejecución de las consultas del CEA.
 * Valida los filtros antes de pasarlos al puerto de salida; los valores llegan
 * al adaptador JDBC como parámetros de PreparedStatement.
 */
public final class CeaQueryService implements CeaQueryUseCase {

  private final CeaQueryPort ceaQueryPort;

  public CeaQueryService(final CeaQueryPort ceaQueryPort) {
    this.ceaQueryPort = Objects.requireNonNull(ceaQueryPort, "ceaQueryPort");
  }

  @Override
  public List<CeaQueryRow> execute(final CeaQueryRequest request) {
    Objects.requireNonNull(request, "request");
    validarFiltros(request);
    return ceaQueryPort.execute(request);
  }

  private void validarFiltros(final CeaQueryRequest request) {
    if (request.id() == CeaQueryId.PRODUCTOS_CON_MARCA && esVacio(request.filtroTexto())) {
      throw new IllegalArgumentException("La consulta 5 requiere una marca para filtrar.");
    }
    if ((request.id() == CeaQueryId.PRODUCTOS_POR_AGOTARSE
        || request.id() == CeaQueryId.PROVEEDORES_POR_AGOTARSE)
        && request.filtroEntero() == null) {
      throw new IllegalArgumentException("La consulta requiere un umbral de stock.");
    }
  }

  private boolean esVacio(final String valor) {
    return valor == null || valor.isBlank();
  }
}
