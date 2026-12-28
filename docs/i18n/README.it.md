# Coupesmith — Laboratorio Bar Cocktail Craft & Analcolici

**Coupesmith** (com.northfield.coupesmith) è un banco di lavoro di mixology di precisione utilizzabile al 100% offline, calcolatore di termodinamica dei cocktail e abbinatore di bottiglie per home-bar, sviluppato con Kotlin nativo e Jetpack Compose.

## Funzionalità Principali
- **Grafico Ternario Acido · Brix · Diluizione Interattivo:** Mappa di equilibrio in tempo reale con indicatore di livello coppa animato e fisica della diluizione del ghiaccio basata sulla tecnica (Shakerato, Miscelato, Costruito, In Lotto).
- **Analcolici & Verjus:** Modellazione completa a 0,0% ABV per botanici, shrub e acido-brix accanto ai cocktail classici.
- **Bar Matcher Bottiglie:** Libro ricette offline con suggerimenti di sblocco 'Realizzabili Ora' e 'A 1 Bottiglia di Distanza'.
- **Bilanciatore Lotti & Freezer:** Scala le ricette per porzioni o bottiglia da 750 ml con calcolo dell'acqua di prediluizione, controlli di versabilità a freezer -18 °C e calcoli di acidità Super-Juice.
- **Condivisione Android & Scorciatoie:** Importa ricette da testo/JSON tramite Android Share Sheet.
- **Coupesmith Pro (Facoltativo):** Scanner foto scaffale Gemini 2.5 Flash, sync cloud Firestore facoltativo e opuscoli menu PDF brandizzati.

## Privacy & Architettura
- Calcolatore principale 100% offline senza pubblicità e senza SDK di tracciamento.
- Zero autorizzazioni di runtime sensibili (usa il Photo Picker Android zero-permessi).
- Sviluppato da **Northfield Software LTD** (maanindersinghsidhu@gmail.com).

## Compilazione
`ash
./gradlew assembleDebug testDebugUnitTest
`
