# Capa de interfaz 17 — experiencia ampliada de Biblio

La capa 17 amplía `index.html` con funcionalidades reales apoyadas en la API REST, sin renombrar `id`, clases ni textos verificados por la suite Selenium de las semanas 7–16. El pie identifica la capa vigente en `#version-interfaz` (`Capa de interfaz 17 · Semana 17 · Experiencia ampliada`) y todos los estilos nuevos viven al final de `styles.css` bajo el comentario `Capa de interfaz 17`.

## 1. Funcionalidades añadidas

### Portada e indicadores
- **Panel de indicadores reales** alimentado por `GET /api/catalogo/resumen`: libros registrados (`#total-libros`), estudiantes (`#total-estudiantes`), ejemplares totales (`#total-ejemplares`), ejemplares disponibles (`#total-disponibles`) y límite de préstamos activos (`#max-prestamos`).
- **Libro destacado** (`#libro-destacado`): muestra la recomendación con autor, categoría, año, stock, resumen, etiquetas y un botón para abrir su ficha.
- **Acciones rápidas**: ir al catálogo (`#btn-ir-catalogo`), ir a evaluar un préstamo (`#btn-ir-evaluar`) e imprimir el catálogo (`#btn-imprimir`).
- **Indicador de estado de la API** (`#estado-api`) en la cabecera y **botón de tema** (`#btn-tema`) con preferencia persistente y respeto de `prefers-color-scheme`.

### Catálogo
- **Búsqueda ampliada** por título, autor, categoría y etiquetas, normalizando mayúsculas y tildes.
- **Ordenamiento** (`#ordenar-libros`): orden original, título A–Z/Z–A, año reciente/antiguo y mayor disponibilidad.
- **Filtro por año** (`#filtro-anio`) poblado dinámicamente con los años del catálogo.
- **Filtros rápidos**: chips de categoría (`.chip-categoria`) sincronizados con `#filtro-categoria` y botones de estado `#btn-solo-disponibles` y `#btn-solo-favoritos` con `aria-pressed`.
- **Favoritos persistentes** en `localStorage`: estrella por fila (`.boton-favorito`) y botón en la ficha (`#btn-favorito-detalle`), con notificación toast (`#toast`).
- **Contador de resultados** (`#resumen-resultados`), estado vacío con botón de restablecimiento (`#acciones-vacio`, `#btn-restablecer-vacio`) y estado de carga inicial.
- **Paneles de colección** bajo la tabla: distribución por categoría con barras de progreso accesibles (`#lista-categorias`) y estado de la colección (`#estado-coleccion`: ejemplares, disponibles, títulos con stock, rango de años y libro más reciente).
- **Ver disponibilidad** (`#btn-disponibilidad`) consulta el resumen real y conserva el estado asíncrono `#estado-disponibilidad` (`Disponibilidad: 3 títulos con ejemplares`).

### Ficha del libro (modal)
- Conserva `#modal-libro`, `#cerrar-modal`, `#detalle-titulo`, `#detalle-autor`, `#detalle-categoria`, `#detalle-anio`, `#detalle-disponibilidad` y `#btn-cerrar-detalle`.
- Agrega stock, ubicación, edición, páginas, idioma, ISBN, resumen y etiquetas (`#detalle-stock`, `#detalle-ubicacion`, `#detalle-edicion`, `#detalle-paginas`, `#detalle-idioma`, `#detalle-isbn`, `#detalle-resumen`, `#detalle-etiquetas`).
- Acciones para guardar en favoritos y **Usar en préstamo** (`#btn-usar-prestamo`), que cierra la ficha y carga el stock del libro en el formulario de préstamo.
- Gestión de foco: foco inicial en el cierre, trampa de `Tab`, cierre con `Escape` o clic en el fondo, bloqueo del desplazamiento y restauración del foco al elemento que abrió la ficha.

### Evaluación de préstamos
- Conserva `#form-prestamo`, `#estudiante` (4 opciones), `#stock`, `#prestamos-activos`, `#codigo-prestamo` (`PR-2026-0001`, solo lectura y deshabilitado), `#btn-evaluar` (`Evaluar préstamo`), `#btn-reset` (`Limpiar formulario`) y `#resultado-prestamo` (`✅ Préstamo AUTORIZADO` / `❌ Préstamo DENEGADO`).
- **Información del estudiante** (`#info-estudiante`): nombre, estado activo/inactivo y límite de préstamos, tomada de `GET /api/estudiantes`.
- **Desglose de reglas** (`#detalle-evaluacion`, `#motivo-evaluacion`, `#reglas-evaluacion`): estudiante registrado, estudiante activo, stock disponible y límite de préstamos activos, con marcas de cumple/incumple y motivo textual desde `GET /api/prestamos/evaluar-detalle`.
- **Validación previa** en el navegador para estudiante vacío, stock negativo y préstamos activos negativos.
- **Casos rápidos** (`.chip-caso`): autorizado, lector inactivo, sin stock y límite alcanzado.
- Los botones de las reglas y el resultado se anuncian con `aria-live`; el botón de evaluación evita envíos duplicados y se vuelve a habilitar al recibir la respuesta principal.

### Accesibilidad, teclado y ayuda
- Atajos: `/` enfoca el buscador, `Escape` cierra la ficha y `Alt+1…4` navega a Inicio, Catálogo, Préstamo y Ayuda (documentados en `#seccion-ayuda`).
- Preguntas frecuentes con `<details>`/`<summary>` y lista de atajos con `<kbd>`.
- Foco visible, roles (`status`, `alert`, `progressbar`, `dialog`), `aria-pressed`, `aria-current`, `aria-busy` y textos alternativos en botones dinámicos.
- Estilos de impresión ampliados y ajustes responsive para cabecera, filtros, paneles, modales y notificaciones.
- Tema oscuro con variables CSS (`:root[data-tema="oscuro"]`) sin afectar el tema claro por defecto.

## 2. Extensiones de la API

| Método y ruta | Respuesta | Uso en la interfaz |
|---|---|---|
| `GET /libros` | Lista de 3 libros con `id`, `titulo`, `autor`, `categoria`, `anio`, `stock`, `isbn`, `resumen`, `ubicacion`, `etiquetas`, `paginas`, `edicion`, `idioma`, `destacado` | Tabla, filtros, favoritos, ficha y destacado |
| `GET /libros/{id}` | Libro por id (mismo contrato; `null` → cuerpo vacío si no existe) | Sin cambios de contrato |
| `GET /api/catalogo/resumen` | `totalLibros`, `totalEjemplares`, `ejemplaresDisponibles`, `titulosDisponibles`, `totalCategorias`, `categorias[]`, `anioMin`, `anioMax`, `totalEstudiantes`, `estudiantesActivos`, `libroMasReciente` | Indicadores, paneles y disponibilidad |
| `GET /api/estudiantes` | Lista de estudiantes con `id`, `nombre`, `activo` | Información del estudiante |
| `GET /api/prestamos/evaluar?idEstudiante=&stock=&prestamosActivos=` | `200` con `✅ Préstamo AUTORIZADO` o `400` con `❌ Préstamo DENEGADO` | Resultado principal del préstamo |
| `GET /api/prestamos/evaluar-detalle?idEstudiante=&stock=&prestamosActivos=` | `autorizado`, `mensaje`, `idEstudiante`, `estudiante`, `estudianteExiste`, `estudianteActivo`, `stock`, `prestamosActivos`, `maxPrestamos`, `incumplimientos[]`, `motivo` | Desglose de reglas |

`Libro` conserva el constructor de cuatro argumentos usado por las pruebas unitarias y `LibroRepository` mantiene exactamente los tres libros y su orden, de modo que `LibroServiceTest`, la colección Postman y las pruebas Selenium siguen siendo válidas.

## 3. Compatibilidad verificada con pruebas existentes

- Se conservan los 4 enlaces `.nav-link` (`Inicio`, `Catálogo`, `Préstamo`, `Ayuda`), los 4 `<h2>`, los 5 `<th>` y las 4 opciones de `#filtro-categoria` y `#estudiante`.
- Cada fila `.fila-libro` mantiene exactamente 5 `<td>`: las cuatro primeras con clases `titulo-libro`, `autor-libro`, `categoria-libro` y `anio-libro` (texto sin adornos) y la quinta sin atributo `class`; el botón `.boton-detalles` conserva el texto `Detalles`.
- Se conservan los localizadores relativos: `#buscar-libro` a la derecha de `#label-buscar`, `#stock` debajo de `#label-stock` y `#estudiante` a la derecha de `#label-estudiante`; no se agregaron nuevos `<input>` al formulario ni a la barra de herramientas.
- `#btn-limpiar` restablece texto, categoría, año, orden, disponibilidad, favoritos y el estado de disponibilidad; `#sin-resultados` sigue visible solo cuando no hay filas.
- Los textos verificados (`Biblioteca Virtual - IESTP Manuel Núñez Butrón`, `Catálogo de libros`, `Evaluar préstamo`, `Buscar`, `Limpiar`, `Ver disponibilidad`, `Detalles`, opciones de estudiante) no cambiaron.

## 4. Pruebas agregadas

| Prueba | Tipo | Casos |
|---|---|---|
| `CatalogoServiceTest` | JUnit 5 unitaria | 4 casos: totales, rango de años/reciente, estudiantes activos y distribución por categoría |
| `PrestamoDetalleTest` | JUnit 5 unitaria/parametrizada | 11 ejecuciones: autorizado, inactivo, sin stock, límite, inexistente con varios motivos y equivalencia con `evaluarPrestamoPorId` |
| `MejoraInterfazTest` | Selenium WebDriver | 6 casos: panel de indicadores, orden/filtros, favoritos, ficha ampliada y tema, desglose de reglas con casos rápidos y disponibilidad asíncrona |

## 5. Verificación

```bash
./mvnw clean test
```

Resultado esperado y verificado en `main`:

```text
Suite JUnit  : Tests run: 153, Failures: 0, Errors: 0, Skipped: 0
Suite TestNG : Total tests run: 11, Passes: 11, Failures: 0, Skips: 0
BUILD SUCCESS
```

Comprobación manual de la API con la aplicación en ejecución:

```bash
curl http://localhost:8080/api/catalogo/resumen
curl http://localhost:8080/api/estudiantes
curl "http://localhost:8080/api/prestamos/evaluar?idEstudiante=1&stock=2&prestamosActivos=0"
curl "http://localhost:8080/api/prestamos/evaluar-detalle?idEstudiante=2&stock=1&prestamosActivos=0"
```
