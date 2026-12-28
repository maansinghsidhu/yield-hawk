# YieldHawk — Terminal de Análisis de Inversión Inmobiliaria & BRRRR

**YieldHawk** (`com.northfield.yieldhawk`) es una terminal móvil de análisis inmobiliario fuera de línea, desarrollada con Jetpack Compose y Material 3. Evalúe la tasa de capitalización (CapRate), el retorno Cash-on-Cash, la refinanciación BRRRR (Cash-Out) y los ratios DSCR durante las visitas a propiedades — incluso en sótanos sin cobertura.

## Capacidades Principales
- **Matriz de Sensibilidad 2D Tasa vs. Oferta :** Lienzo interactivo en Compose que colorea zonas seguras (`>= 1.25x` DSCR), de vigilancia (`1.00–1.24x`) y de peligro (`< 1.00x`) según las variaciones de tasas de interés y precio de oferta, aplicando escenarios con 1 toque.
- **Motor BRRRR & Deuda Completo :** Calcula NOI, Cap Rate, Cash-on-Cash, DSCR, préstamo de refinanciación (`ARV * LTV - (Compra + Reforma + Retención)`), efectivo remanente, detección de retorno infinito y amortización a 5 años.
- **Constructor de Presupuestos de Reforma sin Conexión :** Detalle partida por partida (techos, HVAC, cocina, baños, suelos, electricidad, plomería e imprevistos) sin conexión y sincronización en vivo.
- **Superpoderes Android Nativos :** Receptor de compartir (`ACTION_SEND`) para importar listados desde URLs o texto, widget Glance en la pantalla de inicio para seguir sus 3 mejores inversiones y accesos directos.
- **YieldHawk Pro (Google Play Billing v8) :** Desbloquea el análisis por IA Gemini 2.5 Flash de fotos de presupuestos y listados MLS, memorandos de inversión en PDF profesionales, comparación de hasta 4 propiedades y copia de seguridad opcional en Cloud Firestore.

## Privacidad & Garantía sin Conexión
El análisis principal, las pruebas de estrés, la presupuestación, las exportaciones CSV/JSON y el almacenamiento local Room funcionan 100% fuera de línea, sin anuncios ni registros obligatorios. La sesión de Google y el análisis de Gemini se ejecutan únicamente cuando el usuario lo solicita explícitamente.

## Compilación desde el código fuente
```bash
./gradlew assembleDebug testDebugUnitTest
```
