# Semana 3 — Diseño de pruebas unitarias con caja blanca y cobertura

| Elemento | Detalle |
|---|---|
| Tema | Diseño de pruebas unitarias; método del camino básico; cobertura de código; pruebas unitarias (Arrange, Act, Assert) |
| Indicador de logro | Aplica las pruebas de caja blanca para el diseño de pruebas unitarias |
| Instrumento | Rúbrica |

## Evidencias

1. `pom.xml`: plugin **JaCoCo 0.8.16** configurado (`prepare-agent` y `report` en la fase `test`).
2. `src/test/java/pe/edu/iesptecnojuliaca/biblio/PrestamoServiceTest.java`: casos **CP01–CP05** (tomados del proyecto original del archivo `biblio`) que recorren los cuatro caminos independientes de `PrestamoService.puedePrestar` y refuerzan los valores límite, con estructura **Arrange – Act – Assert**.
3. [Caja blanca y cobertura de código](caja-blanca-cobertura.md): técnica, trazabilidad camino → caso de prueba, configuración de JaCoCo y resultados de cobertura.
4. [Matriz de caja blanca](matriz-caja-blanca.md): trazabilidad nodo → decisión → caso → cobertura esperada.
5. [Rúbrica de la semana](rubrica.md).

## Resultado de la ejecución

```text
Tests run: 5, Failures: 0, Errors: 0, Skipped: 0
[INFO] --- jacoco:0.8.16:report (report) @ biblio ---
BUILD SUCCESS
```

| Métrica de `PrestamoService` | Resultado |
|---|---|
| Cobertura de ramas de `puedePrestar` | 100 % (6/6) |
| Cobertura de líneas de `PrestamoService` | 62,5 % (10/16) |
| Cobertura de ramas de `PrestamoService` | 75 % (6/8) |
| Cobertura global de líneas del proyecto | 26,0 % (20/77) |

> `evaluarPrestamoPorId` y las clases de libros, controladores y repositorios se cubren en las semanas 4 y siguientes.

## Comandos

```bash
./mvnw test
# Reporte HTML: target/site/jacoco/index.html
```
