# Coupesmith — Laboratorio de Coctelería Artesanal y Cero-Alcohol

**Coupesmith** (`com.northfield.coupesmith`) es un banco de trabajo de mixología de precisión offline, calculadora de termodinámica de cócteles y buscador de botellas para bar en casa, construido con Kotlin nativo y Jetpack Compose.

## Características Principales
- **Gráfico Ternario Interactivo de Ácido · Brix · Dilución:** Mapa en vivo de equilibrio dulce/ácido/alcohólico con medidor animado de llenado de copa y física de dilución por hielo según técnica (Agitado, Removido, Construido, En Lote).
- **Paridad Cero-Alcohol y Verjus:** Modelado completo de ácidos tartárico/cítrico, jarabes y botánicos al 0.0% ABV junto con cócteles clásicos.
- **Buscador de Botellas para Bar en Casa:** Libro de recetas offline con sugerencias de Preparación Ahora y recetas a 1 botella de distancia.
- **Escalador de Lotes y Congelador:** Escala recetas por porciones o rendimiento de botella de 750 mL con cálculos exactos de agua de predilución y comprobaciones de vertido a -18°C.
- **Compartir y Accesos Directos de Android:** Importa recetas desde texto/JSON mediante el menú Compartir de Android y salta directamente al Lab Ácido-Brix, Buscador de Bar o Escalador de Lotes.
- **Coupesmith Pro (Opcional):** Escáner fotográfico de estantes de bar con Gemini 2.5 Flash, sincronización opcional en Firestore y exportación de folletos PDF para menús de bar.

## Privacidad y Arquitectura
- Calculadora central 100% offline sin anuncios ni SDKs de rastreo.
- Cero permisos sensibles en tiempo de ejecución (utiliza el selector de fotos de Android sin permisos).
- Desarrollado por **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).

## Compilación
```bash
./gradlew assembleDebug testDebugUnitTest
```
