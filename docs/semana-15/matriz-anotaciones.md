# Matriz de anotaciones y atributos — Semana 15

## Anotaciones del ciclo de vida

| Anotación | Método en `CicloVidaTestNG` | Cuándo se ejecuta | Veces | Evidencia verificada |
|---|---|---|---|---|
| `@BeforeSuite` | `antesDeLaSuite()` | Antes de la suite | 1 | Primera marca en `eventos()` |
| `@BeforeClass` | `antesDeLaClase()` | Antes del primer método de la clase | 1 | Segunda marca |
| `@BeforeMethod` | `abrirNavegador()` | Antes de cada invocación | 11 | Conteo exacto en `TestNGSelfTest` |
| `@AfterMethod` | `cerrarNavegador()` | Después de cada invocación | 11 | Igual al número de aperturas |
| `@AfterClass` | `despuesDeLaClase()` | Al terminar la clase | 1 | Penúltima marca |
| `@AfterSuite` | `despuesDeLaSuite()` | Al terminar la suite | 1 | Última marca |

## Atributos de `@Test`

| Atributo | Valor en Biblio | Método | Efecto |
|---|---|---|---|
| `groups` | `humo`, `regresion`, `datos` | Todos | Filtrado por grupo en `testng.xml` |
| `priority` | 1 … 6 | Todos | Orden de ejecución |
| `dependsOnMethods` | `catalogoMuestraTresLibros` | `buscarLibro()` | Se omite si el catálogo falla |
| `timeOut` | 15000 ms | `buscarSinResultados()` | Aborta si excede el tiempo |
| `expectedExceptions` | `NoSuchElementException.class` | `elementoInexistente()` | La prueba pasa si se lanza la excepción |
| `invocationCount` | 2 | `modalSeAbreYCierra()` | Dos ejecuciones independientes |
| `description` | Texto en español | Todos | Descripción legible en reportes |

## Resultados por invocación

| N.º | Método | Grupo | Resultado |
|---|---|---|---|
| 1 | `catalogoMuestraTresLibros` | `humo` | Aprobada |
| 2 | `buscarLibro` | `humo` | Aprobada |
| 3 | `buscarSinResultados` | `regresion` | Aprobada |
| 4 | `evaluarPrestamo` (1, 2, 0) | `datos` | Aprobada — AUTORIZADO |
| 5 | `evaluarPrestamo` (1, 1, 2) | `datos` | Aprobada — AUTORIZADO |
| 6 | `evaluarPrestamo` (2, 1, 0) | `datos` | Aprobada — DENEGADO (inactivo) |
| 7 | `evaluarPrestamo` (1, 0, 0) | `datos` | Aprobada — DENEGADO (sin stock) |
| 8 | `evaluarPrestamo` (3, 1, 3) | `datos` | Aprobada — DENEGADO (límite) |
| 9 | `elementoInexistente` | `humo` | Aprobada (`expectedExceptions`) |
| 10 | `modalSeAbreYCierra` (1.ª) | `humo` | Aprobada |
| 11 | `modalSeAbreYCierra` (2.ª) | `humo` | Aprobada |

## Datos del `DataProvider`

| ID estudiante | Nombre | Activo | Stock | Préstamos activos | Resultado esperado | Regla que valida |
|---|---|---|---|---|---|---|
| 1 | Juan Perez | Sí | 2 | 0 | AUTORIZADO | Caso base |
| 1 | Juan Perez | Sí | 1 | 2 | AUTORIZADO | Límite inferior (`< 3`) |
| 2 | Maria Lopez | No | 1 | 0 | DENEGADO | Lector inactivo |
| 1 | Juan Perez | Sí | 0 | 0 | DENEGADO | Sin stock |
| 3 | Carlos Ruiz | Sí | 1 | 3 | DENEGADO | Límite alcanzado (`>= 3`) |

## Aislamiento por nivel

| Nivel | Recursos creados | Recursos liberados | Verificación |
|---|---|---|---|
| Suite | Lista de eventos | — | `AfterSuite` al final |
| Clase | Registro de eventos | — | `AfterClass` antes de `AfterSuite` |
| Método | `WebDriver` de Chrome | `driver.quit()` y `driver = null` | 11 aperturas = 11 cierres |

## Correspondencia con el sílabo

| Contenido del sílabo | Evidencia en el proyecto |
|---|---|
| Ciclo de vida de pruebas con TestNG | Anotaciones de suite, clase y método + `eventos()` |
| Manejo de datos con `DataProvider` | `prestamos()` con 5 filas |
| Estrategias de aislamiento | Navegador nuevo por invocación, limpieza con `alwaysRun` |
| Anotaciones y aserciones | `@Test` con 7 atributos y `Assert.*` |
| Grupos y ejecución selectiva | `testng.xml` con tres grupos |
