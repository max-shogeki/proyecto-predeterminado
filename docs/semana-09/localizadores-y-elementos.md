# Localizadores tradicionales y manejo de elementos

## 1. El DOM y los localizadores

El **DOM** (Document Object Model) es el árbol de objetos que el navegador construye a partir del HTML. Selenium WebDriver no "ve" la página: recibe del navegador una representación del DOM y localiza nodos mediante una estrategia de búsqueda.

Un **localizador** es la combinación de una estrategia (`By.id`, `By.cssSelector`, etc.) y un valor (`"titulo-principal"`, `"#tabla-libros tbody tr"`). Selenium 4 ofrece ocho estrategias tradicionales.

## 2. Las ocho estrategias

| Estrategia | Método | Cuándo usarla | Ejemplo |
|---|---|---|---|
| Identificador | `By.id` | El elemento tiene `id` único y estable | `By.id("btn-evaluar")` |
| Nombre | `By.name` | Formularios con atributo `name` | `By.name("buscarLibro")` |
| Clase | `By.className` | Grupos de elementos con la misma clase | `By.className("nav-link")` |
| Etiqueta | `By.tagName` | Contar o recorrer todos los nodos de un tipo | `By.tagName("th")` |
| Texto de enlace | `By.linkText` | Enlaces con texto exacto | `By.linkText("Catálogo")` |
| Texto parcial | `By.partialLinkText` | Enlaces con texto variable | `By.partialLinkText("Prést")` |
| Selector CSS | `By.cssSelector` | Combinaciones de id, clase, atributo y jerarquía | `By.cssSelector("#tabla-libros tbody tr.fila-libro")` |
| XPath | `By.xpath` | Texto, posición y ejes del árbol | `By.xpath("//button[@id='btn-evaluar']")` |

### `By.id`

```java
WebElement titulo = driver.findElement(By.id("titulo-principal"));
assertEquals("Biblioteca Virtual - IESTP Manuel Núñez Butrón", titulo.getText());
```

Es la estrategia preferida: el `id` debe ser único en el documento y no cambia con el estilo.

### `By.name`

```java
WebElement buscador = driver.findElement(By.name("buscarLibro"));
assertEquals("search", buscador.getDomAttribute("type"));
```

Útil en formularios. Varios controles pueden compartir `name` (por ejemplo, radios), en cuyo caso `findElements` devuelve todos.

### `By.className`

```java
List<WebElement> enlaces = driver.findElements(By.className("nav-link"));
assertEquals(4, enlaces.size());
```

`className` no acepta varios valores separados por espacio. Para eso se usa CSS: `By.cssSelector(".nav-link.activo")`.

### `By.tagName`

```java
List<WebElement> encabezados = driver.findElements(By.tagName("th"));
assertEquals(5, encabezados.size());
```

Adecuado para recorrer estructuras completas (filas, celdas, párrafos, encabezados).

### `By.linkText` y `By.partialLinkText`

```java
driver.findElement(By.linkText("Catálogo")).click();
driver.findElement(By.partialLinkText("Prést")).click();
```

Solo funcionan con etiquetas `<a>`. El texto debe coincidir con el texto visible, incluidos espacios internos.

### `By.cssSelector`

```java
driver.findElement(By.cssSelector("#form-prestamo input[name='stock']"));
driver.findElement(By.cssSelector("#tabla-libros tbody tr:nth-child(1) td.titulo-libro"));
driver.findElements(By.cssSelector("select#filtro-categoria > option"));
```

Ventajas: es rápido, legible y permite combinaciones que `id`, `name` o `className` no cubren. `:nth-child(n)` permite seleccionar por posición.

### `By.xpath`

```java
driver.findElement(By.xpath("//table[@id='tabla-libros']//th[normalize-space()='Autor']"));
driver.findElement(By.xpath("//table[@id='tabla-libros']/tbody/tr[3]/td[1]"));
```

XPath permite buscar por texto (`normalize-space()='Autor'`), por posición (`tr[3]`) y por relaciones del árbol. Conviene reservarlo para lo que CSS no puede expresar; los XPath largos y absolutos (`/html/body/div[2]/...`) son frágiles.

## 3. Ejes de XPath

| Eje | Significado | Ejemplo |
|---|---|---|
| `following-sibling::` | Hermanos posteriores | `//label[@for='estudiante']/following-sibling::select` |
| `preceding-sibling::` | Hermanos anteriores | `//select[@id='estudiante']/preceding-sibling::label` |
| `parent::` | Padre directo | `//input[@id='stock']/parent::div/label` |
| `ancestor::` | Ancestros | `//input[@id='stock']/ancestor::section[1]` |
| `descendant::` | Descendientes | `//form[@id='form-prestamo']/descendant::button` |

Los ejes permiten localizar un elemento a partir de otro más estable, por ejemplo el `label` a partir del `input`.

## 4. Manejo de elementos

### Iterar listas

```java
for (WebElement fila : driver.findElements(By.cssSelector("#tabla-libros tbody tr.fila-libro"))) {
    System.out.println(fila.findElement(By.className("titulo-libro")).getText());
}
```

`findElements` devuelve una lista vacía si no hay coincidencias; **no lanza** `NoSuchElementException`. `findElement`, en cambio, sí lanza la excepción si no encuentra nada.

### Buscar dentro de un elemento

```java
WebElement primeraFila = driver.findElements(By.cssSelector("tr.fila-libro")).get(0);
WebElement autor = primeraFila.findElement(By.className("autor-libro"));
```

Buscar dentro de una fila limita el ámbito y evita coincidencias accidentales con otras filas.

### Atributos, propiedades y estado

| Método | Devuelve | Ejemplo |
|---|---|---|
| `getDomAttribute("name")` | Valor del atributo HTML | `"codigoPrestamo"` |
| `getDomProperty("value")` | Valor actual de la propiedad del DOM | `"PR-2026-0001"` |
| `getDomProperty("textContent")` | Texto original del nodo | `"Título"` |
| `getText()` | Texto **renderizado** (aplica CSS) | `"TÍTULO"` |
| `isDisplayed()` | Si es visible | `false` para el modal cerrado |
| `isEnabled()` | Si acepta interacción | `false` para un campo `disabled` |
| `isSelected()` | Si está marcado/seleccionado | Radios y checkboxes |

**Lección observada:** los encabezados de la tabla tienen `text-transform: uppercase` en CSS. `getText()` devuelve `TÍTULO`, mientras que `textContent` devuelve `Título`. Conocer la diferencia evita aserciones falsas.

### Controles `Select`

```java
Select filtro = new Select(driver.findElement(By.id("filtro-categoria")));
filtro.selectByVisibleText("Desarrollo Web");
assertEquals("Desarrollo Web", filtro.getFirstSelectedOption().getText());
```

`Select` ofrece `selectByVisibleText`, `selectByValue`, `selectByIndex`, `getOptions()`, `getAllSelectedOptions()` y `isMultiple()`.

### Streams de Java

```java
List<String> categorias = filas.stream()
        .map(fila -> fila.findElement(By.className("categoria-libro")).getText())
        .filter(categoria -> categoria.contains("Desarrollo"))
        .toList();
```

Combinar Selenium con la API de streams permite construir verificaciones declarativas sobre colecciones de elementos.

## 5. Buenas prácticas de localización

1. **Preferir `id`** cuando existe y es estable; luego `name` y CSS.
2. **Evitar XPath absolutos** y expresiones que dependan de la posición global del documento.
3. **No usar textos que cambian** con el idioma o el contenido dinámico si existe un atributo estable.
4. **Acotar la búsqueda** a un contenedor (`fila.findElement(...)`) para evitar ambigüedad.
5. **Nombrar los localizadores** en constantes o en Page Objects (semana 14) para no repetir cadenas.
6. **Esperar** a que el elemento exista antes de interactuar (semana 12).
7. **No depender del estilo** (`className` con clases de presentación) si existe una alternativa semántica.

## 6. Resultados y aprendizajes

- 19 pruebas nuevas, todas correctas, sobre Chrome headless.
- Se comprobó que distintas estrategias llegan al mismo elemento.
- Se detectó la diferencia entre `getText()` y `textContent` por el CSS de los encabezados.
- Se verificó que una tabla cargada por `fetch` requiere esperar a que aparezcan las filas antes de iterar.
- `findElements` es más seguro que `findElement` para comprobar ausencias: devuelve una lista vacía.

## 7. Solución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `NoSuchElementException` | El elemento no existe, cambió el `id` o la página aún no cargó | Revisar el DOM y esperar con `WebDriverWait` |
| `InvalidSelectorException` | XPath o CSS mal formado | Validar la expresión en DevTools |
| `StaleElementReferenceException` | El DOM se regeneró después de obtener el elemento | Volver a localizar el elemento |
| Texto comparado no coincide | `getText()` aplica estilos (mayúsculas, recorte) | Comparar con `textContent` o normalizar |
| `findElements` devuelve 0 | El selector no coincide o el contenido es dinámico | Verificar en DevTools y esperar la carga |
