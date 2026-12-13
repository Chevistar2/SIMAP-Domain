package com.simap.prestamos.application.service;
import com.simap.prestamos.application.port.in.*;
import com.simap.prestamos.application.port.out.*;
import com.simap.prestamos.domain.model.*;
import com.simap.prestamos.domain.service.*;
import com.simap.prestamos.domain.exception.*;
import java.util.*;
public final class EquipoService implements EquipoUseCase {
  private final EquipoRepositoryPort equipos;private final TransaccionPort transacciones;private final PoliticaAcceso acceso;
  public EquipoService(EquipoRepositoryPort e,TransaccionPort t,PoliticaAcceso a){equipos=e;transacciones=t;acceso=a;}
  public Equipo registrar(Actor actor,String codigo,String nombre,String tipo){
    acceso.exigirAdmin(actor);
    return transacciones.ejecutar(() -> {
      Equipo e=Equipo.registrar(codigo,nombre,tipo);
      if(equipos.buscar(e.codigo()).isPresent())throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"Código de equipo duplicado");
      return equipos.guardar(e);
    });
  }
  public Equipo mantenimiento(Actor actor,String codigo){acceso.exigirAdmin(actor);return transacciones.ejecutar(() -> equipos.guardar(buscar(actor,codigo).enviarAMantenimiento()));}
  public Equipo habilitar(Actor actor,String codigo){acceso.exigirAdmin(actor);return transacciones.ejecutar(() -> equipos.guardar(buscar(actor,codigo).habilitar()));}
  public Equipo buscar(Actor actor,String codigo){acceso.exigirAcceso(actor);return equipos.buscar(Equipo.normalizarCodigo(codigo))
    .orElseThrow(() -> new ReglaNegocioException(ErrorNegocio.NO_ENCONTRADO,"Equipo no encontrado"));}
  public List<Equipo> listar(Actor actor,EstadoEquipo estado,String tipo){
    acceso.exigirAcceso(actor);
    return equipos.listar().stream().filter(e -> estado==null||e.estado()==estado)
      .filter(e -> tipo==null||tipo.isBlank()||e.tipo().equalsIgnoreCase(tipo.strip())).toList();
  }
}
