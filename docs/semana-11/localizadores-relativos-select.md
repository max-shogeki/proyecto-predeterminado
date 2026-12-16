# Localizadores relativos y clase `Select`

## 1. Localizadores relativos

Los **localizadores relativos** (Selenium 4) permiten encontrar un elemento a partir de la posición de otro. En lugar de describir todo el camino desde la raíz del DOM, se indica una relación espacial: *arriba de*, *debajo de*, *a la izquierda de*, *a la derecha de* o *cerca de*.

```java
WebElement ancla = driver.findElement(By.id("celda-ancla"));

WebElement arriba = driver.findElement(
        RelativeLocator.with(By.className("celda")).above(ancla));
```

La clase se importa desde:

```java
import org.openqa.selenium.support.locators.RelativeLocator;
```

### Métodos disponibles

| Método | Relación | Equivalente visual |
|---|---|---|
| `above(elemento)` | El elemento está arriba | ↑ |
| `below(elemento)` | El elemento está abajo | ↓ |
| `toLeftOf(elemento)` | El elemento está a la izquierda | ← |
| `toRightOf(elemento)` | El elemento está a la derecha | → |
| `near(elemento)` | El elemento está a menos de 50 px | ◎ |

Se pueden **encadenar** relaciones:

```java
WebElement celda = driver.findElement(
        RelativeLocator.with(By.className("celda"))
                .above(driver.findElement(By.id("celda-abajo")))
                .toRightOf(driver.findElement(By.id("celda-izquierda"))));
```

### Cómo funciona

Selenium obtiene el rectángulo (`getBoundingClientRect`) de la referencia y de cada candidato, y aplica un filtro geométrico. Por eso:

- Los elementos deben estar **renderizados y visibles**: un elemento oculto no tiene rectángulo y no se encuentra con localizadores relativos.
- El resultado depende del **diseño responsive**: si la ventana cambia de tamaño y los elementos se reacomodan, la relación puede dejar de cumplirse.
- `near` usa una distancia fija de **50 píxeles**; no es configurable.
- Se recomienda fijar el tamaño de ventana (en `DriverFactory` es `1366×900`) para que el diseño sea determinista.

### Uso responsable

Los localizadores relativos son útiles cuando:

- El elemento no tiene un atributo estable propio.
- La relación espacial es parte del requisito (por ejemplo, "el mensaje de error aparece debajo del campo").
- Se quiere evitar un XPath largo y frágil.

No conviene usarlos cuando:

- Existe un `id` o `data-testid` estable.
- El diseño cambia con facilidad (responsive, columnas, temas).
- El elemento está oculto o fuera del viewport.

## 2. Clase `Select`

La clase `Select` envuelve un elemento `<select>` y ofrece operaciones de alto nivel, en lugar de manipular opciones una por una.

```java
Select select = new Select(driver.findElement(By.id("filtro-categoria")));
```

### Operaciones principales

| Método | Descripción |
|---|---|
| `getOptions()` | Todas las opciones (`List<WebElement>`) |
| `getAllSelectedOptions()` | Opciones seleccionadas |
| `getFirstSelectedOption()` | Primera opción seleccionada en orden del DOM |
| `isMultiple()` | Indica si el `select` acepta varias selecciones |
| `selectByVisibleText(texto)` | Selecciona por el texto visible |
| `selectByValue(valor)` | Selecciona por el atributo `value` |
| `selectByIndex(indice)` | Selecciona por posición (base 0) |
| `deselectByVisibleText(texto)` | Deselecciona por texto |
| `deselectByValue(valor)` | Deselecciona por valor |
| `deselectByIndex(indice)` | Deselecciona por posición |
| `deselectAll()` | Limpia la selección (solo múltiples) |

### Listas simples

```java
Select filtro = new Select(driver.findElement(By.id("filtro-categoria")));
filtro.selectByVisibleText("Desarrollo Web");
assertEquals("Desarrollo Web", filtro.getFirstSelectedOption().getText());
```

En un `select` simple, seleccionar una opción reemplaza la anterior.

### Listas múltiples

```html
<select id="generos" multiple size="5">
    <option value="novela">Novela</option>
    <option value="poesia">Poesía</option>
    ...
</select>
```

```java
Select generos = new Select(driver.findElement(By.id("generos")));
assertTrue(generos.isMultiple());

generos.selectByVisibleText("Novela");
generos.selectByVisibleText("Ensayo");
assertEquals(2, generos.getAllSelectedOptions().size());

generos.deselectByVisibleText("Ensayo");
generos.deselectAll();
assertTrue(generos.getAllSelectedOptions().isEmpty());
```

**Detalle importante:** en una lista múltiple, `getFirstSelectedOption()` devuelve la primera opción seleccionada **en el orden del documento**, no la última que se seleccionó. Por eso, tras seleccionar `Ciencia ficción` y luego `Historia`, el primero sigue siendo `Ciencia ficción`.

### Eventos de la interfaz

Los cambios hechos con `Select` disparan los eventos `change` e `input` del elemento, por lo que los manejadores de JavaScript reaccionan igual que ante una selección manual. En Biblio, el filtro por categoría vuelve a renderizar la tabla y la lista de géneros actualiza el resumen visible.

### `Select` y listas no nativas

`Select` **solo** funciona con etiquetas `<select>`. Los componentes personalizados construidos con `div`, `ul` o `li` (por ejemplo, los de algunas librerías de UI) se manejan con clics y esperas, no con `Select`.

## 3. Casos implementados

| Caso | Escenario | Verificación |
|---|---|---|
| CP-S11-01 | `above` | La celda superior al ancla es `#celda-arriba` |
| CP-S11-02 | `below` | La celda inferior es `#celda-abajo` |
| CP-S11-03 | `toLeftOf` | La celda izquierda es `#celda-izquierda` |
| CP-S11-04 | `toRightOf` | La celda derecha es `#celda-derecha` |
| CP-S11-05 | `near` | Se recuperan las cuatro vecinas |
| CP-S11-06 | Relativos en formulario | `#stock` debajo de su label, `#estudiante` a la derecha del suyo, catálogo debajo de inicio |
| CP-S11-07 | Opciones y tipo | 5 géneros, `isMultiple() == true`, sin selección inicial |
| CP-S11-08 | Texto visible | Novela y Ensayo seleccionados; confirmación en pantalla |
| CP-S11-09 | Valor e índice | Ciencia ficción por valor; Historia por índice tras limpiar |
| CP-S11-10 | Deselección | De 3 a 2 seleccionados y luego 0 |
| CP-S11-11 | Filtro del catálogo | Desarrollo Web deja una sola fila: Spring Boot básico |
| CP-S11-12 | Estudiante | Por valor `2` y por texto `Carlos Ruiz (activo)` |

## 4. Resultados

```text
Tests run: 78, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## 5. Buenas prácticas

- Preferir atributos estables (`id`, `name`, `data-*`) antes que relaciones espaciales.
- Usar localizadores relativos para requisitos de posición reales o cuando no exista otra alternativa.
- Fijar el tamaño de ventana para que el layout sea reproducible.
- No usar relativos con elementos ocultos: no tienen geometría.
- En listas múltiples, recordar el orden del DOM al leer la primera opción.
- Deseleccionar explícitamente entre escenarios para evitar estados heredados.
- Verificar el efecto en la interfaz (filtros, resúmenes), no solo el estado del `select`.

## 6. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `NoSuchElementException` con relativos | Elemento oculto, fuera del viewport o layout distinto | Verificar visibilidad y tamaño de ventana |
| El localizador relativo encuentra otro elemento | Varios candidatos cumplen la relación | Acotar con `with(...)` o combinar relaciones |
| `UnexpectedTagNameException` | Se aplicó `Select` a un elemento que no es `<select>` | Verificar la etiqueta |
| `ElementNotSelectableException` | La opción está deshabilitada | Elegir otra opción o habilitarla |
| `getFirstSelectedOption()` devuelve otra opción | Lista múltiple con varias seleccionadas | Usar `getAllSelectedOptions()` |
| `deselectAll()` lanza excepción | El `select` no es múltiple | Usar `selectBy...` para reemplazar la opción |
