package com.simap.prestamos;
import com.simap.prestamos.infrastructure.adapters.out.persistence.*;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
@SpringBootTest
@AutoConfigureMockMvc
class SolicitudesSimultaneasTest {
  private static final byte[] CLAVE=new byte[48];
  static {new SecureRandom().nextBytes(CLAVE);}
  @DynamicPropertySource static void jwt(DynamicPropertyRegistry r){r.add("simap.jwt.secret-base64",()->Base64.getEncoder().encodeToString(CLAVE));}
  @Autowired MockMvc mvc;
  @Autowired EquipoJpaRepository equipos;
  @Autowired PrestamoJpaRepository prestamos;
  @Autowired NotificacionJpaRepository avisos;
  @BeforeEach void limpiar(){avisos.deleteAll();prestamos.deleteAll();equipos.deleteAll();}
  private String jwt(String usuario,String... roles){return Jwts.builder().subject(usuario).claim("roles",List.of(roles))
    .issuedAt(new Date()).expiration(Date.from(Instant.now().plusSeconds(3600)))
    .signWith(Keys.hmacShaKeyFor(CLAVE)).compact();}
  @Test void dosEstudiantesNuncaObtienenElMismoEquipo()throws Exception {
    String admin=jwt("profesor","ADMIN");
    int creado=mvc.perform(post("/api/equipos").header("Authorization","Bearer "+admin)
      .contentType(MediaType.APPLICATION_JSON)
      .content("{\"codigo\":\"SIM-001\",\"nombre\":\"Equipo\",\"tipo\":\"Optica\"}"))
      .andReturn().getResponse().getStatus();
    assertEquals(201,creado);
    ExecutorService pool=Executors.newFixedThreadPool(2);
    CountDownLatch inicio=new CountDownLatch(1);
    try {
      Callable<Integer> uno=()->pedir(inicio,jwt("alumno1","USER"));
      Callable<Integer> dos=()->pedir(inicio,jwt("alumno2","USER"));
      Future<Integer> x=pool.submit(uno),y=pool.submit(dos);
      inicio.countDown();
      List<Integer> codigos=List.of(x.get(20,TimeUnit.SECONDS),y.get(20,TimeUnit.SECONDS));
      assertEquals(1,codigos.stream().filter(code->code==201).count(),"Solo un préstamo debe prosperar");
      assertEquals(1,codigos.stream().filter(code->code==409).count(),"El segundo debe ser un conflicto HTTP 409");
    } finally {pool.shutdownNow();}
  }
  private int pedir(CountDownLatch inicio,String token)throws Exception {
    inicio.await(10,TimeUnit.SECONDS);
    return mvc.perform(post("/api/prestamos").header("Authorization","Bearer "+token)
      .contentType(MediaType.APPLICATION_JSON).content("{\"equipo\":\"SIM-001\"}"))
      .andReturn().getResponse().getStatus();
  }
}
