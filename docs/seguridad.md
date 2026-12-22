# Seguridad de AnimeWorld

## Resumen

| Aspecto | Implementación |
|---|---|
| Autenticación | Spring Security con login JSON propio (`POST /api/auth/login`) y sesiones HTTP (`JSESSIONID`) |
| Almacenamiento de contraseñas | `BCryptPasswordEncoder` (hash BCrypt en `usuarios.password`) |
| Roles | `USER` y `ADMIN` (`Rol`); Spring Security los expone como `ROLE_USER` / `ROLE_ADMIN` |
| CSRF | `CookieCsrfTokenRepository.withHttpOnlyFalse()`, cookie `XSRF-TOKEN` + cabecera `X-XSRF-TOKEN` |
| Sesión | `HttpSessionSecurityContextRepository`, política `IF_REQUIRED` |
| Logout | `POST /api/auth/logout`: limpia el contexto e invalida la sesión |
| Páginas de login | Deshabilitadas las de Spring (`formLogin` y `httpBasic` desactivados); se usan las páginas propias |
| Respuestas de error | `401` / `403` JSON para `/api/**`; redirecciones a páginas propias para rutas HTML |
| Cabeceras | `X-Frame-Options: SAMEORIGIN` (permite la consola H2), cabeceras por defecto de Spring Security |
| Pruebas | `SeguridadIntegrationTest` (7 pruebas) + verificaciones en las suites de API y UI |

La configuración vive en `src/main/java/pe/edu/iesptecnojuliaca/animeworld/security/`:

- `SecurityConfig`: declara `PasswordEncoder`, `SecurityContextRepository`, `AuthenticationManager` y el `SecurityFilterChain`.
- `UsuarioDetailsService`: carga un usuario por username o correo (sin distinguir mayúsculas), con su hash BCrypt, su rol y el flag `disabled(!activo)`.

## Flujo de autenticación

1. **Obtener CSRF**: el frontend (o el cliente) hace `GET /api/auth/csrf`. El filtro de Spring genera el token, lo guarda en la cookie `XSRF-TOKEN` (legible desde JavaScript) y el controlador devuelve `{headerName: "X-XSRF-TOKEN", parameterName: "_csrf", token}`.
2. **Registro o login** (`POST /api/auth/registro` o `/api/auth/login`) con la cookie y la cabecera `X-XSRF-TOKEN`:
   - En login, `AuthController` autentica con `AuthenticationManager` usando `UsernamePasswordAuthenticationToken(usernameOrEmail, password)`. `UsuarioDetailsService` resuelve el usuario y `DaoAuthenticationProvider` compara la contraseña con BCrypt.
   - Se crea un `SecurityContext` vacío, se guarda la `Authentication` y se persiste con `SecurityContextRepository.saveContext(...)`, lo que asocia la sesión al `JSESSIONID`.
   - Si la cuenta está desactivada, Spring lanza `DisabledException` y el controlador responde `409` con un mensaje claro. Si las credenciales fallan, `GlobalExceptionHandler` devuelve `401 {"mensaje":"Credenciales inválidas"}`.
   - En registro, el usuario se crea con rol `USER`, `activo=true` y contraseña cifrada; después se autentica automáticamente y se devuelve `201` con la sesión iniciada.
3. **Peticiones siguientes**: el navegador envía `JSESSIONID`; el filtro de seguridad restaura el contexto. Las operaciones de escritura deben incluir además el token CSRF.
4. **Logout**: `POST /api/auth/logout` (con CSRF) limpia el `SecurityContextHolder`, invalida la `HttpSession` y devuelve `{"mensaje":"Sesión cerrada correctamente"}`.

El frontend `js/comun.js` consulta `GET /api/auth/me` al cargar cada página para pintar la cabecera (nombre, enlace de administración solo para `ADMIN`, botón de salir) y decide si redirigir a `/login.html` en páginas privadas.

## Protección CSRF

Configuración en `SecurityConfig`:

```java
CookieCsrfTokenRepository csrfRepository = CookieCsrfTokenRepository.withHttpOnlyFalse();
csrfRepository.setCookiePath("/");

http.csrf(csrf -> csrf
        .csrfTokenRepository(csrfRepository)
        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
        .ignoringRequestMatchers("/h2-console/**"));
```

- La cookie se llama `XSRF-TOKEN`, tiene `Path=/` y `HttpOnly=false` para que el JavaScript pueda leerla; el token también se entrega por `GET /api/auth/csrf`.
- Las escrituras (`POST`, `PUT`, `DELETE`) exigen la cabecera `X-XSRF-TOKEN` o el parámetro `_csrf`. Esto incluye login, registro, logout, perfil, favoritos, lista, reseñas y administración.
- `/h2-console/**` está excluida de CSRF y es pública para facilitar la revisión académica de la base; **no debe exponerse en un entorno real**.
- En pruebas de integración con MockMvc se usa el helper `PruebasApi.csrfCookie()`, que obtiene un token real mediante `GET /api/auth/csrf` y lo envía como cookie + cabecera. No se usa `SecurityMockMvcRequestPostProcessors.csrf()` porque reemplaza el repositorio CSRF compartido del filtro y contamina el contexto de pruebas.

## Autorización por rutas

Reglas de `authorizeHttpRequests` en orden:

1. Públicas: `/`, `/index.html`, `/explorar.html`, `/anime.html`, `/comunidad.html`, `/ayuda.html`, `/login.html`, `/registro.html`, `/css/**`, `/js/**`, `/img/**`, `/favicon.ico`, `/error`.
2. `/api/auth/perfil`: requiere autenticación.
3. Públicas de API: `/api/auth/**`, `/api/animes/**`, `/api/generos/**`, `/api/jikan/**`, `GET /api/resenas/anime/**` y `GET /api/resenas/recientes`.
4. `/h2-console/**`: público (solo para desarrollo académico).
5. Solo `ADMIN`: `/api/admin/**` y `/admin.html`.
6. Cualquier otra ruta `/api/**`, además de `/mi-lista.html`, `/favoritos.html` y `/perfil.html`: requiere autenticación.
7. Resto: permitido.

> Nota: `/api/auth/**` está permitido a nivel de filtro porque `PUT /api/auth/perfil` y `POST /api/auth/logout` se controlan dentro del controlador/servicio (sesión requerida) además de la regla específica de `/api/auth/perfil`.

### Respuestas ante falta de sesión o permisos

- **API (`/api/**`)**:
  - Sin sesión → `401` JSON `{"mensaje":"Debes iniciar sesión para continuar"}`.
  - Con sesión pero sin rol suficiente → `403` JSON `{"mensaje":"No tienes permisos para realizar esta acción"}`.
- **Páginas HTML**:
  - Sin sesión → redirección `302` a `/login.html`.
  - Con sesión `USER` que intenta entrar a `/admin.html` → redirección `302` a `/index.html`.
- **CSRF inválido o ausente** → `403` (respuesta del repositorio CSRF de Spring Security).

## Roles y reglas administrativas

- **`USER`**: puede gestionar su perfil, sus favoritos, su lista y sus reseñas; no puede acceder a `/api/admin/**` ni a `/admin.html`.
- **`ADMIN`**: además puede crear/editar/eliminar animes y géneros, listar usuarios, cambiar rol/estado de usuarios y moderar reseñas.
- Reglas de protección en `UsuarioService.actualizarComoAdmin`:
  - El administrador autenticado no puede cambiar su propio rol ni desactivarse a sí mismo → `409`.
  - No se puede degradar ni desactivar al último administrador activo restante → `409 "Debe existir al menos otro administrador activo"`.
- Un usuario desactivado no puede iniciar sesión (`409`), aunque sus datos y sesiones previas no se ven afectados por un borrado (no se eliminan usuarios).
- Las reseñas solo pueden ser eliminadas por su autor (`DELETE /api/resenas/anime/{animeId}`) o por un administrador (`DELETE /api/admin/resenas/{id}`).

## Validación de entradas

- Todos los DTO de entrada usan Jakarta Bean Validation (`@NotBlank`, `@Size`, `@Email`, `@Pattern`, `@Min`, `@Max`, `@NotNull`). Los mensajes están en español.
- `GlobalExceptionHandler` convierte:
  - `MethodArgumentNotValidException` / `HandlerMethodValidationException` / `ConstraintViolationException` → `400` con `{mensaje, errores}`.
  - `HttpMessageNotReadableException`, `MethodArgumentTypeMismatchException`, `MissingServletRequestParameterException` → `400 {"mensaje":"La solicitud contiene datos inválidos o incompletos"}`.
  - `RecursoNoEncontradoException` → `404`.
  - `ReglaNegocioException` → `409`.
  - `DataIntegrityViolationException` → `409` genérico (sin filtrar detalles internos de SQL).
  - `AuthenticationException` → `401 {"mensaje":"Credenciales inválidas"}`.
  - `AccessDeniedException` → `403`.
  - Cualquier otra excepción → `500 {"mensaje":"Ocurrió un error interno. Intenta nuevamente."}` y se registra en el log.

## Prácticas y limitaciones

- Las contraseñas nunca se devuelven en DTO ni se almacenan en texto plano; el hash BCrypt se verifica en `BaseDatosIntegrationTest`.
- El frontend escapa el HTML dinámico con `escapar()` antes de insertarlo en el DOM (tarjetas, reseñas, nombres, mensajes de error) para evitar inyección de HTML/script.
- Las cookies de sesión usan los valores por defecto de Spring Boot (sin `Secure` porque el entorno local es HTTP). En producción deben activarse `server.servlet.session.cookie.secure=true`, HTTPS y restringirse/eliminarse la consola H2.
- La sesión no tiene expiración personalizada; se aplica el timeout por defecto del contenedor servlet.
- No hay recuperación de contraseña ni verificación de correo: fuera del alcance del proyecto.
