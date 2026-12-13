package com.simap.prestamos.infrastructure.adapters.out.persistence;
import com.simap.prestamos.application.port.out.NotificacionRepositoryPort;
import com.simap.prestamos.domain.model.Notificacion;
import java.util.*;
import org.springframework.stereotype.Repository;
@Repository
public class NotificacionRepositoryAdapter implements NotificacionRepositoryPort {
  private final NotificacionJpaRepository jpa;
  public NotificacionRepositoryAdapter(NotificacionJpaRepository jpa){this.jpa=jpa;}
  private Notificacion map(NotificacionEntity x){return Notificacion.reconstruir(x.id,x.prestamoId,x.estudiante,x.mensaje,x.creadaEn,x.leida);}
  public Optional<Notificacion> buscar(Long id){return jpa.findById(id).map(this::map);}
  public boolean existeParaPrestamo(Long id){return jpa.existsByPrestamoId(id);}
  public List<Notificacion> listar(){return jpa.findAll().stream().map(this::map).toList();}
  public Notificacion guardar(Notificacion n){
    NotificacionEntity x=n.id()==null?new NotificacionEntity(n.prestamoId(),n.estudiante(),n.mensaje(),n.creadaEn(),n.leida()):
      jpa.findById(n.id()).orElseThrow();
    x.prestamoId=n.prestamoId();x.estudiante=n.estudiante();x.mensaje=n.mensaje();x.creadaEn=n.creadaEn();x.leida=n.leida();
    return map(jpa.saveAndFlush(x));
  }
}
