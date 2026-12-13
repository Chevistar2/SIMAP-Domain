package com.simap.prestamos.infrastructure.adapters.out.persistence;
import jakarta.persistence.*;
import java.time.Instant;
@Entity @Table(name="prestamos")
public class PrestamoEntity {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false,length=30) public String equipo;
  @Column(nullable=false,length=150) public String estudiante;
  @Column(nullable=false) public Instant solicitadoEn;
  @Column(nullable=false) public Instant venceEn;
  public Instant devueltoEn;
  @Column(nullable=false) public long horasRetraso;
  @Version public Long version;
  protected PrestamoEntity(){}
  public PrestamoEntity(String equipo,String estudiante,Instant solicitado,Instant vence,Instant devuelto,long retraso){
    this.equipo=equipo;this.estudiante=estudiante;this.solicitadoEn=solicitado;this.venceEn=vence;this.devueltoEn=devuelto;this.horasRetraso=retraso;
  }
}
