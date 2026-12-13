package com.simap.prestamos.infrastructure.adapters.in.rest;
import com.simap.prestamos.domain.exception.*;
import java.util.*;
import org.springframework.http.*;
import org.springframework.dao.*;
import org.springframework.orm.*;
import org.springframework.web.bind.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.converter.HttpMessageNotReadableException;
@RestControllerAdvice
public class RestExceptionHandler {
  @ExceptionHandler(ReglaNegocioException.class)
  ResponseEntity<Map<String,Object>> negocio(ReglaNegocioException e){
    int estado=switch(e.codigo()){
      case INVALIDO -> 400; case SIN_PERMISO -> 403; case NO_ENCONTRADO -> 404;case CONFLICTO -> 409;
    };
    return ResponseEntity.status(estado).body(Map.of("error",e.getMessage(),"status",estado));
  }
  @ExceptionHandler({DataIntegrityViolationException.class,ObjectOptimisticLockingFailureException.class})
  ResponseEntity<Map<String,Object>> colision(Exception e){return ResponseEntity.status(409).body(Map.of("error","Conflicto de concurrencia o dato duplicado","status",409));}
  @ExceptionHandler({MethodArgumentNotValidException.class,MissingServletRequestParameterException.class,MethodArgumentTypeMismatchException.class,HttpMessageNotReadableException.class})
  ResponseEntity<Map<String,Object>> invalidacion(Exception e){return ResponseEntity.badRequest().body(Map.of("error","Datos de entrada inválidos","status",400));}
}
