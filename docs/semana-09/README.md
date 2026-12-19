# Semana 9 — Manejo de elementos y localizadores tradicionales

| Elemento | Detalle |
|---|---|
| Tema | Localizadores tradicionales en Selenium; manejo de elementos en Selenium WebDriver; selectores básicos |
| Indicador de logro | Identifica elementos DOM de una página e implementa iteraciones con elementos web |
| Instrumento | Rúbrica |

## Evidencias

1. **`LocalizadoresTest`** (`src/test/java/.../selenium/LocalizadoresTest.java`): 10 pruebas que aplican las ocho estrategias tradicionales de localización y los ejes de XPath.
2. **`ManejoElementosTest`** (`src/test/java/.../selenium/ManejoElementosTest.java`): 9 pruebas de iteración, búsqueda anidada, atributos, propiedades, estados, `Select`, streams y visibilidad del modal.
3. **Atributo `name="evaluar"`** agregado al botón de evaluación en `index.html` para demostrar `By.name` sobre un control de formulario.
4. [Guía de localizadores y manejo de elementos](localizadores-y-elementos.md).
5. [Matriz de localizadores](matriz-localizadores.md): elemento → estrategia → prueba que la valida.
6. [Rúbrica de autoevaluación](rubrica.md).
7. Capa de interfaz 09 registrada en [evolución de capas](../interfaz/capas.md): encabezado de tabla, resaltado de filas y barra lateral en estados.

## Estrategias de localización cubiertas

| Estrategia | Ejemplo en Biblio | Prueba |
|---|---|---|
| `By.id` | `#titulo-principal` | CP-S09-01 |
| `By.name` | `name="buscarLibro"` | CP-S09-02 |
| `By.className` | `nav-link` | CP-S09-03 |
| `By.tagName` | `th`, `h2` | CP-S09-04 |
| `By.linkText` | `Catálogo` | CP-S09-05 |
| `By.partialLinkText` | `Prést` | CP-S09-06 |
| `By.cssSelector` | `#tabla-libros tbody tr.fila-libro` | CP-S09-07 |
| `By.xpath` | `//table[@id='tabla-libros']//th[...]` | CP-S09-08 |
| Ejes XPath | `following-sibling`, `parent`, `ancestor` | CP-S09-09 |
| Equivalencia | Mismo botón por id, name, CSS y XPath | CP-S09-10 |

## Casos de prueba

| Caso | Escenario | Verificación principal |
|---|---|---|
| CP-S09-01 | Localizar por `id` | Título `H1` con el texto esperado |
| CP-S09-02 | Localizar por `name` | Buscador visible, tipo `search`, placeholder correcto |
| CP-S09-03 | Localizar por clase | 4 enlaces de menú con sus textos |
| CP-S09-04 | Localizar por etiqueta | 5 encabezados `th` y 4 secciones `h2` |
| CP-S09-05 | Enlace por texto exacto | Navegación a `#seccion-catalogo` y clase `activo` |
| CP-S09-06 | Enlace por texto parcial | Enlace `Préstamo` y varias coincidencias |
| CP-S09-07 | Selector CSS compuesto | Filas, opciones, `input[name='stock']`, botón submit |
| CP-S09-08 | XPath por texto y posición | Encabezado `Autor`, tercera fila, botón de evaluación |
| CP-S09-09 | Ejes XPath | `select` hermano, `label` padre y `section` ancestro |
| CP-S09-10 | Estrategias equivalentes | Mismo texto con id, name, CSS y XPath |
| CP-S09-11 | Iterar filas | Listas de títulos, autores, categorías y años |
| CP-S09-12 | Búsqueda anidada | 5 celdas por fila; autor y categoría de la segunda fila |
| CP-S09-13 | Atributos y propiedades | Campo de código deshabilitado y de solo lectura |
| CP-S09-14 | `Select` | 4 opciones de categoría; selección por texto y por valor |
| CP-S09-15 | Escribir y limpiar | Filtro `Spring` → 1 fila; limpiar → 3 filas; `ZZZ` → sin resultados |
| CP-S09-16 | Estado de enlaces | La clase `activo` cambia al navegar a Préstamo |
| CP-S09-17 | Estructura DOM | 1 `thead`, 1 `tbody`, 3 filas y 5 celdas por fila |
| CP-S09-18 | Streams | Filtrar categorías y comprobar el año 2024 |
| CP-S09-19 | Visibilidad | El modal inicia oculto, muestra datos y se cierra |

## Resultados verificados

```text
Tests run: 56, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Grupo | Pruebas | Resultado |
|---|---|---|
| Semanas 3–4 (unitarias) | 32 | Correctas |
| Semana 8 (WebDriver) | 5 | Correctas |
| Semana 9 (localizadores) | 10 | Correctas |
| Semana 9 (manejo de elementos) | 9 | Correctas |
| **Total** | **56** | **0 fallos** |

## Cómo ejecutar

```bash
./mvnw test -Dtest=LocalizadoresTest       # solo localizadores
./mvnw test -Dtest=ManejoElementosTest     # solo manejo de elementos
./mvnw test                                # suite completa
```

Las pruebas se ejecutan en Chrome headless sobre un puerto aleatorio; no es necesario levantar la aplicación a mano.
