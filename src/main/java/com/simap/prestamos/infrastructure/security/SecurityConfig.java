package com.simap.prestamos.infrastructure.security;
import org.springframework.context.annotation.*;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
@Configuration
public class SecurityConfig {
  @Bean public SecurityFilterChain filtros(HttpSecurity http,JwtAuthFilter filter)throws Exception{
    return http.csrf(c->c.disable()).sessionManagement(s->s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
      .authorizeHttpRequests(a->a.requestMatchers("/actuator/health","/error").permitAll().anyRequest().authenticated())
      .exceptionHandling(e->e.authenticationEntryPoint((req,res,ex)->{
        res.setStatus(401);res.setContentType("application/json;charset=UTF-8");
        res.getWriter().write("{\"error\":\"Autenticación requerida\"}");
      }).accessDeniedHandler((req,res,ex)->{
        res.setStatus(403);res.setContentType("application/json;charset=UTF-8");res.getWriter().write("{\"error\":\"Acceso denegado\"}");
      }))
      .addFilterBefore(filter,UsernamePasswordAuthenticationFilter.class).build();
  }
}
