package com.simap.prestamos.application.service;
import com.simap.prestamos.application.port.in.*;
import com.simap.prestamos.application.port.out.*;
import com.simap.prestamos.domain.model.*;
import com.simap.prestamos.domain.service.*;
import com.simap.prestamos.domain.exception.*;
import java.time.*;
import java.util.*;
public final class NotificacionService implements NotificacionUseCase {
  private final PrestamoRepositoryPort prestamos;private final NotificacionRepositoryPort avisos;
  private final TransaccionPort tx;private final NotificadorPort notificador;
  private final PoliticaAcceso acceso;private final PoliticaAviso politica;private final Clock reloj;
  public NotificacionService(PrestamoRepositoryPort p,NotificacionRepositoryPort n,TransaccionPort t,NotificadorPort notif,PoliticaAcceso a,PoliticaAviso politica,Clock reloj){
    prestamos=p;avisos=n;tx=t;notificador=notif;acceso=a;this.politica=politica;this.reloj=reloj;
  }
  public List<Notificacion> listar(Actor actor){acceso.exigirAcceso(actor);return avisos.listar().stream()
    .filter(n -> n.estudiante().equals(actor.username()))
    .sorted(Comparator.comparing(Notificacion::creadaEn).reversed()).toList();}
  public Notificacion marcarLeida(Actor actor,Long id){
    acceso.exigirAcceso(actor);
    return tx.ejecutar(() -> {
      Notificacion n=avisos.buscar(id).orElseThrow(() -> new ReglaNegocioException(ErrorNegocio.NO_ENCONTRADO,"Aviso no encontrado"));
      acceso.exigirPropietario(actor,n.estudiante());return avisos.guardar(n.marcarLeida());
    });
  }
  public int revisarVencimientos(Actor actor){acceso.exigirAdmin(actor);return revisarVencimientosProgramados();}
  public int revisarVencimientosProgramados(){return tx.ejecutar(() -> {
    int generados=0;Instant ahora=reloj.instant();
    for(Prestamo p:prestamos.listar()){
      if(politica.avisar(p,ahora)&&!avisos.existeParaPrestamo(p.id())){
        Notificacion n=avisos.guardar(Notificacion.crear(p,ahora));notificador.enviar(n);generados++;
      }
    }
    return generados;
  });}
}
