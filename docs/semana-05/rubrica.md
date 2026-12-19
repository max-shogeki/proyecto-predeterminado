# Rúbrica — Semana 5: diseño de pruebas de integración con Postman

Niveles: **Logrado (3)**, **En proceso (2)**, **Inicio (1)**.

| N.º | Criterio | Logrado (3) | En proceso (2) | Inicio (1) | Evidencia | Autoevaluación |
|---|---|---|---|---|---|---|
| 1 | Diferencia prueba unitaria de integración | Explica qué integra la API REST y por qué se prueba el contrato HTTP | Define integración sin ejemplo | No distingue | `pruebas-integracion-postman.md` §1 | Logrado |
| 2 | Modela los endpoints de Biblio | Tabla de método, ruta, parámetros y respuesta para los tres endpoints | Omite un endpoint | No modela | `pruebas-integracion-postman.md` §2 | Logrado |
| 3 | Reconoce métodos y códigos HTTP | Describe `GET`, `POST`, `PUT`, `PATCH`, `DELETE` y códigos `200`, `201`, `400`, `404`, `500` | Reconoce solo `GET` | No los identifica | §3 | Logrado |
| 4 | Organiza la colección Postman | Tres carpetas (`01 Libros`, `02 Préstamos`, `03 API pública`) y variables de colección | Colección sin carpetas | Peticiones sueltas | `postman/Biblio-TAPF.postman_collection.json` | Logrado |
| 5 | Diseña casos con entradas y resultados esperados | API-01 a API-11 y Pública-01 a Pública-05 en la matriz | Menos de 12 casos | Casos sin resultado esperado | `matriz-integracion-api.md` | Logrado |
| 6 | Escribe scripts de prueba en Postman | 16 scripts que validan estado, estructura JSON, tipos y reglas de negocio | Solo validan estado | Sin scripts | `pruebas-integracion-postman.md` §5 | Logrado |
| 7 | Ejecuta y verifica la colección | 16 peticiones, 31 aserciones, 0 fallos con Newman | Ejecución parcial | No ejecuta | `README.md` §Verificación | Logrado |
| 8 | Documenta hallazgos | Registra `GET /libros/99` (`200` vacío frente a `404` esperado) y su tratamiento | Lo menciona sin tratamiento | No lo registra | §7 de la guía, matriz §1 | Logrado |

## Sustento

- **Criterio 1 a 3:** la guía de la semana desarrolla integración, contrato de Biblio y verbos/códigos HTTP con ejemplos.
- **Criterio 4 y 5:** la colección usa `baseUrl` y `publicApiUrl`; la matriz relaciona cada caso con su entrada, salida y regla de negocio (RF-01, RF-02, R1–R4).
- **Criterio 6 y 7:** los scripts usan `pm.test`, `pm.expect` y `pm.response`; la ejecución con Newman reportó `requests 16, assertions 31, 0 failed`.
- **Criterio 8:** la observación de `libros/99` se mantiene como línea base y futura mejora hacia `404`.
