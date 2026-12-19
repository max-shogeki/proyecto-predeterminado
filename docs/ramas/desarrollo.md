# Rama auxiliar `desarrollo` — guía de integración semanal

Esta rama parte de `main` (entrega final `semana-16`) y conserva únicamente esta guía de trabajo para el desarrollo incremental del proyecto. No modifica la aplicación ni las pruebas.

## 1. Flujo semanal

1. Crear la rama de la semana desde la rama anterior ya integrada: `git switch -c semana-NN semana-MM`.
2. Agregar la evidencia en `docs/semana-NN/`, las pruebas y, cuando corresponda, la capa de interfaz de la semana.
3. Ejecutar la verificación local: `./mvnw test` y, si la semana lo requiere, `npm run test:api:report` o `selenium-side-runner`.
4. Registrar la bitácora, la matriz de trazabilidad y la rúbrica o lista de cotejo.
5. Confirmar con un mensaje `semana-NN: resumen de la evidencia` y publicar la rama.

## 2. Integración a `main`

- `main` siempre apunta a la última rama semanal integrada.
- El avance es acumulativo: cada semana contiene todas las evidencias anteriores y las capas visuales previas.
- Al cerrar una parte (cada cuatro semanas) se ejecuta la suite completa y se actualiza la documentación de cierre.
- Las capas visuales se registran en `docs/interfaz/capas.md` y no pueden renombrar `id`, clases ni textos usados por Selenium.

## 3. Verificación antes de publicar

```bash
./mvnw test
git status
git log --oneline --decorate -3
```

El resultado esperado en la entrega final es 132 pruebas JUnit correctas, 11 invocaciones TestNG sin fallos y 0 errores.

## 4. Referencias

- [Sílabo y mapa semanal](../silabo/README.md)
- [Informe final](../informe-final.md)
- [Evolución de capas de interfaz](../interfaz/capas.md)
