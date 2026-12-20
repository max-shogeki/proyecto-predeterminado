# Evolución de capas de interfaz — Biblio

El informe modelo describe capas visuales, de accesibilidad y SEO acumulativas por semana. En Biblio la interfaz se incorpora en la semana 7 y cada semana posterior conserva los selectores, textos y flujos usados por las pruebas mientras agrega una capa visible identificada en el pie (`#version-interfaz`).

| Semana | Capa | Aporte visual y de accesibilidad | Evidencia |
|---|---|---|---|
| 7 | 07 | Base semántica, metadatos, Open Graph, JSON-LD `WebSite`, enlace de salto, foco visible, movimiento reducido, estilos de impresión | `docs/semana-07/accesibilidad-seo.md` |
| 8 | 08 | Superficies de tarjetas con acento dorado, elevación y jerarquía de cifras | `styles.css` (`Capa de interfaz 08`) |
| 9 | 09 | Encabezado de tabla diferenciado, resaltado de filas y barra lateral en estados/resultados | `styles.css` (`Capa de interfaz 09`) |
| 10 | 10 | Botones y campos de formulario con radios, bordes y espaciado consistentes | `styles.css` (`Capa de interfaz 10`) |
| 11 | 11 | Transiciones suaves en enlaces de navegación y secciones, con acento dorado en la sección activa | `styles.css` (`Capa de interfaz 11`) |
| 12 | 12 | Alertas de éxito/error con fondo semántico, estado vacío diferenciado y elevación de tarjetas de espera | `styles.css` (`Capa de interfaz 12`) |
| 13 | 13 | Sistema de diseño con radios consistentes (`--radio-sm/md/lg`) y acento en el bloque de excepciones | `styles.css` (`Capa de interfaz 13`) |
| 14 | 14 | Insignias tipo chip para las etiquetas de las tarjetas y espaciado tipográfico del subtítulo | `styles.css` (`Capa de interfaz 14`) |
| 15 | 15 | Fondo con degradado suave, sombra de cabecera más profunda y etiquetas de formulario con mayor contraste | `styles.css` (`Capa de interfaz 15`) |
| 16 | 16 | Cierre visual: pie diferenciado, versión destacada y ajuste responsive de tarjetas y tablas | `styles.css` (`Capa de interfaz 16`) |
| 17 | 17 | Experiencia ampliada: panel de indicadores reales, filtros avanzados, favoritos, tema claro/oscuro, ficha enriquecida, desglose de reglas de préstamo, atajos de teclado y estados accesibles | `docs/interfaz/capa-17.md` |

## Reglas de mantenimiento

1. No se renombran `id`, clases ni textos verificados por Selenium.
2. Cada capa se documenta en la semana que la introduce y se agrega a esta tabla.
3. El pie identifica la capa vigente (`Capa de interfaz NN · Semana NN`).
4. Al cierre de cada parte se ejecuta la suite completa para confirmar que las capas no rompieron selectores ni visibilidad.
