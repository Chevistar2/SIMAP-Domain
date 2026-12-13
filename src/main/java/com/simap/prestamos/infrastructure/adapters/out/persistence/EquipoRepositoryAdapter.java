package com.simap.prestamos.infrastructure.adapters.out.persistence;
import com.simap.prestamos.application.port.out.EquipoRepositoryPort;
import com.simap.prestamos.domain.model.*;
import java.util.*;
import org.springframework.stereotype.Repository;
@Repository
public class EquipoRepositoryAdapter implements EquipoRepositoryPort {
  private final EquipoJpaRepository jpa;
  public EquipoRepositoryAdapter(EquipoJpaRepository jpa){this.jpa=jpa;}
  private Equipo map(EquipoEntity x){return Equipo.reconstruir(x.id,x.codigo,x.nombre,x.tipo,EstadoEquipo.valueOf(x.estado));}
  public Optional<Equipo> buscar(String codigo){return jpa.findByCodigo(codigo).map(this::map);}
  public List<Equipo> listar(){return jpa.findAll().stream().map(this::map).toList();}
  public Equipo guardar(Equipo equipo){
    EquipoEntity x=equipo.id()==null?new EquipoEntity(equipo.codigo(),equipo.nombre(),equipo.tipo(),equipo.estado().name()):
      jpa.findById(equipo.id()).orElseThrow();
    x.codigo=equipo.codigo();x.nombre=equipo.nombre();x.tipo=equipo.tipo();x.estado=equipo.estado().name();
    return map(jpa.saveAndFlush(x));
  }
}
