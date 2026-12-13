package com.simap.prestamos.domain.exception;
public final class ReglaNegocioException extends RuntimeException {
  private final ErrorNegocio codigo;
  public ReglaNegocioException(ErrorNegocio codigo,String mensaje){super(mensaje);this.codigo=codigo;}
  public ErrorNegocio codigo(){return codigo;}
}
