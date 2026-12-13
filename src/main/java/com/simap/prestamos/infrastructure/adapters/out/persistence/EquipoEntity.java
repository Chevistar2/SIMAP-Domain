package com.simap.prestamos.infrastructure.adapters.out.persistence;
import jakarta.persistence.*;
@Entity @Table(name="equipos", uniqueConstraints=@UniqueConstraint(name="uq_equipo_codigo",columnNames="codigo"))
public class EquipoEntity {
  @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
  @Column(nullable=false,length=30) public String codigo;
  @Column(nullable=false,length=100) public String nombre;
  @Column(nullable=false,length=50) public String tipo;
  @Column(nullable=false,length=30) public String estado;
  @Version public Long version;
  protected EquipoEntity(){}
  public EquipoEntity(String codigo,String nombre,String tipo,String estado){this.codigo=codigo;this.nombre=nombre;this.tipo=tipo;this.estado=estado;}
}
