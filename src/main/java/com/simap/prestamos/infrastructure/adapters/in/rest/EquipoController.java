package com.simap.prestamos.infrastructure.adapters.in.rest;
import com.simap.prestamos.application.port.in.EquipoUseCase;
import com.simap.prestamos.domain.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/equipos")
public class EquipoController {
  private final EquipoUseCase servicio;
  public EquipoController(EquipoUseCase servicio){this.servicio=servicio;}
  public record EquipoRequest(@NotBlank String codigo,@NotBlank String nombre,@NotBlank String tipo){}
  public record EquipoRespuesta(Long id,String codigo,String nombre,String tipo,EstadoEquipo estado){
    static EquipoRespuesta de(Equipo e){return new EquipoRespuesta(e.id(),e.codigo(),e.nombre(),e.tipo(),e.estado());}
  }
  private Actor actor(Authentication a){return (Actor)a.getPrincipal();}
  @PostMapping public ResponseEntity<EquipoRespuesta> registrar(Authentication a,@Valid @RequestBody EquipoRequest r){
    Equipo e=servicio.registrar(actor(a),r.codigo(),r.nombre(),r.tipo());return ResponseEntity.status(201).body(EquipoRespuesta.de(e));
  }
  @PostMapping("/{codigo}/maintenance") public EquipoRespuesta mantenimiento(Authentication a,@PathVariable String codigo){return EquipoRespuesta.de(servicio.mantenimiento(actor(a),codigo));}
  @PostMapping("/{codigo}/enable") public EquipoRespuesta habilitar(Authentication a,@PathVariable String codigo){return EquipoRespuesta.de(servicio.habilitar(actor(a),codigo));}
  @GetMapping public List<EquipoRespuesta> listar(Authentication a,@RequestParam(required=false) EstadoEquipo estado,@RequestParam(required=false) String tipo){
    return servicio.listar(actor(a),estado,tipo).stream().map(EquipoRespuesta::de).toList();
  }
  @GetMapping("/{codigo}") public EquipoRespuesta buscar(Authentication a,@PathVariable String codigo){return EquipoRespuesta.de(servicio.buscar(actor(a),codigo));}
}
