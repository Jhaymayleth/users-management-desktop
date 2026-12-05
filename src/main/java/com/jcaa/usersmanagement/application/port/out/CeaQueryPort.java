package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRequest;
import com.jcaa.usersmanagement.application.port.out.dto.CeaQueryRow;

import java.util.List;

/**
 * Puerto de salida para las consultas analíticas del CEA contra la base remota.
 * La implementación es un adaptador JDBC: la aplicación no conoce SQL ni PostgreSQL.
 */
public interface CeaQueryPort {

  List<CeaQueryRow> execute(CeaQueryRequest request);
}
