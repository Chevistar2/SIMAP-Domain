package com.simap.prestamos.infrastructure.adapters.out.transaction;
import com.simap.prestamos.application.port.out.TransaccionPort;
import java.util.function.Supplier;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
@Component
public class TransaccionJpaAdapter implements TransaccionPort {
  @Override @Transactional
  public <T> T ejecutar(Supplier<T> operacion){return operacion.get();}
}
