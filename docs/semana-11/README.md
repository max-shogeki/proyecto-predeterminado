# Semana 11 — Localizadores avanzados: relativos y `Select`

| Elemento | Detalle |
|---|---|
| Tema | Localizadores relativos (`near`, `left`, `right`, `top`, `down`) y selección de elementos `Select` |
| Indicador de logro | Implementa estrategias avanzadas de localización de elementos HTML usando Selenium WebDriver |
| Instrumento | Rúbrica |

## Evidencias

1. **Bloque de localizadores relativos** en [`laboratorio.html`](../../src/main/resources/static/laboratorio.html): cuadrícula de cinco celdas con un ancla central.
2. **Bloque de selección múltiple** con `#generos` y confirmación en la interfaz.
3. **`LocalizadoresRelativosTest`** (`src/test/java/.../selenium/LocalizadoresRelativosTest.java`): 6 pruebas con `above`, `below`, `toLeftOf`, `toRightOf`, `near` y combinaciones sobre el formulario real.
4. **`SelectTest`** (`src/test/java/.../selenium/SelectTest.java`): 6 pruebas de listas simples y múltiples.
5. [Guía de localizadores relativos y Select](localizadores-relativos-select.md).
6. [Matriz de localizadores avanzados](matriz-localizadores-avanzados.md) y [rúbrica](rubrica.md).
7. Capa de interfaz 11 registrada en [evolución de capas](../interfaz/capas.md): transiciones suaves y acento en la navegación activa.

## Localizadores relativos cubiertos

| Estrategia | Método | Referencia | Resultado | Prueba |
|---|---|---|---|---|
| Arriba | `above(ancla)` | `#celda-ancla` | `#celda-arriba` | CP-S11-01 |
| Abajo | `below(ancla)` | `#celda-ancla` | `#celda-abajo` | CP-S11-02 |
| Izquierda | `toLeftOf(ancla)` | `#celda-ancla` | `#celda-izquierda` | CP-S11-03 |
| Derecha | `toRightOf(ancla)` | `#celda-ancla` | `#celda-derecha` | CP-S11-04 |
| Cercanas | `near(ancla)` | `#celda-ancla` | Las cuatro vecinas | CP-S11-05 |
| Formulario real | `below` / `toRightOf` | `#label-stock`, `#label-buscar`, `#label-estudiante` | `#stock`, `#buscar-libro`, `#estudiante` | CP-S11-06 |

## Operaciones `Select` cubiertas

| Operación | Método | Prueba |
|---|---|---|
| Leer opciones y tipo | `getOptions()`, `isMultiple()` | CP-S11-07 |
| Seleccionar por texto | `selectByVisibleText()` | CP-S11-08 |
| Seleccionar por valor | `selectByValue()` | CP-S11-09 |
| Seleccionar por índice | `selectByIndex()` | CP-S11-09 |
| Deseleccionar | `deselectByVisibleText()`, `deselectAll()` | CP-S11-10 |
| Filtrar el catálogo | `Select` sobre `#filtro-categoria` | CP-S11-11 |
| Elegir estudiante | `Select` sobre `#estudiante` | CP-S11-12 |

## Resultados verificados

```text
Tests run: 78, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

| Grupo | Pruebas | Resultado |
|---|---|---|
| Semanas 3–4 (unitarias) | 32 | Correctas |
| Semana 8 (WebDriver) | 5 | Correctas |
| Semana 9 (localizadores y elementos) | 19 | Correctas |
| Semana 10 (interacciones DOM) | 10 | Correctas |
| Semana 11 (relativos y Select) | 12 | Correctas |
| **Total** | **78** | **0 fallos** |

## Cómo ejecutar

```bash
./mvnw test -Dtest=LocalizadoresRelativosTest   # solo relativos
./mvnw test -Dtest=SelectTest                   # solo Select
./mvnw test                                     # suite completa
```

Para revisar el laboratorio manualmente: `./mvnw spring-boot:run` y abrir `http://localhost:8080/laboratorio.html`.
