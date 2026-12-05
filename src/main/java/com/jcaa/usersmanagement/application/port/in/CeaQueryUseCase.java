package com.jcaa.usersmanagement.application.port.in;

import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRequest;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRow;

import java.util.List;

/** Caso de uso: ejecutar una consulta del CEA y devolver sus filas. */
public interface CeaQueryUseCase {

  List<CeaQueryRow> execute(CeaQueryRequest request);
}
