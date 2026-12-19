# Rama auxiliar `entrega` — guía de presentación y sustentación

Esta rama parte de `main` (entrega final `semana-16`) y contiene la guía para presentar el proyecto ante el jurado. No modifica la aplicación ni las pruebas.

## 1. Recorrido de la sustentación (15 minutos sugeridos)

| Minuto | Contenido | Evidencia |
|---|---|---|
| 0–2 | Presentación del proyecto Biblio y objetivo de la unidad | `README.md`, `docs/silabo/README.md` |
| 2–5 | Diseño de casos, caja blanca y pruebas unitarias | `docs/semana-02/`, `docs/semana-03/`, `docs/semana-04/` |
| 5–8 | Integración de API con Postman y Newman | `docs/semana-05/`, `docs/semana-06/`, `postman/`, `newman/` |
| 8–11 | Pruebas funcionales: Selenium IDE y WebDriver | `selenium/biblio.side`, `docs/semana-07/`, `docs/semana-08/` |
| 11–13 | Localizadores, interacciones, esperas, excepciones y POM | `docs/semana-09/` a `docs/semana-14/`, `src/test/.../selenium/` |
| 13–15 | TestNG, base de datos H2/JDBC, capas de interfaz y cierre | `docs/semana-15/`, `docs/semana-16/`, `docs/informe-final.md` |

## 2. Demostración en vivo

1. Levantar la aplicación con `java -jar target/biblio-0.0.1-SNAPSHOT.jar` o `./mvnw spring-boot:run` y abrir `http://localhost:8080`.
2. Mostrar el catálogo, la búsqueda, el filtro, el detalle del libro y la evaluación de un préstamo (autorizado y denegado).
3. Enseñar la capa visual vigente en el pie: `Capa de interfaz 16 · Semana 16`.
4. Ejecutar `./mvnw test` y mostrar el resumen: 132 JUnit, 11 TestNG, 0 fallos.
5. Ejecutar `npm run test:api:report` y mostrar el reporte HTML de Newman.

## 3. Preguntas frecuentes del jurado

| Pregunta | Respuesta breve | Evidencia |
|---|---|---|
| ¿Qué instrumento se usó cada semana? | Acta en 1, listas de cotejo en 2 y 8, rúbricas en 3–7 y 9–17 | `docs/silabo/README.md` |
| ¿Cómo se garantiza el aislamiento de datos? | Base H2 dedicada, `@Sql` por método, secuencias reiniciadas y rollback probado | `docs/semana-16/` |
| ¿Por qué no se rompen las pruebas al cambiar estilos? | Las capas acumulativas no renombran selectores ni textos | `docs/interfaz/capas.md` |
| ¿Cómo se preservó el historial? | Rama `respaldo/pre-elevacion` y etiquetas `old/w01`…`old/w16` | `git tag -l "old/*"` |

## 4. Lista de verificación previa a la entrega

- [ ] `main` apunta a `semana-16` y está publicada.
- [ ] Las 16 ramas `semana-NN` están publicadas en `origin`.
- [ ] `./mvnw test` termina con `BUILD SUCCESS`.
- [ ] El informe final está en `docs/informe-final.md`.
- [ ] El repositorio queda sin cambios pendientes.

## 5. Referencias

- [Informe final](../informe-final.md)
- [Sílabo y mapa semanal](../silabo/README.md)
- [Evolución de capas de interfaz](../interfaz/capas.md)
