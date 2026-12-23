# Suite TestNG con DataProvider

Esta suite es independiente de la suite JUnit 5 de Spring Boot para evitar mezclar proveedores de pruebas y alterar las 55 pruebas existentes.

## Requisitos

- JDK 21.
- La aplicación AnimeWorld iniciada en `http://localhost:8080`.
- Maven (puedes usar el Maven Wrapper de la raíz).

## Ejecutar desde la raíz del repositorio

Windows PowerShell:

```powershell
.\mvnw.cmd -f testing/testng/pom.xml test
```

Linux/macOS:

```bash
./mvnw -f testing/testng/pom.xml test
```

Para usar otro puerto:

```powershell
.\mvnw.cmd -f testing/testng/pom.xml test "-Danimeworld.baseUrl=http://localhost:8090"
```

## Uso de TestNG

- `@Test` define los casos de prueba.
- `@DataProvider(name = "rutasPublicas")` suministra varias rutas y códigos HTTP esperados a un mismo método.
- TestNG ejecuta el método una vez por cada fila del proveedor.
- Los reportes se guardan en `testing/testng/target/surefire-reports/`.

La suite verifica seis combinaciones de ruta/código HTTP y una búsqueda real del catálogo. No modifica datos ni requiere iniciar sesión.
