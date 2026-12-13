package com.simap.prestamos;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.junit.jupiter.api.Assertions.*;
import java.nio.charset.StandardCharsets;
import java.time.*;
import java.util.*;
import java.security.SecureRandom;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import com.simap.prestamos.infrastructure.adapters.out.persistence.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
@SpringBootTest(properties={"simap.prestamos.dias=1"})
@AutoConfigureMockMvc
class SimapRestTest {
  private static final byte[] KEY=new byte[48];
  static {new SecureRandom().nextBytes(KEY);}
  @DynamicPropertySource static void jwtProperty(DynamicPropertyRegistry props){props.add("simap.jwt.secret-base64",()->Base64.getEncoder().encodeToString(KEY));}
  @Autowired MockMvc mvc;
  @Autowired NotificacionJpaRepository avisos;
  @Autowired PrestamoJpaRepository prestamos;
  @Autowired EquipoJpaRepository equipos;
  @BeforeEach void limpiar(){avisos.deleteAll();prestamos.deleteAll();equipos.deleteAll();}
  String token(String user,String...roles){return Jwts.builder().subject(user).claim("roles",List.of(roles))
    .issuedAt(new Date()).expiration(Date.from(Instant.now().plusSeconds(3600)))
    .signWith(Keys.hmacShaKeyFor(KEY)).compact();}
  @Test void rechazaJwtSinExpiracion() throws Exception {
    String jwt=Jwts.builder().subject("alumno").claim("roles",List.of("USER"))
      .signWith(Keys.hmacShaKeyFor(KEY)).compact();
    mvc.perform(get("/api/equipos").header("Authorization","Bearer "+jwt))
      .andExpect(status().isUnauthorized());
  }
  @Test void sinJwtObtiene401()throws Exception{mvc.perform(get("/api/equipos")).andExpect(status().isUnauthorized());}
  @Test void estudianteNoRegistra()throws Exception{mvc.perform(post("/api/equipos").header("Authorization","Bearer "+token("alumno","USER"))
    .contentType(MediaType.APPLICATION_JSON).content("{\"codigo\":\"LA-01\",\"nombre\":\"Equipo\",\"tipo\":\"Tipo\"}"))
    .andExpect(status().isForbidden());}
  @Test void adminRegistraYPuedeConsultar()throws Exception{
    mvc.perform(post("/api/equipos").header("Authorization","Bearer "+token("profesor","ADMIN","USER"))
      .contentType(MediaType.APPLICATION_JSON).content("{\"codigo\":\"la-01\",\"nombre\":\"Equipo\",\"tipo\":\"Tipo\"}"))
      .andExpect(status().isCreated()).andExpect(jsonPath("$.codigo").value("LA-01"));
    mvc.perform(get("/api/equipos").header("Authorization","Bearer "+token("alumno","USER"))).andExpect(status().isOk());
  }
  @Test void equipoPrestadoRecibe409()throws Exception{
    String admin=token("profesor","ADMIN","USER");String user=token("alumno","USER");
    mvc.perform(post("/api/equipos").header("Authorization","Bearer "+admin).contentType(MediaType.APPLICATION_JSON)
      .content("{\"codigo\":\"EQ-01\",\"nombre\":\"Equipo\",\"tipo\":\"Tipo\"}")).andExpect(status().isCreated());
    mvc.perform(post("/api/prestamos").header("Authorization","Bearer "+user).contentType(MediaType.APPLICATION_JSON)
      .content("{\"equipo\":\"EQ-01\"}")).andExpect(status().isCreated());
    mvc.perform(post("/api/prestamos").header("Authorization","Bearer "+token("otro","USER")).contentType(MediaType.APPLICATION_JSON)
      .content("{\"equipo\":\"EQ-01\"}")).andExpect(status().isConflict());
  }
  @Test void jwtAlteradoRecibe401()throws Exception{mvc.perform(get("/api/equipos").header("Authorization","Bearer eyJhbGciOiJIUzM4NCJ9.xyz.falso"))
    .andExpect(status().isUnauthorized());}
}
