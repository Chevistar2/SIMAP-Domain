package com.simap.prestamos.domain.model;
import java.time.Instant;
import com.simap.prestamos.domain.exception.*;
public final class Notificacion {
  private final Long id,prestamoId;private final String estudiante,mensaje;private final Instant creadaEn;private final boolean leida;
  private Notificacion(Long id,Long prestamoId,String estudiante,String mensaje,Instant creadaEn,boolean leida){
    this.id=id;this.prestamoId=prestamoId;this.estudiante=estudiante;this.mensaje=mensaje;this.creadaEn=creadaEn;this.leida=leida;
  }
  public static Notificacion crear(Prestamo p,Instant ahora){
    return new Notificacion(null,p.id(),p.estudiante(),"El préstamo del equipo "+p.equipo()+" vence el "+p.venceEn()+" (UTC)",ahora,false);
  }
  public static Notificacion reconstruir(Long id,Long prestamo,String estudiante,String mensaje,Instant ahora,boolean leida){
    return new Notificacion(id,prestamo,estudiante,mensaje,ahora,leida);
  }
  public Notificacion marcarLeida(){
    if(leida)return this;
    return new Notificacion(id,prestamoId,estudiante,mensaje,creadaEn,true);
  }
  public Long id(){return id;}public Long prestamoId(){return prestamoId;}public String estudiante(){return estudiante;}
  public String mensaje(){return mensaje;}public Instant creadaEn(){return creadaEn;}public boolean leida(){return leida;}
}
