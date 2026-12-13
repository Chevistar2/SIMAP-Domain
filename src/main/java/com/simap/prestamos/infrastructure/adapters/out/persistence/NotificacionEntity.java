package com.simap.prestamos.infrastructure.adapters.out.persistence;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="notificaciones",uniqueConstraints=@UniqueConstraint(name="uq_aviso_prestamo",columnNames="prestamo_id"))
public class NotificacionEntity {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(name="prestamo_id",nullable=false,unique=true) public Long prestamoId;
  @Column(nullable=false,length=150) public String estudiante;
  @Column(nullable=false,length=255) public String mensaje;
  @Column(nullable=false) public Instant creadaEn;
  @Column(nullable=false) public boolean leida;
  protected NotificacionEntity(){}
  public NotificacionEntity(Long prestamoId,String estudiante,String mensaje,Instant creadaEn,boolean leida){
    this.prestamoId=prestamoId;this.estudiante=estudiante;this.mensaje=mensaje;this.creadaEn=creadaEn;this.leida=leida;
  }
}
