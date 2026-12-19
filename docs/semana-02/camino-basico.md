# Método del camino básico — `PrestamoService.puedePrestar`

## 1. Código bajo análisis

```java
public boolean puedePrestar(int stock, boolean lectorActivo, int prestamosActivos) {
    if (stock <= 0) {                 // N1
        return false;                 // N2
    }
    if (!lectorActivo) {              // N3
        return false;                 // N4
    }
    if (prestamosActivos >= 3) {      // N5
        return false;                 // N6
    }
    return true;                      // N7
}
```

## 2. Grafo de flujo

```text
            ┌──────────────┐
            │ N1 stock<=0? │
            └──────┬───────┘
             sí    │    no
        ┌──────────┴──────────┐
        ▼                     ▼
   ┌─────────┐          ┌─────────────────┐
   │ N2 false│          │ N3 !lectorActivo│
   └────┬────┘          └───────┬─────────┘
        │                sí     │     no
        │            ┌──────────┴──────────┐
        │            ▼                     ▼
        │       ┌─────────┐       ┌───────────────────┐
        │       │ N4 false│       │ N5 prestamos>=3?  │
        │       └────┬────┘       └────────┬──────────┘
        │            │              sí     │     no
        │            │          ┌──────────┴──────────┐
        │            │          ▼                     ▼
        │            │     ┌─────────┐          ┌─────────┐
        │            │     │ N6 false│          │ N7 true │
        │            │     └────┬────┘          └────┬────┘
        └────────────┴──────────┴────────────────────┴──► N8 (salida)
```

**Nodos:** N1…N8 (8 nodos).  
**Aristas:** N1→N2, N1→N3, N2→N8, N3→N4, N3→N5, N4→N8, N5→N6, N5→N7, N6→N8, N7→N8 (10 aristas).

## 3. Complejidad ciclomática

$$V(G) = E - N + 2 = 10 - 8 + 2 = 4$$

También se cumple $V(G) = P + 1 = 3 + 1 = 4$, donde $P = 3$ es el número de nodos predicado (N1, N3, N5).

## 4. Caminos independientes (camino básico)

| Camino | Secuencia | Condición | Caso de prueba |
|---|---|---|---|
| P1 | N1 → N2 → N8 | `stock <= 0` | CP01: `puedePrestar(0, true, 0)` → `false` |
| P2 | N1 → N3 → N4 → N8 | `stock > 0` y lector inactivo | CP02: `puedePrestar(1, false, 0)` → `false` |
| P3 | N1 → N3 → N5 → N6 → N8 | stock y lector OK, 3 o más préstamos | CP03: `puedePrestar(1, true, 3)` → `false` |
| P4 | N1 → N3 → N5 → N7 → N8 | todas las condiciones OK | CP04: `puedePrestar(1, true, 0)` → `true` |

Los cuatro caminos independientes cubren el **100 % de las ramas** de `puedePrestar`. El caso CP05 (`(1, true, 2)`) refuerza el valor límite superior permitido y CP06–CP08 (semana 4) agregan el caso nominal, condiciones inválidas y la tabla de decisión parametrizada sin agregar caminos nuevos.

## 5. Segundo método: `evaluarPrestamoPorId`

```java
Optional<Estudiante> estudianteOpt = estudianteRepository.buscarPorId(idEstudiante);
if (estudianteOpt.isEmpty()) {          // N1
    return false;                       // N2
}
Estudiante estudiante = estudianteOpt.get(); // N3
return puedePrestar(stock, estudiante.isActivo(), prestamosActivos); // N4 + subgrafo
```

- Si el estudiante no existe: camino N1 → N2 (cubierto por CP13).
- Si existe: N1 → N3 → N4 y se recorren los caminos P1–P4 de `puedePrestar` (cubiertos por CP09–CP12).
- La complejidad total del método (incluyendo el subgrafo de `puedePrestar`) es $V(G) = 2 + 4 - 1 = 5$.

## 6. Trazabilidad

| Camino | Caso de prueba | Implementado en |
|---|---|---|
| P1 | CP01 | Semana 3 (`PrestamoServiceTest`) |
| P2 | CP02 | Semana 3 (`PrestamoServiceTest`) |
| P3 | CP03 | Semana 3 (`PrestamoServiceTest`) |
| P4 | CP04 (límite CP05, nominal CP06) | Semana 3 (`PrestamoServiceTest`) y semana 4 |
| `evaluarPrestamoPorId` | CP09–CP13 | Semana 4 (`PrestamoServiceTest`) |
