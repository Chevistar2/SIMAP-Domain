package com.simap.prestamos.infrastructure.adapters.out.notification;
import com.simap.prestamos.application.port.out.NotificadorPort;
import com.simap.prestamos.domain.model.Notificacion;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
@Component
public class BitacoraNotificadorAdapter implements NotificadorPort {
  private static final Logger log=LoggerFactory.getLogger(BitacoraNotificadorAdapter.class);
  public void enviar(Notificacion n){log.info("Aviso de vencimiento creado: prestamoId={}, usuario={}",n.prestamoId(),n.estudiante());}
}
