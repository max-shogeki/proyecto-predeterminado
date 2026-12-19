# Capas HTML, accesibilidad y SEO — Semana 7 (capa 07)

La interfaz web de Biblio se incorpora en la semana 7 como base semántica y accesible sobre la que se agregan capas acumulativas en las semanas siguientes. Los `id`, clases, textos y flujos usados por las pruebas funcionales no se modifican.

## 1. Estructura semántica

| Elemento | Uso | Verificación |
|---|---|---|
| `html lang="es"` | Idioma del documento | Inspección de `index.html` |
| `header`, `nav`, `main`, `section`, `footer` | Regiones semánticas | `LocalizadoresTest` (semanas siguientes) |
| Un único `h1` | Título principal de la biblioteca | `#titulo-principal` |
| `h2` por sección | Inicio, catálogo, préstamo y ayuda | `ManejoElementosTest` espera 4 `h2` |
| `aria-labelledby` en secciones | Asocia cada sección con su título | `index.html` |

## 2. Metadatos y SEO

| Metadato | Valor |
|---|---|
| `meta description` | Catálogo de libros y evaluación de préstamos de la biblioteca del IESTP Manuel Núñez Butrón |
| `meta author` | IESTP Manuel Núñez Butrón — Juliaca |
| `meta theme-color` | `#12355b` |
| Open Graph | `og:title`, `og:description`, `og:type=website` |
| JSON-LD | `WebSite` con editor `EducationalOrganization` y dirección en Juliaca, Perú |

El JSON-LD se declara como `application/ld+json` en el `<head>` y puede validarse con cualquier validador de datos estructurados.

## 3. Accesibilidad incorporada

- **Enlace de salto** `.saltar-contenido` hacia `#contenido-principal`, visible al recibir foco.
- **Foco visible** con `:focus-visible` en enlaces, botones, campos y selectores.
- **Estado de navegación** con `class="activo"` y `aria-current="page"` actualizado por `app.js` al cambiar de enlace o pulsar **Ir al catálogo**.
- **Regiones dinámicas** con `role="status"`, `role="alert"` y `aria-live="polite"` en disponibilidad y resultado del préstamo.
- **Modal** con `role="dialog"`, `aria-modal="true"` y `aria-labelledby`.
- **Botones de detalles** con `aria-label` que incluye el título del libro.

## 4. Estilos de apoyo

| Regla | Propósito |
|---|---|
| `.saltar-contenido` | Mantener el enlace fuera de vista hasta que reciba foco |
| `@media (prefers-reduced-motion: reduce)` | Desactivar animaciones y transiciones |
| `@media print` | Ocultar menú, barra de herramientas, botones y modal al imprimir |
| `.version-interfaz` | Mostrar la capa de interfaz en el pie (`Capa de interfaz 07 · Semana 7`) |

## 5. Compatibilidad con las pruebas

- Las pruebas de Selenium IDE (CP-UI-01 a CP-UI-06) y las de WebDriver usan `id` y clases existentes; no se renombró ningún selector.
- El enlace de salto no altera el número de `h2` ni el texto de los enlaces del menú.
- `aria-current` acompaña a la clase `activo`, que siguen verificando las pruebas de estado de navegación.
