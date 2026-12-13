package com.simap.prestamos;
import com.simap.prestamos.infrastructure.adapters.out.persistence.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.assertThrows;
@DataJpaTest
class RestriccionesUnicidadTest {
  @Autowired EquipoJpaRepository equipos;
  @Autowired NotificacionJpaRepository avisos;
  @Test void codigoDeEquipoEsUnicoEnBaseDeDatos(){
    equipos.saveAndFlush(new EquipoEntity("LAB-01","Equipo 1","Tipo","DISPONIBLE"));
    assertThrows(DataIntegrityViolationException.class,()->
      equipos.saveAndFlush(new EquipoEntity("LAB-01","Equipo 2","Tipo","DISPONIBLE")));
  }
  @Test void unSoloAvisoPorPrestamoEnBaseDeDatos(){
    avisos.saveAndFlush(new NotificacionEntity(100L,"alumno","Aviso 1",Instant.now(),false));
    assertThrows(DataIntegrityViolationException.class,()->
      avisos.saveAndFlush(new NotificacionEntity(100L,"alumno","Aviso 2",Instant.now(),false)));
  }
}
