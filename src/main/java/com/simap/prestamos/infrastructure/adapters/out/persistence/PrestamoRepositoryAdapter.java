package com.simap.prestamos.infrastructure.adapters.out.persistence;
import com.simap.prestamos.application.port.out.PrestamoRepositoryPort;
import com.simap.prestamos.domain.model.Prestamo;
import java.util.*;
import org.springframework.stereotype.Repository;
@Repository
public class PrestamoRepositoryAdapter implements PrestamoRepositoryPort {
  private final PrestamoJpaRepository jpa;
  public PrestamoRepositoryAdapter(PrestamoJpaRepository jpa){this.jpa=jpa;}
  private Prestamo map(PrestamoEntity e){return Prestamo.reconstruir(e.id,e.equipo,e.estudiante,e.solicitadoEn,e.venceEn,e.devueltoEn,e.horasRetraso);}
  public Optional<Prestamo> buscar(Long id){return jpa.findById(id).map(this::map);}
  public List<Prestamo> listar(){return jpa.findAll().stream().map(this::map).toList();}
  public Prestamo guardar(Prestamo p){
    PrestamoEntity x=p.id()==null?new PrestamoEntity(p.equipo(),p.estudiante(),p.solicitadoEn(),p.venceEn(),p.devueltoEn(),p.horasRetraso()):
      jpa.findById(p.id()).orElseThrow();
    x.equipo=p.equipo();x.estudiante=p.estudiante();x.solicitadoEn=p.solicitadoEn();x.venceEn=p.venceEn();x.devueltoEn=p.devueltoEn();x.horasRetraso=p.horasRetraso();
    return map(jpa.saveAndFlush(x));
  }
}
