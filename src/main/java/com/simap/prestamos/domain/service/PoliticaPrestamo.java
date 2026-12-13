package com.simap.prestamos.domain.service;
import java.time.Duration;
import com.simap.prestamos.domain.exception.*;
import com.simap.prestamos.domain.model.*;
public final class PoliticaPrestamo {
  private final int dias,cupo;
  public PoliticaPrestamo(int dias,int cupo){
    if(dias<1||dias>365||cupo<1||cupo>1000)throw new IllegalArgumentException("Configuración inválida");
    this.dias=dias;this.cupo=cupo;
  }
  public Duration plazo(){return Duration.ofDays(dias);}
  public void validar(Equipo e,long activos){
    if(e.estado()!=EstadoEquipo.DISPONIBLE)throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"Equipo no disponible");
    if(activos>=cupo)throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"Cupo de "+cupo+" préstamos activos agotado");
  }
  public int cupo(){return cupo;}public int dias(){return dias;}
}
