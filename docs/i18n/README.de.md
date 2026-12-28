# Coupesmith — Craft-Cocktail- & Alkoholfrei-Bar-Labor

**Coupesmith** (com.northfield.coupesmith) ist eine zu 100 % offline fähige Präzisions-Mixologie-Werkbank, ein Cocktail-Thermodynamik-Rechner und ein Heimbar-Flaschen-Matcher, entwickelt mit nativem Kotlin und Jetpack Compose.

## Hauptfunktionen
- **Interaktives Säure · Brix · Verdünnungs-Diagramm:** Live-Süß-Säure-Spirituosen-Gleichgewichtskarte mit animierter Coupe-Füllstandsanzeige und technikbasierter Eisschmelz-Physik (Geschüttelt, Gerührt, Gebaut, Batch).
- **Alkoholfrei & Verjus:** Volle 0,0 % Vol.-% Botanicals, Shrubs und Weinsäure/Zitronensäure-Brix-Modellierung neben klassischen Cocktails.
- **Heimbar-Flaschen-Matcher:** Offline-Rezeptbuch mit 'Jetzt zubereitbar'- und '1 Flasche entfernt'-Freischaltvorschlägen.
- **Chargen- & Gefrierschrank-Skalierer:** Skalieren Sie Rezepte nach Portionen oder 750-ml-Flaschen-Ertrag mit Vor-Verdünnungswasser-Berechnung, -18 °C Gefrierschrank-Ausgusstests und Super-Juice-Säuregewichtsberechnungen.
- **Android-Teilen-Blatt & Verknüpfungen:** Importieren Sie Rezepte als Text/JSON über das Android-Teilen-Blatt und springen Sie direkt in das Säure-Brix-Labor, den Bar-Matcher oder den Chargen-Skalierer.
- **Coupesmith Pro (Optional):** Gemini 2.5 Flash Flaschenregal-Scanner, optionaler Cloud-Sync und gebrandete Bar-Menü-PDF-Broschüren.

## Datenschutz & Architektur
- 100 % offline fähiger Kernrechner ohne Werbung und ohne Tracking-SDKs.
- Keine sensiblen Laufzeitberechtigungen (verwendet den Android Foto-Picker).
- Entwickelt von **Northfield Software LTD** (maanindersinghsidhu@gmail.com).

## Build
`ash
./gradlew assembleDebug testDebugUnitTest
`
