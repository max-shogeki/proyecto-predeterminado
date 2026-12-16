# Matriz de localizadores avanzados — Semana 11

## Localizadores relativos

| Elemento buscado | Estrategia | Referencia | Expresión | Prueba |
|---|---|---|---|---|
| Celda superior | `above` | `#celda-ancla` | `with(By.className("celda")).above(ancla)` | CP-S11-01 |
| Celda inferior | `below` | `#celda-ancla` | `with(By.className("celda")).below(ancla)` | CP-S11-02 |
| Celda izquierda | `toLeftOf` | `#celda-ancla` | `with(By.className("celda")).toLeftOf(ancla)` | CP-S11-03 |
| Celda derecha | `toRightOf` | `#celda-ancla` | `with(By.className("celda")).toRightOf(ancla)` | CP-S11-04 |
| Cuatro vecinas | `near` | `#celda-ancla` | `with(By.cssSelector(".celda:not(.ancla)")).near(ancla)` | CP-S11-05 |
| Campo stock | `below` | `#label-stock` | `with(By.tagName("input")).below(label)` | CP-S11-06 |
| Buscador | `toRightOf` | `#label-buscar` | `with(By.tagName("input")).toRightOf(label)` | CP-S11-06 |
| Select de estudiante | `toRightOf` | `#label-estudiante` | `with(By.tagName("select")).toRightOf(label)` | CP-S11-06 |
| Sección catálogo | `below` | `#seccion-inicio` | `with(By.id("seccion-catalogo")).below(inicio)` | CP-S11-06 |

## Operaciones `Select`

| Elemento | Tipo | Opciones | Operaciones probadas | Prueba |
|---|---|---|---|---|
| `#generos` | Múltiple | Novela, Poesía, Ensayo, Ciencia ficción, Historia | `getOptions`, `isMultiple`, `selectByVisibleText`, `selectByValue`, `selectByIndex`, `deselectByVisibleText`, `deselectAll`, `getAllSelectedOptions`, `getFirstSelectedOption` | CP-S11-07 a CP-S11-10 |
| `#filtro-categoria` | Simple | Todas, Programación, Desarrollo Web, Pruebas de Software | `selectByVisibleText`, filtrado de la tabla | CP-S11-11 |
| `#estudiante` | Simple | Vacío, Juan Perez, Maria Lopez, Carlos Ruiz | `selectByValue`, `selectByVisibleText` | CP-S11-12 |

## Estados esperados de `#generos`

| Acción | `getAllSelectedOptions()` | Texto en `#generos-seleccionados` |
|---|---|---|
| Inicio | `[]` | `Sin selección` |
| Seleccionar Novela y Ensayo | `[Novela, Ensayo]` | `Seleccionados: Novela, Ensayo` |
| Seleccionar Novela, Poesía e Historia y deseleccionar Poesía | `[Novela, Historia]` | `Seleccionados: Novela, Historia` |
| `deselectAll()` | `[]` | `Sin selección` |

## Datos de referencia

| Dato | Valor |
|---|---|
| URL del laboratorio | `http://localhost:{puerto}/laboratorio.html` |
| Ancla | `#celda-ancla` con texto `Ancla` |
| Celdas vecinas | `#celda-arriba`, `#celda-abajo`, `#celda-izquierda`, `#celda-derecha` |
| Ventana de prueba | `1366×900` fijada por `DriverFactory` |
| Distancia de `near` | 50 px (valor fijo de Selenium) |
| Confirmación de géneros | `#confirmacion-generos` |
