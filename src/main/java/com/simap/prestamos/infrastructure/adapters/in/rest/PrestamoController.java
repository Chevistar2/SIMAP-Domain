package com.simap.prestamos.infrastructure.adapters.in.rest;
import com.simap.prestamos.application.port.in.PrestamoUseCase;
import com.simap.prestamos.domain.model.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.net.URI;
import java.time.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/prestamos")
public class PrestamoController {
  private final PrestamoUseCase servicio;
  public PrestamoController(PrestamoUseCase s){servicio=s;}
  public record SolicitarRequest(@NotBlank String equipo){}
  public record PrestamoRespuesta(Long id,String equipo,String estudiante,Instant solicitadoEn,Instant venceEn,Instant devueltoEn,EstadoPrestamo estado,long horasRetraso){
    static PrestamoRespuesta de(Prestamo p){return new PrestamoRespuesta(p.id(),p.equipo(),p.estudiante(),p.solicitadoEn(),p.venceEn(),p.devueltoEn(),p.estado(),p.horasRetraso());}
  }
  private Actor actor(Authentication a){return (Actor)a.getPrincipal();}
  @PostMapping public ResponseEntity<PrestamoRespuesta> solicitar(Authentication a,@Valid @RequestBody SolicitarRequest r){
    Prestamo p=servicio.solicitar(actor(a),r.equipo());return ResponseEntity.created(URI.create("/api/prestamos/"+p.id())).body(PrestamoRespuesta.de(p));
  }
  @PostMapping("/{id}/return") public PrestamoRespuesta devolver(Authentication a,@PathVariable Long id){return PrestamoRespuesta.de(servicio.devolver(actor(a),id));}
  @GetMapping("/{id}") public PrestamoRespuesta buscar(Authentication a,@PathVariable Long id){return PrestamoRespuesta.de(servicio.buscar(actor(a),id));}
  @GetMapping public List<PrestamoRespuesta> historial(Authentication a,@RequestParam(required=false) String estudiante,
    @RequestParam(required=false) String equipo,@RequestParam(required=false) LocalDate desde,@RequestParam(required=false) LocalDate hasta){
    return servicio.historial(actor(a),estudiante,equipo,desde,hasta).stream().map(PrestamoRespuesta::de).toList();
  }
}
