package com.simap.prestamos.application.port.out;
import com.simap.prestamos.domain.model.Notificacion;
import java.util.*;
public interface NotificacionRepositoryPort {
  Optional<Notificacion> buscar(Long id);
  boolean existeParaPrestamo(Long prestamoId);
  Notificacion guardar(Notificacion n);
  List<Notificacion> listar();
}
