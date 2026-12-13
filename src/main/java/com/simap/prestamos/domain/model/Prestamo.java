package com.simap.prestamos.domain.model;
import java.time.*;
import com.simap.prestamos.domain.exception.*;
public final class Prestamo {
  private final Long id;private final String equipo,estudiante;
  private final Instant solicitadoEn,venceEn,devueltoEn;private final long horasRetraso;
  private Prestamo(Long id,String equipo,String estudiante,Instant solicitadoEn,Instant venceEn,Instant devueltoEn,long horasRetraso){
    this.id=id;this.equipo=equipo;this.estudiante=estudiante;this.solicitadoEn=solicitadoEn;
    this.venceEn=venceEn;this.devueltoEn=devueltoEn;this.horasRetraso=horasRetraso;
  }
  public static Prestamo solicitar(Equipo e,Actor a,Instant ahora,Duration plazo){
    if(plazo==null||plazo.isNegative()||plazo.isZero())throw new ReglaNegocioException(ErrorNegocio.INVALIDO,"Plazo inválido");
    if(e.estado()!=EstadoEquipo.DISPONIBLE)throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"Equipo ocupado");
    return new Prestamo(null,e.codigo(),a.username(),ahora,ahora.plus(plazo),null,0);
  }
  public static Prestamo reconstruir(Long id,String equipo,String estudiante,Instant creado,Instant vence,Instant devuelto,long retraso){
    return new Prestamo(id,equipo,estudiante,creado,vence,devuelto,retraso);
  }
  public Prestamo conId(Long id){return new Prestamo(id,equipo,estudiante,solicitadoEn,venceEn,devueltoEn,horasRetraso);}
  public Prestamo devolver(Instant ahora){
    if(devueltoEn!=null)throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"El préstamo ya fue devuelto");
    long segundos=Math.max(0,Duration.between(venceEn,ahora).getSeconds());
    long horas=(segundos+3599)/3600;
    return new Prestamo(id,equipo,estudiante,solicitadoEn,venceEn,ahora,horas);
  }
  public EstadoPrestamo estado(){return devueltoEn==null?EstadoPrestamo.ACTIVO:EstadoPrestamo.DEVUELTO;}
  public Long id(){return id;}public String equipo(){return equipo;}public String estudiante(){return estudiante;}
  public Instant solicitadoEn(){return solicitadoEn;}public Instant venceEn(){return venceEn;}
  public Instant devueltoEn(){return devueltoEn;}public long horasRetraso(){return horasRetraso;}
}
