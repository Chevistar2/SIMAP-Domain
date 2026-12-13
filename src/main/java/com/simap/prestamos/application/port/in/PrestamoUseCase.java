package com.simap.prestamos.application.port.in;
import com.simap.prestamos.domain.model.*;
import java.time.LocalDate;
import java.util.*;
public interface PrestamoUseCase {
  Prestamo solicitar(Actor actor,String equipo);
  Prestamo devolver(Actor actor,Long id);
  Prestamo buscar(Actor actor,Long id);
  List<Prestamo> historial(Actor actor,String estudiante,String equipo,LocalDate desde,LocalDate hasta);
}
