package com.simap.prestamos.domain.service;
import com.simap.prestamos.domain.model.*;
import com.simap.prestamos.domain.exception.*;
public final class PoliticaAcceso {
  public void exigirAdmin(Actor a){if(!a.esAdmin())throw new ReglaNegocioException(ErrorNegocio.SIN_PERMISO,"Se requiere rol ADMIN");}
  public void exigirAcceso(Actor a){if(!a.autenticado())throw new ReglaNegocioException(ErrorNegocio.SIN_PERMISO,"Sin rol válido");}
  public void exigirPropietarioOAdmin(Actor a,String estudiante){
    if(!a.esAdmin()&&!a.username().equals(estudiante))
      throw new ReglaNegocioException(ErrorNegocio.SIN_PERMISO,"No puede consultar información de otro estudiante");
  }
  public void exigirPropietario(Actor a,String estudiante){
    if(!a.username().equals(estudiante))throw new ReglaNegocioException(ErrorNegocio.SIN_PERMISO,"No es dueño del aviso");
  }
}
