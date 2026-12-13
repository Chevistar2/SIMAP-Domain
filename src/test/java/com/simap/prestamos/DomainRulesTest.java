package com.simap.prestamos;
import com.simap.prestamos.domain.model.*;
import com.simap.prestamos.domain.service.*;
import com.simap.prestamos.domain.exception.*;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
class DomainRulesTest {
  private final Actor alumno=Actor.de("estudiante1",Set.of(Rol.USER));
  private final Actor admin=Actor.de("profesor",Set.of(Rol.ADMIN,Rol.USER));
  private final Instant ahora=Instant.parse("2026-11-09T16:00:00Z");
  @Test void codigoNormaliza(){assertEquals("LAB-001",Equipo.registrar(" lab-001 ","Osciloscopio","Electronica").codigo());}
  @Test void codigoUnCaracterRechazado(){assertThrows(ReglaNegocioException.class,()->Equipo.registrar("x","Osciloscopio","Electronica"));}
  @Test void codigoSimbolosInvalidos(){assertThrows(ReglaNegocioException.class,()->Equipo.registrar("ab_3","Osciloscopio","Electronica"));}
  @Test void equipoNaceDisponible(){assertEquals(EstadoEquipo.DISPONIBLE,Equipo.registrar("A-10","Equipo","Tipo").estado());}
  @Test void equipoPrestarYCambiarEstado(){assertEquals(EstadoEquipo.PRESTADO,equipo().prestar().estado());}
  @Test void equipoPrestadoNoSePrestaDosVeces(){assertThrows(ReglaNegocioException.class,()->equipo().prestar().prestar());}
  @Test void mantenimientoSoloDisponible(){assertThrows(ReglaNegocioException.class,()->equipo().prestar().enviarAMantenimiento());}
  @Test void equipoHabilitar(){assertEquals(EstadoEquipo.DISPONIBLE,equipo().enviarAMantenimiento().habilitar().estado());}
  @Test void equipoMantenerNoRepetido(){assertThrows(ReglaNegocioException.class,()->equipo().enviarAMantenimiento().enviarAMantenimiento());}
  @Test void equipoDevueltoDisponible(){assertEquals(EstadoEquipo.DISPONIBLE,equipo().prestar().devolver().estado());}
  @Test void prestamoPlazoTresDias(){Prestamo p=Prestamo.solicitar(equipo(),alumno,ahora,Duration.ofDays(3));assertEquals(ahora.plus(Duration.ofDays(3)),p.venceEn());}
  @Test void prestamoDevuelveSoloUnaVez(){Prestamo p=Prestamo.solicitar(equipo(),alumno,ahora,Duration.ofDays(3));assertThrows(ReglaNegocioException.class,()->p.devolver(ahora).devolver(ahora));}
  @Test void retrasoHoraYMediaRedondeaDos(){Prestamo p=Prestamo.solicitar(equipo(),alumno,ahora,Duration.ofDays(3));assertEquals(2,p.devolver(ahora.plus(Duration.ofDays(3)).plus(Duration.ofMinutes(90))).horasRetraso());}
  @Test void politicaCupoTres(){assertThrows(ReglaNegocioException.class,()->new PoliticaPrestamo(3,3).validar(equipo(),3));}
  @Test void politicaCupoDosPermiteUno(){assertDoesNotThrow(()->new PoliticaPrestamo(3,2).validar(equipo(),1));}
  @Test void avisoDentroVeinticuatroHoras(){Prestamo p=Prestamo.solicitar(equipo(),alumno,ahora,Duration.ofDays(3));assertTrue(new PoliticaAviso(24).avisar(p,ahora.plus(Duration.ofDays(2))));}
  @Test void avisoAntesNo(){Prestamo p=Prestamo.solicitar(equipo(),alumno,ahora,Duration.ofDays(3));assertFalse(new PoliticaAviso(24).avisar(p,ahora.plus(Duration.ofDays(1))));}
  @Test void avisoTrasDevolucionNo(){Prestamo p=Prestamo.solicitar(equipo(),alumno,ahora,Duration.ofDays(3)).devolver(ahora);assertFalse(new PoliticaAviso(24).avisar(p,ahora.plus(Duration.ofDays(3))));}
  @Test void adminAccede(){assertDoesNotThrow(()->new PoliticaAcceso().exigirAdmin(admin));}
  @Test void alumnoNoAdmin(){assertThrows(ReglaNegocioException.class,()->new PoliticaAcceso().exigirAdmin(alumno));}
  @Test void alumnoNoVeOtro(){assertThrows(ReglaNegocioException.class,()->new PoliticaAcceso().exigirPropietarioOAdmin(alumno,"otro"));}
  @Test void adminPuedeVerOtros(){assertDoesNotThrow(()->new PoliticaAcceso().exigirPropietarioOAdmin(admin,"otro"));}
  @Test void adminNoMarcaAvisosAjenos(){assertThrows(ReglaNegocioException.class,()->new PoliticaAcceso().exigirPropietario(admin,"otro"));}
  @Test void estudianteNoPuedeCambiarAvisoAjeno(){assertThrows(ReglaNegocioException.class,()->new PoliticaAcceso().exigirPropietario(alumno,"otro"));}
  @Test void notificacionSeMarcaLeida(){Prestamo p=Prestamo.solicitar(equipo(),alumno,ahora,Duration.ofDays(3)).conId(1L);assertTrue(Notificacion.crear(p,ahora).marcarLeida().leida());}
  private Equipo equipo(){return Equipo.registrar("LAB-001","Osciloscopio","Electronica");}
}
