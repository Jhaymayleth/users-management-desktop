package com.jcaa.usersmanagement.domain.exception;

/** Fallo al ejecutar una consulta analítica del CEA contra la base remota. */
public final class CeaQueryException extends RuntimeException {

  public CeaQueryException(final String mensaje, final Throwable causa) {
    super(mensaje, causa);
  }
}
