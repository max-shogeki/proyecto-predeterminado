# Semana 2 — Fundamentos y diseño de pruebas automatizadas

| Elemento | Detalle |
|---|---|
| Tema | Introducción a QA, QC y Testing; tipos de pruebas y automatización; diseño de casos de prueba; método del camino básico |
| Indicador de logro | Identifica las pruebas automatizadas a partir de requerimientos y criterios de aceptación |
| Instrumento | Lista de cotejo |

## Evidencias

1. **Proyecto base Biblio (Spring Boot 4 / Java 21)** incorporado en la raíz del repositorio a partir del archivo `biblio` entregado en clase:
   - `pom.xml`, Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/`).
   - `model/`: `Libro`, `Estudiante`.
   - `repository/`: `LibroRepository`, `EstudianteRepository` (datos en memoria).
   - `service/`: `LibroService`, `PrestamoService` (reglas de negocio).
   - `controller/`: `HolaController` (`/libros`, `/libros/{id}`), `PrestamoController` (`/api/prestamos/evaluar`).
2. [Fundamentos y diseño de casos de prueba](fundamentos-diseno-pruebas.md): particiones equivalentes, valores límite, tabla de decisión y casos de prueba para la API y los servicios.
3. [Matriz de casos de prueba](matriz-casos-prueba.md): trazabilidad requisito → regla → caso → técnica → semana de implementación.
4. [Método del camino básico](camino-basico.md): grafo de flujo, complejidad ciclomática y caminos independientes de `PrestamoService.puedePrestar`.
5. [Lista de cotejo de la semana](lista-cotejo.md).

## Verificación

```bash
./mvnw -DskipTests package     # compila el proyecto base
./mvnw spring-boot:run         # levanta la API en http://localhost:8080
curl http://localhost:8080/libros
```

Las pruebas unitarias se incorporan a partir de la semana 3, una vez diseñados los casos de prueba.
