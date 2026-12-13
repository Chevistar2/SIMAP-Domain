package com.simap.prestamos.application.port.in;
import com.simap.prestamos.domain.model.*;
import java.util.*;
public interface NotificacionUseCase {
  List<Notificacion> listar(Actor actor);
  Notificacion marcarLeida(Actor actor,Long id);
  int revisarVencimientos(Actor actor);
  int revisarVencimientosProgramados();
}
