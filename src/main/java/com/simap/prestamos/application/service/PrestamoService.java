package com.simap.prestamos.application.service;
import com.simap.prestamos.application.port.in.*;
import com.simap.prestamos.application.port.out.*;
import com.simap.prestamos.domain.model.*;
import com.simap.prestamos.domain.service.*;
import com.simap.prestamos.domain.exception.*;
import java.time.*;
import java.util.*;
public final class PrestamoService implements PrestamoUseCase {
  private final EquipoRepositoryPort equipos;private final PrestamoRepositoryPort prestamos;
  private final TransaccionPort transacciones;private final PoliticaAcceso acceso;
  private final PoliticaPrestamo politica;private final Clock reloj;
  public PrestamoService(EquipoRepositoryPort e,PrestamoRepositoryPort p,TransaccionPort t,PoliticaAcceso a,PoliticaPrestamo politica,Clock reloj){
    this.equipos=e;this.prestamos=p;this.transacciones=t;this.acceso=a;this.politica=politica;this.reloj=reloj;
  }
  public Prestamo solicitar(Actor actor,String codigo){
    acceso.exigirAcceso(actor);
    return transacciones.ejecutar(() -> {
      Equipo e=equipos.buscar(Equipo.normalizarCodigo(codigo)).orElseThrow(() -> new ReglaNegocioException(ErrorNegocio.NO_ENCONTRADO,"Equipo no encontrado"));
      politica.validar(e,prestamos.contarActivos(actor.username()));
      Instant ahora=reloj.instant();
      equipos.guardar(e.prestar());
      return prestamos.guardar(Prestamo.solicitar(e,actor,ahora,politica.plazo()));
    });
  }
  public Prestamo devolver(Actor actor,Long id){
    acceso.exigirAdmin(actor);
    return transacciones.ejecutar(() -> {
      Prestamo p=obtener(id);
      Equipo e=equipos.buscar(p.equipo()).orElseThrow(() -> new ReglaNegocioException(ErrorNegocio.NO_ENCONTRADO,"Equipo no encontrado"));
      Prestamo devuelto=p.devolver(reloj.instant());
      equipos.guardar(e.devolver());
      return prestamos.guardar(devuelto);
    });
  }
  private Prestamo obtener(Long id){return prestamos.buscar(id).orElseThrow(() -> new ReglaNegocioException(ErrorNegocio.NO_ENCONTRADO,"Préstamo no encontrado"));}
  public Prestamo buscar(Actor actor,Long id){
    acceso.exigirAcceso(actor);Prestamo p=obtener(id);acceso.exigirPropietarioOAdmin(actor,p.estudiante());return p;
  }
  public List<Prestamo> historial(Actor actor,String estudiante,String equipo,LocalDate desde,LocalDate hasta){
    acceso.exigirAcceso(actor);
    if(desde!=null&&hasta!=null&&desde.isAfter(hasta))throw new ReglaNegocioException(ErrorNegocio.INVALIDO,"El rango de fechas está invertido");
    if(!actor.esAdmin()&&estudiante!=null&&!estudiante.equals(actor.username()))
      throw new ReglaNegocioException(ErrorNegocio.SIN_PERMISO,"No puede filtrar préstamos ajenos");
    String propietario=actor.esAdmin()?estudiante:actor.username();
    String codigo=equipo==null||equipo.isBlank()?null:Equipo.normalizarCodigo(equipo);
    ZoneId bogota=ZoneId.of("America/Bogota");
    return prestamos.listar().stream()
      .filter(p -> propietario==null||propietario.equals(p.estudiante()))
      .filter(p -> codigo==null||codigo.equals(p.equipo()))
      .filter(p -> desde==null||!p.solicitadoEn().atZone(bogota).toLocalDate().isBefore(desde))
      .filter(p -> hasta==null||!p.solicitadoEn().atZone(bogota).toLocalDate().isAfter(hasta))
      .sorted(Comparator.comparing(Prestamo::solicitadoEn).reversed()).toList();
  }
}
