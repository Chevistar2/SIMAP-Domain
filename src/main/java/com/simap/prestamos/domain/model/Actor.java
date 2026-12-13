package com.simap.prestamos.domain.model;
import java.util.Set;
import com.simap.prestamos.domain.exception.*;
public record Actor(String username,Set<Rol> roles) {
  public Actor { if(username==null || username.isBlank() || roles==null || roles.isEmpty())
    throw new ReglaNegocioException(ErrorNegocio.SIN_PERMISO,"Identidad no válida");
    roles=Set.copyOf(roles);
  }
  public static Actor de(String username,Set<Rol> roles){return new Actor(username,roles);}
  public boolean esAdmin(){return roles.contains(Rol.ADMIN);}
  public boolean autenticado(){return esAdmin()||roles.contains(Rol.USER);}
}
