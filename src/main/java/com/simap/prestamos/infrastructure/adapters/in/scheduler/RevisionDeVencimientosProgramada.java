package com.simap.prestamos.infrastructure.adapters.in.scheduler;
import com.simap.prestamos.application.port.in.NotificacionUseCase;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
@Component
public class RevisionDeVencimientosProgramada {
  private final NotificacionUseCase servicio;
  public RevisionDeVencimientosProgramada(NotificacionUseCase s){servicio=s;}
  @Scheduled(fixedDelayString="${simap.avisos.revision-ms:900000}",initialDelay=10000)
  public void ejecutar(){servicio.revisarVencimientosProgramados();}
}
