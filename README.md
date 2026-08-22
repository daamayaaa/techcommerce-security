# techcommerce-security - Proyecto integrador de verificación y pruebas de seguridad para la asignatura Seguridad en el Desarrollo de Software

Microservicio REST de catálogo de productos, desarrollado como caso de estudio para el proyecto integrador de **verificación y pruebas de seguridad del software** (S-SDLC). Implementado en **Spring Boot 2.7.18 / Java 8**, con validación segura de entradas, autenticación, manejo centralizado de errores, pruebas funcionales, pruebas de intrusión y un pipeline DevSecOps (Jenkins + SonarQube + OWASP Dependency-Check + OWASP ZAP).

## Contenido del repositorio - Estructura relevante

```
techcommerce-security/
├── pom.xml
├── ci/
│   ├── Jenkinsfile               # Pipeline para agentes Linux
│   ├── Jenkinsfile.windows       # Pipeline para agentes Windows
│   └── sonar-project.properties  # Configuración de análisis SonarQube
├── payloads/
│   └── payloads-fuzz.json        # Conjunto de payloads de fuzzing (referencia)
└── src/
    ├── main/java/co/edu/uniminuto/techcommerce/
    │   ├── TechcommerceApplication.java
    │   ├── config/SecurityConfig.java
    │   ├── controller/ProductoController.java
    │   ├── dto/ProductoDTO.java
    │   ├── exception/GlobalExceptionHandler.java
    │   ├── model/Producto.java
    │   ├── repository/ProductoRepository.java
    │   └── service/ProductoService.java
    ├── main/resources/application.properties
    └── test/java/co/edu/uniminuto/techcommerce/
        ├── functional/ProductoFunctionalTests.java   # CP-F01 a CP-F05
        └── pentest/ProductoPenTests.java             # CP-P01, CP-P02
```

Documentos adicionales entregados junto con este proyecto (no incluidos en el zip de código):

- `TechCommerce_Postman_Collection.json` + `TechCommerce_Postman_Environment.json`

## Requisitos previos

| Herramienta | Versión |
|---|---|
| JDK | 8 |
| Apache Maven | 3.8 o superior |
| Cliente HTTP | curl, Postman o similar |
| Docker (opcional) | Para SonarQube local y/o OWASP ZAP |

Verificar la versión de Java antes de continuar:

```bash
java -version
# debe mostrar 1.8.x
```

## Cómo ejecutar el proyecto

1. Clonar o descomprimir el proyecto y ubicarse en la carpeta raíz:

   ```bash
   cd techcommerce-security
   ```

2. Compilar y ejecutar toda la suite de pruebas (funcionales + intrusión):

   ```bash
   mvn clean test
   ```

3. Levantar la aplicación:

   ```bash
   mvn spring-boot:run
   ```

   Por defecto queda disponible en `http://localhost:8080`.

4. Verificar que responde:

   ```bash
   curl http://localhost:8080/api/productos
   # []
   ```

Para ejecutar solo un conjunto de pruebas:

```bash
mvn test -Dtest=co.edu.uniminuto.techcommerce.functional.*   # solo funcionales
mvn test -Dtest=co.edu.uniminuto.techcommerce.pentest.*      # solo pentest
```

## Autenticación

Las operaciones de escritura (`POST`, `PUT`, `DELETE`) requieren HTTP Basic Auth:

| Usuario | Contraseña |
|---|---|
| `admin` | `CambiarEnProduccion123!` |

> Credencial únicamente para fines de laboratorio. En un entorno real debe reemplazarse por un proveedor de identidad externo (OAuth2/JWT) y nunca debe quedar embebida en el código fuente.

## Endpoints principales

| Método | Ruta | Auth | Descripción |
|---|---|---|---|
| GET | `/api/productos` | No | Lista o filtra por `?nombre=` |
| GET | `/api/productos/{id}` | No | Consulta un producto |
| POST | `/api/productos` | Sí | Crea un producto |
| PUT | `/api/productos/{id}` | Sí | Actualiza un producto |
| DELETE | `/api/productos/{id}` | Sí | Elimina un producto |

Ejemplo de creación:

```bash
curl -X POST http://localhost:8080/api/productos \
  -u admin:CambiarEnProduccion123! \
  -H "Content-Type: application/json" \
  -d '{"nombre":"Teclado mecanico","precio":150000,"stock":10,"categoria":"Perifericos"}'
```

Ver la especificación completa (formatos de request/response y códigos de error) en `Documentacion_Tecnica_y_Manual_Usuario_TechCommerce.docx`.

## Pruebas con Postman

1. Importar `TechCommerce_Postman_Collection.json` y `TechCommerce_Postman_Environment.json` en Postman.
2. Seleccionar el entorno **TechCommerce - Local** (arriba a la derecha).
3. Con la aplicación corriendo (`mvn spring-boot:run`), ejecutar la colección completa con el *Collection Runner*, o cada carpeta por separado:
   - **01 - Funcionales**: casos CP-F01 a CP-F05.
   - **02 - Pentest**: CP-P01 (fuzz SQLi/XSS en búsqueda) y CP-P02 (acceso no autorizado).
   - **03 - Fuzzing por categoría**: inyección SQL, XSS, límites numéricos, mass assignment, path traversal, NoSQL, JSON malformado, etc.

## Pipeline CI/CD (Jenkins)

El proyecto incluye dos versiones del pipeline según el sistema operativo del agente Jenkins:

- `ci/Jenkinsfile` — agentes Windows (usa `bat`).

Etapas: Checkout → Build → Pruebas funcionales → Pruebas de intrusión → Cobertura (JaCoCo) → SAST (SonarQube) → Quality Gate bloqueante → SCA (OWASP Dependency-Check) → Empaquetado → referencia a DAST (OWASP ZAP).

Instrucciones detalladas de instalación y configuración de Jenkins, plugins, SonarQube y credenciales: ver `Guia_Instalacion_Jenkins_TechCommerce.docx`.

## Seguridad implementada (resumen)

- Validación estricta de entradas (Bean Validation) contra caracteres de control e inyección básica.
- Autenticación HTTP Basic en operaciones de escritura; lectura pública de solo consulta.
- Consultas exclusivamente parametrizadas vía Spring Data JPA (sin concatenación de SQL).
- Manejo global de excepciones sin fuga de stacktraces ni detalles internos.
- Consola H2 deshabilitada y mensajes de error genéricos en producción.

## Solución de problemas rápidos

| Problema | Causa probable | Solución |
|---|---|---|
| `401 Unauthorized` al crear/editar/eliminar | Falta la credencial | Agregar `-u admin:CambiarEnProduccion123!` |
| `400 Bad Request` con `nombre` que tiene símbolos | El patrón de validación solo permite letras, números, espacios, `. , - _` | Ajustar el valor enviado |
| `mvn` no reconocido | Maven no está en el PATH | Instalar Maven 3.8+ y verificar `mvn -version` |
| Puerto 8080 ocupado | Otra app usando el puerto | Agregar `server.port=<otro_puerto>` en `application.properties` |
