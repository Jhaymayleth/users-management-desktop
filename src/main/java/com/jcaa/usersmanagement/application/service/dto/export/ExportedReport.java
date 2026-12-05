package com.jcaa.usersmanagement.application.service.dto.export;

/** Resultado de una exportación: bytes del archivo y nombre sugerido. */
public record ExportedReport(String fileName, byte[] content, int registros) {
}
