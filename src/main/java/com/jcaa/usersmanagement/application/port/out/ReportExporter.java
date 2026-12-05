package com.jcaa.usersmanagement.application.port.out;

import com.jcaa.usersmanagement.application.service.dto.export.ReportData;

/**
 * Contrato común del patrón Strategy para exportar reportes.
 * Cada formato implementa esta interfaz en la capa de infraestructura.
 */
public interface ReportExporter {

  String format();

  String extension();

  byte[] export(ReportData data);
}
