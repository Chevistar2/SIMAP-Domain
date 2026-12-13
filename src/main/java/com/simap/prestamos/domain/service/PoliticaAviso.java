package com.simap.prestamos.domain.service;
import java.time.*;
import com.simap.prestamos.domain.model.*;
public final class PoliticaAviso {
  private final Duration anticipacion;
  public PoliticaAviso(int horas){if(horas<1||horas>720)throw new IllegalArgumentException("Anticipación inválida");anticipacion=Duration.ofHours(horas);}
  public boolean avisar(Prestamo p,Instant ahora){return p.estado()==EstadoPrestamo.ACTIVO && !p.venceEn().isAfter(ahora.plus(anticipacion));}
}
