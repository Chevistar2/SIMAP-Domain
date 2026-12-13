package com.simap.prestamos.infrastructure.config;
import com.simap.prestamos.application.service.*;
import com.simap.prestamos.application.port.out.*;
import com.simap.prestamos.domain.service.*;
import java.time.Clock;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
@Configuration
public class BeanConfig {
  @Bean public Clock reloj(){return Clock.systemUTC();}
  @Bean public PoliticaAcceso politicaAcceso(){return new PoliticaAcceso();}
  @Bean public PoliticaPrestamo politicaPrestamo(@Value("${simap.prestamos.dias:3}") int dias,@Value("${simap.prestamos.cupo:3}") int cupo){return new PoliticaPrestamo(dias,cupo);}
  @Bean public PoliticaAviso politicaAviso(@Value("${simap.avisos.anticipacion-horas:24}") int horas){return new PoliticaAviso(horas);}
  @Bean public EquipoService equipoService(EquipoRepositoryPort e,TransaccionPort tx,PoliticaAcceso a){return new EquipoService(e,tx,a);}
  @Bean public PrestamoService prestamoService(EquipoRepositoryPort e,PrestamoRepositoryPort p,TransaccionPort tx,PoliticaAcceso a,PoliticaPrestamo politica,Clock reloj){
    return new PrestamoService(e,p,tx,a,politica,reloj);
  }
  @Bean public NotificacionService notificacionService(PrestamoRepositoryPort p,NotificacionRepositoryPort n,TransaccionPort tx,NotificadorPort notificador,PoliticaAcceso a,PoliticaAviso politica,Clock reloj){
    return new NotificacionService(p,n,tx,notificador,a,politica,reloj);
  }
}
