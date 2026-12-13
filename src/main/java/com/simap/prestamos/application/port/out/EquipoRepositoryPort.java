package com.simap.prestamos.application.port.out;
import com.simap.prestamos.domain.model.Equipo;
import java.util.*;
public interface EquipoRepositoryPort {
  Optional<Equipo> buscar(String codigo);
  List<Equipo> listar();
  Equipo guardar(Equipo equipo);
}
