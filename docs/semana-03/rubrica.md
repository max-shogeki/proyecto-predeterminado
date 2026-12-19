# Rúbrica — Semana 3: diseño de pruebas unitarias con caja blanca y cobertura

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Modela el grafo de flujo del método | Grafo con nodos, aristas y etiquetas de decisión correctas | Grafo incompleto | No hay grafo | `docs/semana-02/camino-basico.md` §2 | Logrado |
| 2 | Calcula la complejidad ciclomática | $V(G)=4$ justificado con $E-N+2$ y con predicados | Solo una fórmula | Cálculo incorrecto | `camino-basico.md` §3 | Logrado |
| 3 | Deriva caminos independientes | Cuatro caminos P1–P4 coherentes con el grafo | Tres caminos | Un camino | `camino-basico.md` §4 | Logrado |
| 4 | Diseña las pruebas de cada camino | CP01–CP04 recorren P1–P4 y CP05 refuerza el límite | Faltan casos | Casos sin correspondencia | `matriz-caja-blanca.md` §1 | Logrado |
| 5 | Aplica Arrange – Act – Assert | Cada prueba separa y comenta las tres fases | Parcialmente | Sin estructura | `PrestamoServiceTest` | Logrado |
| 6 | Configura cobertura de código | JaCoCo 0.8.16 con `prepare-agent` y `report` en fase `test` | Plugin sin reporte | Sin JaCoCo | `pom.xml`, `caja-blanca-cobertura.md` §3 | Logrado |
| 7 | Ejecuta y obtiene el reporte | 5 pruebas en verde; reporte HTML y CSV generados | Ejecuta sin revisar reporte | No ejecuta | `target/site/jacoco/index.html` | Logrado |
| 8 | Interpreta la cobertura | Distingue cobertura de `puedePrestar` (100 % ramas) de la global (26 %) | Lee solo el porcentaje global | No interpreta | `caja-blanca-cobertura.md` §4–§5 | Logrado |

## Sustento

- **Criterio 1 y 2:** el grafo tiene 8 nodos y 10 aristas; $V(G)=10-8+2=4=3+1$ (tres nodos predicado).
- **Criterio 3 y 4:** cada camino P1–P4 tiene un caso con entrada, resultado esperado y aserción; CP05 cubre el límite de 2 préstamos activos.
- **Criterio 5:** el archivo `PrestamoServiceTest` conserva la estructura Arrange–Act–Assert del proyecto original.
- **Criterio 6 y 7:** `pom.xml` declara JaCoCo 0.8.16; `./mvnw test` genera `target/jacoco.exec` y `target/site/jacoco/`.
- **Criterio 8:** la cobertura global es baja de forma esperada porque las capas de libros, controladores y arranque se prueban en la semana 4.
