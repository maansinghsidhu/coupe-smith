# Coupesmith — Craft Cocktail & Zero-Proof Bar Lab

**Coupesmith** (`com.northfield.coupesmith`) is an offline-first precision mixology workbench, cocktail thermodynamics calculator, and home-bar bottle matcher built with native Kotlin and Jetpack Compose.

## Key Features
- **Interactive Acid · Brix · Dilution Ternary Plot:** Live sweet/tart/boozy equilibrium map with animated coupe glass fill gauge and technique-based ice dilution physics (Shaken, Stirred, Built, Batched).
- **Zero-Proof & Verjus Parity:** Full 0.0% ABV botanical, shrub, and tartaric/citric acid-Brix modeling alongside classic cocktails.
- **Home-Bar Bottle Matcher:** Offline spec book with Make Now and 1-Bottle-Away unlock suggestions.
- **Batch & Freezer-Door Scaler:** Scale specs by servings or 750 mL bottle yield with pre-dilution water math, -18°C freezer pourability checks, and Super-Juice acid-weight calculations.
- **Android Share Sheet & Shortcuts:** Import recipes from text/JSON via Android Share Sheet and jump straight into Acid-Brix Lab, Bar Matcher, or Batch Scaler.
- **Coupesmith Pro (Optional):** Gemini 2.5 Flash backbar shelf photo scanner, optional multi-device Firestore bar sync, and branded bar-menu PDF booklet export.

## Privacy & Architecture
- 100% offline core calculator with zero ads and zero tracking SDKs.
- Zero sensitive runtime permissions (uses Android zero-permission Photo Picker for shelf images).
- Built by **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).

## Build
```bash
./gradlew assembleDebug testDebugUnitTest
```
