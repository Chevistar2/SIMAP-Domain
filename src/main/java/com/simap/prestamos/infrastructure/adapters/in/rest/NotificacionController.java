package com.simap.prestamos.infrastructure.adapters.in.rest;
import com.simap.prestamos.application.port.in.NotificacionUseCase;
import com.simap.prestamos.domain.model.*;
import java.time.Instant;
import java.util.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/notificaciones")
public class NotificacionController {
  private final NotificacionUseCase servicio;
  public NotificacionController(NotificacionUseCase servicio){this.servicio=servicio;}
  private Actor actor(Authentication a){return (Actor)a.getPrincipal();}
  public record AvisoRespuesta(Long id,Long prestamoId,String estudiante,String mensaje,Instant creadaEn,boolean leida){
    static AvisoRespuesta de(Notificacion n){return new AvisoRespuesta(n.id(),n.prestamoId(),n.estudiante(),n.mensaje(),n.creadaEn(),n.leida());}
  }
  @GetMapping public List<AvisoRespuesta> avisos(Authentication a){return servicio.listar(actor(a)).stream().map(AvisoRespuesta::de).toList();}
  @PostMapping("/{id}/read") public AvisoRespuesta leer(Authentication a,@PathVariable Long id){return AvisoRespuesta.de(servicio.marcarLeida(actor(a),id));}
  @PostMapping("/check") public Map<String,Integer> revisar(Authentication a){return Map.of("generados",servicio.revisarVencimientos(actor(a)));}
}
