package com.simap.prestamos.application.port.in;
import com.simap.prestamos.domain.model.*;
import java.util.*;
public interface EquipoUseCase {
  Equipo registrar(Actor actor,String codigo,String nombre,String tipo);
  Equipo mantenimiento(Actor actor,String codigo);
  Equipo habilitar(Actor actor,String codigo);
  Equipo buscar(Actor actor,String codigo);
  List<Equipo> listar(Actor actor,EstadoEquipo estado,String tipo);
}
