# Caja blanca y cobertura de código

## 1. Pruebas de caja blanca

Las pruebas de **caja blanca** (estructurales) diseñan los casos de prueba a partir de la estructura interna del código: sentencias, decisiones, condiciones, caminos y flujos de datos. Su objetivo es ejecutar el mayor porcentaje posible de la lógica interna y detectar código muerto, condiciones incompletas o caminos no previstos.

Técnicas aplicadas en el curso:

| Técnica | Descripción | Aplicación en Biblio |
|---|---|---|
| Camino básico | Se construye el grafo de flujo, se calcula $V(G)$ y se derivan caminos linealmente independientes | `PrestamoService.puedePrestar` |
| Cobertura de sentencias | Cada línea ejecutable se ejecuta al menos una vez | Reporte JaCoCo |
| Cobertura de ramas/decisiones | Cada rama verdadera y falsa de cada decisión se ejecuta | Reporte JaCoCo |
| Cobertura de métodos | Cada método se invoca al menos una vez | Reporte JaCoCo |

## 2. Diseño de los casos a partir del camino básico

Del análisis de la semana 2, `puedePrestar` tiene $V(G)=4$ y cuatro caminos independientes:

| Camino | Condición | Caso | Entrada `(stock, lectorActivo, prestamosActivos)` | Esperado |
|---|---|---|---|---|
| P1 | `stock <= 0` | CP01 `noDebePrestarSinStock` | `(0, true, 0)` | `false` |
| P2 | `stock > 0`, lector inactivo | CP02 `noDebePrestarSiLectorInactivo` | `(1, false, 0)` | `false` |
| P3 | stock y lector OK, 3 o más préstamos | CP03 `noDebePrestarSiTieneTresPrestamosActivos` | `(1, true, 3)` | `false` |
| P4 | todas las condiciones OK | CP04 `debePrestarSiCumpleTodasLasCondiciones` | `(1, true, 0)` | `true` |
| P4 (límite) | préstamos = 2 (valor límite superior permitido) | CP05 `debePrestarSiTieneDosPrestamosActivos` | `(1, true, 2)` | `true` |

Los casos CP01–CP05 son los mismos que trae el proyecto original `biblio` y ya estaban escritos con la estructura:

```java
// Arrange: preparar el repositorio y el servicio
EstudianteRepository repo = new EstudianteRepository();
PrestamoService servicio = new PrestamoService(repo);

// Act: ejecutar la unidad bajo prueba
boolean resultado = servicio.puedePrestar(1, true, 0);

// Assert: comparar el resultado obtenido con el esperado
assertTrue(resultado, "Debería retornar true porque todo está correcto");
```

## 3. Configuración de JaCoCo

En `pom.xml` se agregó el plugin de JaCoCo:

```xml
<plugin>
    <groupId>org.jacoco</groupId>
    <artifactId>jacoco-maven-plugin</artifactId>
    <version>0.8.16</version>
    <executions>
        <execution>
            <id>prepare-agent</id>
            <goals><goal>prepare-agent</goal></goals>
        </execution>
        <execution>
            <id>report</id>
            <phase>test</phase>
            <goals><goal>report</goal></goals>
        </execution>
    </executions>
</plugin>
```

- `prepare-agent` agrega el agente JaCoCo a la JVM de pruebas y genera `target/jacoco.exec`.
- `report` transforma `jacoco.exec` en un reporte HTML en `target/site/jacoco/index.html` y en `target/site/jacoco/jacoco.csv`.

## 4. Resultados obtenidos (semana 3)

Ejecución: `./mvnw test` → **5 pruebas, 0 fallos, 0 errores**.

| Clase | Líneas cubiertas / totales | Ramas cubiertas / totales |
|---|---|---|
| `PrestamoService` | 10 / 16 (62,5 %) | 6 / 8 (75,0 %) |
| `Estudiante` | 5 / 16 (31,3 %) | — |
| `EstudianteRepository` | 5 / 9 (55,6 %) | — |
| Resto de clases | 0 | — |
| **Total del proyecto** | **20 / 77 (26,0 %)** | **6 / 14 (42,9 %)** |

Análisis:

- `puedePrestar` alcanza **100 % de cobertura de ramas** (las 6 ramas de sus 3 decisiones) y **100 % de líneas**.
- `evaluarPrestamoPorId` aún no tiene pruebas (0 %): sus 2 ramas y 6 líneas quedan pendientes. Se cubrirá en la semana 4 con los casos CP09–CP13.
- La cobertura global es baja porque las clases de libros, controladores y `BiblioApplication` todavía no se ejercitan; esto es esperado al finalizar la semana 3.

## 5. Interpretación de la cobertura

La cobertura es una **métrica de apoyo**, no un fin en sí misma: un 100 % de líneas no garantiza ausencia de defectos, pero una cobertura baja evidencia código sin probar. En las siguientes semanas se buscará cubrir todas las reglas de negocio (servicios) y luego las capas de integración y presentación.
