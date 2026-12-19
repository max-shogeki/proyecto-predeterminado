# Matriz de caja blanca — Semana 3

Trazabilidad entre los elementos estructurales de `PrestamoService.puedePrestar`, los caminos independientes del [camino básico](../semana-02/camino-basico.md) y las pruebas implementadas en `PrestamoServiceTest`.

## 1. Nodos, aristas y caminos

| Camino | Secuencia de nodos | Condición que lo activa | Caso | Método de prueba | Datos de entrada | Esperado |
|---|---|---|---|---|---|---|
| P1 | N1 → N2 → N8 | `stock <= 0` | CP01 | `noDebePrestarSinStock` | `(0, true, 0)` | `false` |
| P2 | N1 → N3 → N4 → N8 | `stock > 0` y `!lectorActivo` | CP02 | `noDebePrestarSiLectorInactivo` | `(1, false, 0)` | `false` |
| P3 | N1 → N3 → N5 → N6 → N8 | stock/lector OK y `prestamosActivos >= 3` | CP03 | `noDebePrestarSiTieneTresPrestamosActivos` | `(1, true, 3)` | `false` |
| P4 | N1 → N3 → N5 → N7 → N8 | todas las condiciones OK | CP04 | `debePrestarSiCumpleTodasLasCondiciones` | `(1, true, 0)` | `true` |

Caso adicional de refuerzo del límite superior permitido:

| Camino | Caso | Método | Entrada | Esperado |
|---|---|---|---|---|
| P4 | CP05 | `debePrestarSiTieneDosPrestamosActivos` | `(1, true, 2)` | `true` |

## 2. Cobertura estructural esperada

| Decisión | Rama verdadera | Rama falsa | Casos que la cubren |
|---|---|---|---|
| `N1: stock <= 0` | N2 (CP01) | N3 (CP02–CP05) | CP01, CP02, CP03, CP04, CP05 |
| `N3: !lectorActivo` | N4 (CP02) | N5 (CP03–CP05) | CP02, CP03, CP04, CP05 |
| `N5: prestamosActivos >= 3` | N6 (CP03) | N7 (CP04, CP05) | CP03, CP04, CP05 |

**Resultado:** 6/6 ramas de `puedePrestar` cubiertas (100 %) y líneas del método cubiertas al 100 %.

## 3. Trazabilidad con JaCoCo

| Métrica | Valor esperado | Dónde se verifica |
|---|---|---|
| Clases analizadas | 9 | `target/site/jacoco/jacoco.csv` |
| Cobertura de ramas de `PrestamoService` | 75,0 % (6/8) | Fila `PrestamoService` del CSV |
| Cobertura de líneas de `PrestamoService` | 62,5 % (10/16) | Fila `PrestamoService` del CSV |
| Cobertura global de líneas | 26,0 % (20/77) | Última fila de totales |
| Método `puedePrestar` | 100 % líneas y ramas | Reporte HTML del método |

`evaluarPrestamoPorId` queda en 0 % porque corresponde a la semana 4 (CP09–CP13).

## 4. Estructura Arrange – Act – Assert

Cada prueba del archivo sigue el mismo patrón:

| Fase | Acción en `PrestamoServiceTest` |
|---|---|
| Arrange | Crear `EstudianteRepository` y `PrestamoService` con el repositorio |
| Act | Invocar `servicio.puedePrestar(stock, lectorActivo, prestamosActivos)` |
| Assert | `assertFalse` o `assertTrue` con mensaje descriptivo |

## 5. Criterios de evaluación

- Cada camino independiente tiene exactamente un método de prueba que lo recorre.
- Cada aserción incluye un mensaje que explica el resultado esperado.
- Las pruebas son deterministas: no usan estado compartido ni dependen del orden de ejecución.
- El reporte JaCoCo se regenera en cada ejecución de `./mvnw test`.
