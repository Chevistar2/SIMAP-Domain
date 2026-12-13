package com.simap.prestamos.application.port.out;
import com.simap.prestamos.domain.model.*;
import java.util.*;
public interface PrestamoRepositoryPort {
  Optional<Prestamo> buscar(Long id);
  List<Prestamo> listar();
  Prestamo guardar(Prestamo prestamo);
  default long contarActivos(String estudiante){return listar().stream().filter(p -> p.estudiante().equals(estudiante)&&p.estado()==EstadoPrestamo.ACTIVO).count();}
}
