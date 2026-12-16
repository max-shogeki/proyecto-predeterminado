# Matriz de Page Objects — Semana 14

## `InicioPage`

| Método | Acción | Elementos que utiliza | Prueba |
|---|---|---|---|
| `abrir()` | Navega a `/`, espera el título y las filas | `#titulo-principal`, filas del catálogo | CP-S14-01 |
| `tituloPrincipal()` | Devuelve el `h1` | `#titulo-principal` | CP-S14-01 |
| `totalLibros()` | Lee el contador | `#total-libros` | CP-S14-01 |
| `titulos()` | Lista los títulos de las filas | `#tabla-libros tbody tr.fila-libro`, `td.titulo-libro` | CP-S14-01, CP-S14-02, CP-S14-04 |
| `autores()` | Lista los autores | `td.autor-libro` | CP-S14-01 |
| `filasVisibles()` | Cuenta las filas | `tr.fila-libro` | CP-S14-01 a CP-S14-04 |
| `buscar(texto)` | Escribe en el buscador y espera el valor | `#buscar-libro` | CP-S14-02, CP-S14-03 |
| `pulsarBuscar()` | Clic en Buscar | `#btn-buscar` | — |
| `limpiarFiltros()` | Clic en Limpiar y espera campo vacío | `#btn-limpiar` | CP-S14-02 |
| `seleccionarCategoria(categoría)` | Usa `Select` sobre el filtro | `#filtro-categoria` | CP-S14-04 |
| `sinResultadosVisible()` | Comprueba el aviso | `#sin-resultados` | CP-S14-03 |
| `evaluarPrestamo(id, stock, activos)` | Completa el formulario y espera el resultado | `#estudiante`, `#stock`, `#prestamos-activos`, `#btn-evaluar`, `#resultado-prestamo` | CP-S14-06, CP-S14-07 |
| `resultadoPrestamo()` | Devuelve el mensaje | `#resultado-prestamo` | CP-S14-06, CP-S14-07 |
| `abrirDetalle(indice)` | Clic en Detalles de una fila | `.boton-detalles`, `#modal-libro` | CP-S14-05 |
| `tituloDelDetalle()` | Lee el título del modal | `#detalle-titulo` | CP-S14-05 |
| `autorDelDetalle()` | Lee el autor del modal | `#detalle-autor` | CP-S14-05 |
| `cerrarDetalle()` | Cierra y espera la desaparición | `#cerrar-modal`, `#modal-libro` | CP-S14-05 |
| `modalVisible()` | Indica si el modal está visible | `#modal-libro` | CP-S14-05 |

## `LaboratorioPage`

| Método | Acción | Elementos que utiliza | Prueba |
|---|---|---|---|
| `abrir()` | Navega a `/laboratorio.html` | `#titulo-laboratorio` | CP-S14-08 a CP-S14-15 |
| `revelarTextoConHover()` | Mueve el mouse y espera el texto | `#zona-hover`, `#texto-hover` | CP-S14-08 |
| `hacerDobleClic(veces)` | Ejecuta dobles clics y espera el contador | `#btn-doble-clic`, `#contador-doble-clic` | CP-S14-09 |
| `arrastrarCaja()` | Arrastra y espera el mensaje | `#caja-arrastrable`, `#zona-soltar`, `#mensaje-arrastre` | CP-S14-10 |
| `cajaEnZonaDestino()` | Comprueba el nuevo contenedor | `#zona-soltar`, `#caja-arrastrable` | CP-S14-10 |
| `enviarConEnter(texto)` | Escribe y pulsa Enter | `#campo-enter`, `#resultado-enter` | CP-S14-11 |
| `abrirYAceptarAlerta()` | Abre, lee y acepta la alerta | `#btn-alerta` | CP-S14-12 |
| `seleccionarGeneros(...)` | Selecciona varios géneros | `#generos` | CP-S14-13 |
| `contarHasta(objetivo)` | Espera con `FluentWait` | `#btn-contador`, `#contador-espera` | CP-S14-14 |
| `mostrarBotonOculto()` | Pulsa Mostrar y espera visibilidad | `#btn-mostrar-oculto`, `#btn-oculto` | CP-S14-15 |
| `botonOcultoVisible()` | Estado del botón oculto | `#btn-oculto` | CP-S14-15 |

## `BasePage`

| Método | Función |
|---|---|
| `abrir(ruta)` | Navega a una ruta relativa a la URL base |
| `visible(By)` | Espera visibilidad y devuelve el elemento |
| `texto(By)` | Devuelve el texto de un elemento |
| `elementos(By)` | Devuelve la lista de elementos |
| `estaVisible(By)` | Indica si el elemento está visible |
| `tituloDeLaPagina()` | Título del documento |
| `urlActual()` | URL actual |

## Correspondencia con las pruebas

| Prueba | Page Object | Métodos |
|---|---|---|
| CP-S14-01 | `InicioPage` | `abrir`, `tituloPrincipal`, `totalLibros`, `filasVisibles`, `titulos`, `autores` |
| CP-S14-02 | `InicioPage` | `abrir`, `buscar`, `filasVisibles`, `titulos`, `limpiarFiltros` |
| CP-S14-03 | `InicioPage` | `abrir`, `buscar`, `filasVisibles`, `sinResultadosVisible` |
| CP-S14-04 | `InicioPage` | `abrir`, `seleccionarCategoria`, `filasVisibles`, `titulos` |
| CP-S14-05 | `InicioPage` | `abrir`, `abrirDetalle`, `tituloDelDetalle`, `autorDelDetalle`, `modalVisible`, `cerrarDetalle` |
| CP-S14-06 | `InicioPage` | `abrir`, `evaluarPrestamo`, `resultadoPrestamo` |
| CP-S14-07 | `InicioPage` | `abrir`, `evaluarPrestamo`, `resultadoPrestamo` |
| CP-S14-08 | `LaboratorioPage` | `abrir`, `revelarTextoConHover` |
| CP-S14-09 | `LaboratorioPage` | `abrir`, `hacerDobleClic` |
| CP-S14-10 | `LaboratorioPage` | `abrir`, `arrastrarCaja`, `cajaEnZonaDestino` |
| CP-S14-11 | `LaboratorioPage` | `abrir`, `enviarConEnter` |
| CP-S14-12 | `LaboratorioPage` | `abrir`, `abrirYAceptarAlerta` |
| CP-S14-13 | `LaboratorioPage` | `abrir`, `seleccionarGeneros` |
| CP-S14-14 | `LaboratorioPage` | `abrir`, `contarHasta` |
| CP-S14-15 | `LaboratorioPage` | `abrir`, `botonOcultoVisible`, `mostrarBotonOculto` |
