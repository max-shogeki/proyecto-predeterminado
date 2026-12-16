# Matriz de localizadores — Biblio

Matriz de referencia entre los elementos de la interfaz y las estrategias de localización utilizadas en las pruebas de la semana 9.

| Elemento | `id` | `name` | Clase | CSS | XPath | Prueba |
|---|---|---|---|---|---|---|
| Título de la página | `titulo-principal` | — | — | `#titulo-principal` | `//h1[@id='titulo-principal']` | CP-S09-01 |
| Buscador | `buscar-libro` | `buscarLibro` | — | `#buscar-libro` | `//input[@name='buscarLibro']` | CP-S09-02 |
| Enlaces del menú | `nav-*` | — | `nav-link` | `.nav-link` | `//nav[@id='menu-principal']/a` | CP-S09-03 |
| Encabezados de tabla | — | — | — | `#tabla-libros th` | `//table[@id='tabla-libros']//th` | CP-S09-04 |
| Enlace Catálogo | `nav-catalogo` | — | `nav-link` | `#nav-catalogo` | `//a[text()='Catálogo']` | CP-S09-05 |
| Enlace Préstamo | `nav-prestamo` | — | `nav-link` | `#nav-prestamo` | `//a[contains(text(),'Prést')]` | CP-S09-06 |
| Filas de libros | — | — | `fila-libro` | `#tabla-libros tbody tr.fila-libro` | `//table[@id='tabla-libros']/tbody/tr` | CP-S09-07 |
| Opciones de categoría | `filtro-categoria` | `categoria` | — | `select#filtro-categoria > option` | `//select[@id='filtro-categoria']/option` | CP-S09-07 |
| Campo stock | `stock` | `stock` | — | `input[name='stock']` | `//input[@id='stock']` | CP-S09-07 |
| Botón evaluar | `btn-evaluar` | `evaluar` | `boton primario` | `#form-prestamo button[type='submit']` | `//button[normalize-space()='Evaluar préstamo']` | CP-S09-08/10 |
| Tercera fila, primer título | — | — | — | `tbody tr:nth-child(3) td.titulo-libro` | `//table[@id='tabla-libros']/tbody/tr[3]/td[1]` | CP-S09-08 |
| Select de estudiante | `estudiante` | `estudiante` | — | `#estudiante` | `//label[@for='estudiante']/following-sibling::select` | CP-S09-09 |
| Label de stock | — | — | — | `label[for='stock']` | `//input[@id='stock']/parent::div/label` | CP-S09-09 |
| Sección de préstamo | `seccion-prestamo` | — | `seccion` | `#seccion-prestamo` | `//input[@id='stock']/ancestor::section[1]` | CP-S09-09 |
| Título de libro (fila) | — | — | `titulo-libro` | `td.titulo-libro` | `td[1]` dentro de la fila | CP-S09-11 |
| Autor (fila) | — | — | `autor-libro` | `td.autor-libro` | `td[2]` dentro de la fila | CP-S09-11 |
| Categoría (fila) | — | — | `categoria-libro` | `td.categoria-libro` | `td[3]` dentro de la fila | CP-S09-11 |
| Año (fila) | — | — | `anio-libro` | `td.anio-libro` | `td[4]` dentro de la fila | CP-S09-11 |
| Botón Detalles | — | — | `boton-detalles` | `tr .boton-detalles` | `//button[starts-with(text(),'Detalles')]` | CP-S09-12 |
| Código de préstamo | `codigo-prestamo` | `codigoPrestamo` | — | `#codigo-prestamo` | `//input[@id='codigo-prestamo']` | CP-S09-13 |
| Modal | `modal-libro` | — | `modal` | `#modal-libro` | `//div[@role='dialog']` | CP-S09-19 |
| Título del modal | `detalle-titulo` | — | — | `#detalle-titulo` | `//dd[@id='detalle-titulo']` | CP-S09-19 |
| Mensaje sin resultados | `sin-resultados` | — | — | `#sin-resultados` | `//p[@id='sin-resultados']` | CP-S09-15 |

## Criterios de elección aplicados

| Situación | Estrategia elegida | Motivo |
|---|---|---|
| Identificador único disponible | `id` | Más rápido y estable |
| Control de formulario | `name` o `id` | Semántica del formulario |
| Conjunto de elementos similares | `className` | Agrupa sin depender de la posición |
| Recorrido estructural | `tagName` | Cuenta filas, celdas o encabezados |
| Navegación | `linkText` / `partialLinkText` | Refleja el texto visible |
| Combinación compleja | `cssSelector` | Legible y suficiente en la mayoría de casos |
| Texto o relación del árbol | `xpath` | Único que permite `text()` y ejes |
| Relación con etiqueta | Eje XPath | El `label` describe el campo |

## Observaciones

- Se agregó `name="evaluar"` al botón de evaluación para poder demostrar `By.name` en un control de formulario.
- Las clases `titulo-libro`, `autor-libro`, `categoria-libro` y `anio-libro` permiten localizar celdas dentro de una fila sin depender del índice de columna.
- Los encabezados de la tabla se muestran en mayúsculas por CSS; la matriz usa el texto del DOM, no el renderizado, para los XPath.
