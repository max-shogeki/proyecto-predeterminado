# Integración con Jikan (MyAnimeList)

## Qué hace

`JikanService` consulta la API pública de [Jikan](https://jikan.moe/) (v4), un envoltorio no oficial de MyAnimeList, para buscar animes por texto. La aplicación expone esa búsqueda en:

```http
GET /api/jikan/buscar?q=frieren&limite=12
```

La integración está diseñada para **no dejar el catálogo sin servicio** si la API externa falla: si Jikan no responde a tiempo, devuelve un error HTTP o envía una respuesta que no se puede interpretar, AnimeWorld responde con los animes guardados en H2 y lo indica en el campo `fuente`.

## Configuración

En `src/main/resources/application.properties`:

```properties
app.jikan.base-url=https://api.jikan.moe/v4
app.jikan.timeout-seconds=5
app.jikan.cache-minutes=15
```

| Propiedad | Uso |
|---|---|
| `app.jikan.base-url` | URL base de la API. `JikanService` elimina una posible barra final y construye `{base}/anime?q=...&limit=...&sfw=true` |
| `app.jikan.timeout-seconds` | Timeout de conexión y de lectura del `RestClient`, en segundos (mínimo efectivo 250 ms; valor por defecto 5) |
| `app.jikan.cache-minutes` | Vigencia de cada entrada de caché en memoria, en minutos (mínimo 1; valor por defecto 15) |

En `src/test/resources/application.properties`:

```properties
app.jikan.base-url=http://localhost:9
app.jikan.timeout-seconds=1
app.jikan.cache-minutes=1
```

Así, las pruebas de integración que llaman a `/api/jikan/buscar` fallan rápido contra el puerto 9 y ejercitan de forma determinista el respaldo local, sin depender de Internet. Las pruebas unitarias de `JikanService` levantan su propio servidor HTTP falso para probar el camino exitoso, la caché y los errores.

## Funcionamiento paso a paso

1. **Validación de la consulta**
   - `q` se recorta con `trim()`. Si queda vacío o tiene menos de 2 caracteres, no se llama a Jikan y se devuelve `{"disponible": true, "fuente": "jikan", "resultados": []}`.
   - `limite` se limita al rango `1..20` (por defecto 12).
2. **Caché**
   - La clave es `q.toLowerCase() + "|" + limite`.
   - Si existe una entrada y su instante de expiración es posterior a `Instant.now()`, se devuelve la respuesta cacheada sin hacer la petición HTTP.
   - Solo se cachean las respuestas exitosas de Jikan, no los respaldos locales.
   - La caché es un `ConcurrentHashMap` en memoria del proceso: se pierde al reiniciar y no se comparte entre instancias.
3. **Llamada a Jikan**
   - `GET {base-url}/anime?q={q}&limit={limite}&sfw=true` con `RestClient` y `SimpleClientHttpRequestFactory` configurado con timeout de conexión y lectura.
4. **Interpretación de la respuesta**
   - Se espera un objeto con un arreglo `data`. Cada elemento se transforma en `JikanResultadoDto`:
     - `malId` ← `mal_id`
     - `titulo` ← `title` (obligatorio; si falta, el elemento se descarta)
     - `tituloIngles` ← `title_english`
     - `imagenUrl` ← `images.jpg.large_image_url` o, si falta, `images.jpg.image_url`
     - `sinopsis` ← `synopsis`
     - `anio` ← `year` o, si falta, `aired.prop.from.year`
     - `puntuacion` ← `score`
     - `tipo` ← `type`
     - `episodios` ← `episodes`
     - `generos` ← nombres de `genres[].name`
   - Se respeta el límite solicitado.
5. **Respuesta exitosa**

```json
{
  "disponible": true,
  "fuente": "jikan",
  "resultados": [
    {
      "malId": 52991,
      "titulo": "Sousou no Frieren",
      "tituloIngles": "Frieren: Beyond Journey's End",
      "imagenUrl": "https://cdn.myanimelist.net/images/anime/1015/138006l.jpg",
      "sinopsis": "During their decade-long quest...",
      "anio": 2023,
      "puntuacion": 9.29,
      "tipo": "TV",
      "episodios": 28,
      "generos": ["Adventure", "Drama", "Fantasy"]
    }
  ]
}
```

6. **Respaldo local ante cualquier fallo**
   - Cualquier excepción del cliente HTTP (timeout, conexión rechazada, error 4xx/5xx, JSON inválido, etc.) se captura, se registra un `WARN` (`"Jikan no disponible (...). Se usará el catálogo local."`) y se responde:

```json
{
  "disponible": false,
  "fuente": "local",
  "resultados": [ /* AnimeResumenDto adaptados a JikanResultadoDto */ ]
}
```

   - El respaldo usa `AnimeService.buscar(consulta, null, null, null, null, "popularidad", 0, limiteSeguro, null)` sobre H2: busca el texto en título, título original y sinopsis del catálogo local, ordena por popularidad y limita los resultados.
   - El mapeo local rellena `malId` con el id local del anime (el identificador de AnimeWorld), `tituloIngles` con `tituloOriginal`, `imagenUrl` con la portada local y el resto de campos con los datos del catálogo.

## Contrato de la respuesta

`JikanRespuestaDto`:

| Campo | Tipo | Significado |
|---|---|---|
| `disponible` | boolean | `true` si Jikan respondió; `false` si se usó el respaldo local |
| `fuente` | string | `"jikan"` o `"local"` |
| `resultados` | lista | `JikanResultadoDto` |

`JikanResultadoDto`: `malId`, `titulo`, `tituloIngles`, `imagenUrl`, `sinopsis`, `anio`, `puntuacion`, `tipo`, `episodios`, `generos`.

La búsqueda Jikan es pública (no requiere sesión ni CSRF porque es `GET`) y no modifica la base de datos: los resultados externos no se insertan automáticamente en el catálogo.

## Comportamiento observado en ejecución real

En la verificación de extremo a extremo con el JAR y la base persistente, sin salida a Internet hacia `api.jikan.moe`, la petición `GET /api/jikan/buscar?q=naruto&limite=3` respondió tras el timeout con `disponible: false`, `fuente: "local"` y el resultado local `Naruto Shippuden`. El log registró el aviso de Jikan no disponible. Cuando hay conectividad, la misma petición devuelve `fuente: "jikan"` y los datos de MyAnimeList.

## Pruebas relacionadas

`src/test/java/pe/edu/iesptecnojuliaca/animeworld/service/JikanServiceTest.java` usa un `HttpServer` falso (`com.sun.net.httpserver`) y cubre:

| Prueba | Qué verifica |
|---|---|
| `parseaLaRespuestaDeJikanYExtraeCamposPrincipales` | Mapeo de `mal_id`, títulos, imagen, sinopsis, año, puntuación, tipo, episodios y géneros |
| `reutilizaLaCacheEnConsultasRepetidasDentroDelTtl` | Dos consultas iguales dentro del TTL generan una sola llamada al servidor |
| `usaElCatalogoLocalCuandoJikanRespondeConError` | Un `500` de Jikan activa el respaldo local con `fuente: "local"` |
| `ignoraConsultasDemasiadoCortasSinLlamarAlServidor` | Textos de menos de 2 caracteres no llaman al servidor |
| `usaRespaldoLocalSiLaRespuestaNoEsJsonValido` | Una respuesta no JSON activa el respaldo local sin romper la API |

Además, `AnimeWorldApiIntegrationTest.jikanConRespaldoLocalRespondeSinPerderElCatalogo`, `SeguridadIntegrationTest.recursosPublicosYPaginasEstaticasSonAccesiblesSinSesion` y `AnimeWorldUiSeleniumTest.administradorAccedeAlPanelGestionaTabsYPruebaElRespaldoLocalDeJikan` comprueban el respaldo local contra la configuración de pruebas.

## Límites conocidos

- La caché es local al proceso y no tiene límite de tamaño ni política de eviction más allá del TTL; para un uso intensivo se sustituiría por Caffeine/Redis.
- Jikan impone límites de tasa propios; ante un `429` el servicio responderá con el catálogo local, que es el comportamiento previsto.
- No existe reintento automático ni circuit breaker; el timeout y la caché son las salvaguardas actuales.
