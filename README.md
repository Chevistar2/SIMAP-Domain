# SIMAP Domain

API educativa para administrar préstamos de equipos. Permite registrar equipos, consultar disponibilidad, solicitar préstamos, registrar devoluciones y consultar avisos. El servicio mantiene las reglas de negocio separadas de REST y persistencia mediante puertos y adaptadores.

**Alcance** — Esta edición incluye únicamente el servicio Java y sus pruebas. Usa H2 en memoria y pierde los datos al cerrar. No incluye interfaz, servidor de identidad ni despliegue de producción.

## Probar el proyecto

Con JDK 17 y Maven 3.9, ejecuta `mvn -B verify`. Las pruebas REST generan sus propias claves temporales. No requieren cuentas externas. Consulta [SimapRestTest](src/test/java/com/simap/prestamos/SimapRestTest.java) para ver solicitudes con los roles USER y ADMIN y [DomainRulesTest](src/test/java/com/simap/prestamos/DomainRulesTest.java) para las reglas de préstamo.

## Ejecutar en local

En Bash con OpenSSL, usa una clave efímera exclusiva de esta sesión.

```sh
JWT_SECRET_BASE64="$(openssl rand -base64 48)" mvn spring-boot:run
```

En otra terminal comprueba el estado y el rechazo de peticiones anónimas.

```sh
curl -i http://127.0.0.1:8083/actuator/health
curl -i http://127.0.0.1:8083/api/equipos
```

Se espera HTTP 200 para salud y 401 para el inventario sin credenciales. Las operaciones protegidas requieren un emisor de confianza que comparta la clave de prueba y firme JWT HS384 con `sub`, `exp` y una lista `roles`. No envíes la clave al navegador. Para explorar los flujos sin configurar un emisor, ejecuta `mvn -Dtest=SimapRestTest test`.

## Contribuir

Abre una incidencia con datos ficticios y los pasos para reproducir el problema. Incluye una prueba de regresión y el resultado de Maven en tu propuesta. Consulta la [política de seguridad](SECURITY.md).

El código propio se distribuye bajo [MIT](LICENSE). Maven descarga por separado las dependencias de [pom.xml](pom.xml), cada una sujeta a su propia licencia. No se incluyen binarios de terceros.

Mantenimiento principal a cargo de [Chevistar2](https://github.com/Chevistar2).
