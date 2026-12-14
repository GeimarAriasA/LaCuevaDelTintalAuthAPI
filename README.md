# La Cueva del Tintal - Servicio web de registro e inicio de sesión (GA7-220501096-AA5-EV01)

Servicio web **REST** construido con **Spring Boot** para el *Sistema de Información para Bar y Servicios de Licor "La Cueva del Tintal"*.
Recibe un usuario y una contraseña: permite **registrarse** e **iniciar sesión**. Si la autenticación es correcta responde
*"Autenticacion satisfactoria"*; en caso contrario responde *"Error en la autenticacion"*.

**Programa:** Tecnólogo en Análisis y Desarrollo de Software - SENA (3134707)
**Grupo 4:** John Alexander Toro Ramírez, Natty Geimar Arias, Juliana Restrepo Patiño

## Tecnologías
- Java 21, Spring Boot 3.5 (Spring MVC, Spring Data JPA, Bean Validation)
- BCrypt (`spring-security-crypto`) para cifrar las contraseñas
- MySQL 8 (base de datos `cueva_tintal`, tabla `usuario_servicio`)
- JUnit 5, Mockito y MockMvc para las pruebas

## Diseño del servicio

| Método | Ruta | Cuerpo (JSON) | Respuestas |
|--------|------|---------------|------------|
| POST | `/api/auth/registro` | `{"usuario": "cajero1", "contrasena": "Clave2026"}` | **201** registrado · **400** datos inválidos · **409** usuario ya existe |
| POST | `/api/auth/login` | `{"usuario": "cajero1", "contrasena": "Clave2026"}` | **200** autenticación satisfactoria · **400** datos vacíos · **401** error en la autenticación |

Ejemplos de respuesta:
```json
{ "exito": true,  "mensaje": "Autenticacion satisfactoria", "usuario": "cajero1" }
{ "exito": false, "mensaje": "Error en la autenticacion: usuario o contrasena incorrectos" }
{ "exito": false, "mensaje": "Revise los datos enviados",
  "errores": { "contrasena": "La contrasena debe tener entre 8 y 64 caracteres" } }
```

**Reglas de validación**
- Usuario: obligatorio, 4 a 30 caracteres, solo letras, números, punto, guion y guion bajo. No se repite (sin distinguir mayúsculas).
- Contraseña: obligatoria, 8 a 64 caracteres, con al menos una letra y un número.
- La contraseña se guarda cifrada con BCrypt; nunca en texto plano.
- Si el usuario no existe o la contraseña no coincide se devuelve el mismo mensaje, para no revelar qué usuarios existen.

## Estructura (arquitectura por capas)
```
src/main/java/com/cuevadeltintal/auth/
├── AuthApiApplication.java            Clase principal
├── controlador/AutenticacionController  Rutas REST /api/auth/registro y /api/auth/login
├── controlador/ManejadorErrores         Convierte excepciones en JSON (400, 401, 409)
├── servicio/AutenticacionService        Lógica de registro y autenticación
├── repositorio/UsuarioRepository        Acceso a datos (Spring Data JPA)
├── modelo/Usuario                       Entidad de la tabla usuario_servicio
├── dto/                                 RegistroRequest, LoginRequest, RespuestaAutenticacion
├── excepcion/                           UsuarioExistenteException, AutenticacionFallidaException
└── configuracion/ConfiguracionSeguridad Cifrador BCrypt y CORS
src/main/resources/
├── application.properties             Puerto 8081 y conexión a MySQL
├── schema.sql                         Crea la tabla usuario_servicio si no existe
└── static/index.html                  Página para probar el servicio desde el navegador
postman/                               Colección de Postman con 12 pruebas (scripts pm.test)
```

## Cómo ejecutar
1. Tener MySQL80 encendido con la base de datos `cueva_tintal` (la tabla `usuario_servicio` se crea sola).
2. En `src/main/resources/application.properties` reemplace `TU_CONTRASENA` por su contraseña de MySQL.
3. En NetBeans: **Clean and Build** y luego **Run** (o `mvn spring-boot:run`).
4. Abra `http://localhost:8081/` para probar el registro y el inicio de sesión desde el navegador,
   o importe en Postman el archivo `postman/LaCuevaDelTintalAuthAPI.postman_collection.json`.

El servicio usa el puerto **8081**, así puede ejecutarse al mismo tiempo que el módulo de productos (8080).

## Pruebas con Postman (AA5-EV02)
La colección `postman/LaCuevaDelTintalAuthAPI.postman_collection.json` tiene 12 peticiones con scripts de prueba
(`pm.test`) que verifican el código HTTP y el mensaje de cada respuesta:

| # | Prueba | Esperado |
|---|---|---|
| 01 | Registro correcto | 201 |
| 02 | Registro con usuario repetido | 409 |
| 03 | Registro con campos vacíos | 400 |
| 04 | Registro con caracteres especiales | 400 |
| 05 | Registro con longitudes inválidas | 400 |
| 06 | Registro con contraseña sin números | 400 |
| 07 | Login correcto | 200 |
| 08 | Login con usuario en mayúsculas | 200 |
| 09 | Login con contraseña incorrecta | 401 |
| 10 | Login con usuario inexistente | 401 |
| 11 | Login con campos vacíos | 400 |
| 12 | Login con JSON mal formado | 400 |

La primera petición genera un usuario distinto en cada ejecución, así la colección se puede ejecutar varias veces.
Por línea de comandos: `newman run postman/LaCuevaDelTintalAuthAPI.postman_collection.json` (12 peticiones, 28 validaciones).

## Pruebas automáticas
`mvn test` ejecuta 12 pruebas: 5 de la lógica del servicio y 7 del servicio web (códigos HTTP y mensajes).
