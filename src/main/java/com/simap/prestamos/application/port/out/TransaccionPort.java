package com.simap.prestamos.application.port.out;
import java.util.function.Supplier;
public interface TransaccionPort {<T> T ejecutar(Supplier<T> operacion);}
