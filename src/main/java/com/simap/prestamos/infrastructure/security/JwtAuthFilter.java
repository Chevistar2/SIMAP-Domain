package com.simap.prestamos.infrastructure.security;
import com.simap.prestamos.domain.model.*;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.*;
import jakarta.servlet.http.*;
import javax.crypto.SecretKey;
import java.io.IOException;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
@Component
public class JwtAuthFilter extends OncePerRequestFilter {
  private final SecretKey key;
  public JwtAuthFilter(@Value("${simap.jwt.secret-base64}") String base64){
    byte[] bytes;
    try{bytes=Base64.getDecoder().decode(base64);}catch(IllegalArgumentException ex){throw new IllegalStateException("JWT_SECRET_BASE64 inválido",ex);}
    if(bytes.length<48||bytes.length>=64)throw new IllegalStateException("HS384 requiere secreto de 48-63 bytes");
    key=Keys.hmacShaKeyFor(bytes);
  }
  @Override protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,FilterChain chain)throws ServletException,IOException{
    String header=request.getHeader("Authorization");
    if(header!=null && header.startsWith("Bearer ")){
      try{
        Jws<Claims> jwt=Jwts.parser().verifyWith(key).clockSkewSeconds(30).build().parseSignedClaims(header.substring(7));
        if(!"HS384".equals(jwt.getHeader().getAlgorithm()))throw new JwtException("Algoritmo no permitido");
        Claims claims=jwt.getPayload();String sub=claims.getSubject();
        if(claims.getExpiration()==null)throw new JwtException("Expiración ausente");
        if(sub==null||sub.isBlank())throw new JwtException("Identidad ausente");
        Object raw=claims.get("roles");
        Set<Rol> roles=new HashSet<>();
        if(raw instanceof Collection<?> c)for(Object value:c){if("USER".equals(value))roles.add(Rol.USER);if("ADMIN".equals(value))roles.add(Rol.ADMIN);}
        Actor actor=Actor.de(sub,roles);
        var auth=new UsernamePasswordAuthenticationToken(actor,null,roles.stream().map(r->new SimpleGrantedAuthority("ROLE_"+r.name())).toList());
        SecurityContextHolder.getContext().setAuthentication(auth);
      }catch(JwtException|IllegalArgumentException|com.simap.prestamos.domain.exception.ReglaNegocioException e){
        SecurityContextHolder.clearContext();response.setStatus(401);response.setContentType("application/json;charset=UTF-8");
        response.getWriter().write("{\"error\":\"Token inválido o vencido\"}");return;
      }
    }
    chain.doFilter(request,response);
  }
}
