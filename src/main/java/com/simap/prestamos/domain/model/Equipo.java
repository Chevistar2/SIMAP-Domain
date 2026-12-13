package com.simap.prestamos.domain.model;
import java.util.Locale;
import java.util.regex.Pattern;
import com.simap.prestamos.domain.exception.*;
public final class Equipo {
  private static final Pattern CODIGO=Pattern.compile("[A-Z0-9.-]{2,30}");
  private final Long id; private final String codigo,nombre,tipo; private final EstadoEquipo estado;
  private Equipo(Long id,String codigo,String nombre,String tipo,EstadoEquipo estado){
    this.id=id;this.codigo=codigo;this.nombre=nombre;this.tipo=tipo;this.estado=estado;
  }
  public static Equipo registrar(String codigo,String nombre,String tipo){
    String c=normalizarCodigo(codigo);
    if(nombre==null||nombre.strip().length()<2||nombre.strip().length()>100||tipo==null||tipo.strip().length()<2||tipo.strip().length()>50)
      throw new ReglaNegocioException(ErrorNegocio.INVALIDO,"Nombre (2-100) y tipo (2-50) obligatorios");
    return new Equipo(null,c,nombre.strip(),tipo.strip(),EstadoEquipo.DISPONIBLE);
  }
  public static String normalizarCodigo(String codigo){
    String c=codigo==null?"":codigo.strip().toUpperCase(Locale.ROOT);
    if(!CODIGO.matcher(c).matches())throw new ReglaNegocioException(ErrorNegocio.INVALIDO,"Código: 2-30 caracteres, letras, números, punto o guion");
    return c;
  }
  public static Equipo reconstruir(Long id,String codigo,String nombre,String tipo,EstadoEquipo estado){return new Equipo(id,codigo,nombre,tipo,estado);}
  public Equipo conId(Long id){return new Equipo(id,codigo,nombre,tipo,estado);}
  private Equipo conEstado(EstadoEquipo estado){return new Equipo(id,codigo,nombre,tipo,estado);}
  public Equipo prestar(){
    if(estado!=EstadoEquipo.DISPONIBLE)throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"Equipo no disponible");
    return conEstado(EstadoEquipo.PRESTADO);
  }
  public Equipo devolver(){
    if(estado!=EstadoEquipo.PRESTADO)throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"Equipo no estaba prestado");
    return conEstado(EstadoEquipo.DISPONIBLE);
  }
  public Equipo enviarAMantenimiento(){
    if(estado!=EstadoEquipo.DISPONIBLE)throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"Para mantenimiento, el equipo debe estar disponible");
    return conEstado(EstadoEquipo.EN_MANTENIMIENTO);
  }
  public Equipo habilitar(){
    if(estado!=EstadoEquipo.EN_MANTENIMIENTO)throw new ReglaNegocioException(ErrorNegocio.CONFLICTO,"El equipo no está en mantenimiento");
    return conEstado(EstadoEquipo.DISPONIBLE);
  }
  public Long id(){return id;} public String codigo(){return codigo;}public String nombre(){return nombre;}
  public String tipo(){return tipo;} public EstadoEquipo estado(){return estado;}
}
