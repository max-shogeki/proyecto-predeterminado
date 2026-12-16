# Rúbrica — Semana 11: localizadores relativos y `Select`

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Localiza por posición | Usa `above`, `below`, `toLeftOf`, `toRightOf` y `near` correctamente | Usa solo una o dos relaciones | No comprende los relativos | CP-S11-01 a CP-S11-05 | Logrado |
| 2 | Aplica relativos a una interfaz real | Localiza campos del formulario a partir de sus etiquetas | Los aplica solo en el laboratorio | No los aplica fuera del ejemplo | CP-S11-06 | Logrado |
| 3 | Comprende las limitaciones | Explica visibilidad, viewport y diseño responsive | Menciona alguna limitación | No las considera | Documento y resultados | Logrado |
| 4 | Opera listas simples | Selecciona por texto y valor, y verifica el efecto | Selecciona sin verificar | No usa `Select` | CP-S11-11, CP-S11-12 | Logrado |
| 5 | Opera listas múltiples | Selecciona, deselecciona, limpia y lee todas las opciones | Solo selecciona | No distingue listas múltiples | CP-S11-07 a CP-S11-10 | Logrado |
| 6 | Sincroniza con la interfaz | Verifica el resumen y la confirmación en pantalla | Verifica solo el estado del control | No valida el efecto | CP-S11-08, CP-S11-10 | Logrado |
| 7 | Documenta y ejecuta | Suite en verde y matriz completa | Ejecuta con fallos aislados | No documenta | 78 pruebas, `docs/semana-11/` | Logrado |

## Sustento

- **Criterio 1:** las cinco relaciones se prueban sobre una cuadrícula con posiciones garantizadas por CSS Grid.
- **Criterio 2:** se localizan `#stock`, `#buscar-libro`, `#estudiante` y `#seccion-catalogo` desde sus referencias.
- **Criterio 3:** se documenta que los relativos usan geometría, requieren visibilidad y dependen del layout.
- **Criterio 4:** el filtro por categoría selecciona `Desarrollo Web` y deja una sola fila en la tabla.
- **Criterio 5:** se seleccionan tres géneros, se deselecciona uno y se limpia la lista.
- **Criterio 6:** se valida `#generos-seleccionados` y `#confirmacion-generos`, no solo el `select`.
- **Criterio 7:** `mvnw test` reporta **78 pruebas, 0 fallos**.
