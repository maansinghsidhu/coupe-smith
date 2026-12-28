# Coupesmith — Design Identity (`Editorial Ink`)

## 1. Brand Mood & Design Archetype
- **Archetype:** *Editorial Ink*
- **Voice & Feel:** Precision mixology lab notebook meets classic apothecary recipe ledger. Warm rag-paper surfaces in daylight (`#F7F4EE`) and deep cellar slate ink at night (`#0E1318`), paired with Campari vermilion (`#9E3B33`) and botanical verjus pine (`#1F6357`) accents and hairline horizontal rules.
- **Anti-Slop Guarantee:** Bespoke **Bottom-Sheet Inspector Deck & Matrix** navigation — zero generic bottom-nav template, zero purple Material defaults, zero sign-up wall on cold start.

## 2. Verified Light & Dark Color Palette (`>= 4.5:1` WCAG AA Contrast)
### Light Theme (Daylight Bar Ledger)
- `background` / `surface`: `#F7F4EE` (Warm Rag Paper)
- `surfaceContainerLow`: `#F1ECE3` · `surfaceContainer`: `#EAE3D7` · `surfaceContainerHigh`: `#E2D9CA`
- `onBackground` / `onSurface`: `#181A1C` (Espresso Ink — ~15.1:1 contrast on `#F7F4EE`)
- `onSurfaceVariant`: `#4A4640` (Muted Graphite — ~8.2:1 contrast on `#F7F4EE`)
- `primary`: `#9E3B33` (`onPrimary`: `#FFFFFF` — ~6.4:1 contrast)
- `primaryContainer`: `#F6DDD9` (`onPrimaryContainer`: `#4C120E`)
- `secondary`: `#1F6357` (`onSecondary`: `#FFFFFF` — ~7.0:1 contrast)
- `secondaryContainer`: `#D2EAE4` (`onSecondaryContainer`: `#092D26`)
- `tertiary`: `#7C5318` (`onTertiary`: `#FFFFFF` — ~6.5:1 contrast)
- `tertiaryContainer`: `#F5E5CC` (`onTertiaryContainer`: `#382203`)
- `error`: `#B3261E` (`onError`: `#FFFFFF`)
- `outline`: `#7A7267` · `outlineVariant`: `#CFC6B8`

### Dark Theme (Cellar Night Ledger)
- `background` / `surface`: `#0E1318` (Midnight Slate Ink)
- `surfaceContainerLow`: `#151C23` · `surfaceContainer`: `#1B242D` · `surfaceContainerHigh`: `#242F3A`
- `onBackground` / `onSurface`: `#F2EDE4` (Warm Ivory — ~14.7:1 contrast on `#0E1318`)
- `onSurfaceVariant`: `#C4BCB0` (Silver Ink — ~9.1:1 contrast on `#0E1318`)
- `primary`: `#F08A7F` (`onPrimary`: `#3D0B07` — ~8.2:1 contrast)
- `primaryContainer`: `#6A221B` (`onPrimaryContainer`: `#FFDAD6`)
- `secondary`: `#6AD0BC` (`onSecondary`: `#032821` — ~9.8:1 contrast)
- `secondaryContainer`: `#12483F` (`onSecondaryContainer`: `#BCEFE4`)
- `tertiary`: `#E6B86E` (`onTertiary`: `#311F00`)
- `tertiaryContainer`: `#593B0A` (`onTertiaryContainer`: `#FBE4B9`)
- `error`: `#F2B8B5` (`onError`: `#601410`)
- `outline`: `#8E867B` · `outlineVariant`: `#37414B`

- **Material You Dynamic Color:** Optional toggle in Settings (default `false` so Coupesmith's Editorial Ink palette is unmistakable on first launch).

## 3. Typography & Tabular Numerals
- **Display & Cocktail Titles:** High-contrast Editorial Serif (`FontFamily.Serif`), generous letter spacing on uppercase section labels, clean crisp line heights.
- **UI Body & Labels:** Clean geometric Sans (`FontFamily.SansSerif`).
- **Numeric Telemetry & Calculator Specs:** Monospace / Tabular Numerals (`fontFeatureSettings = "tnum"`) on every ABV %, dilution %, Brix, titratable acid %, batch yield mL/oz, and pricing figure.
- **150% Font Scale Resilience:** Flexible `heightIn(min = 48.dp)` touch targets, `FlowRow` / responsive wrapping on metric pills, and scrollable sheets so text up to `1.5x` system fontScale never clips or overlaps.

## 4. Signature Interactive Compose `Canvas` & Tactile Motion
- **Interactive Acid-vs-Brix-vs-Dilution Ternary Balance Plot (`TernaryBalanceCanvas`)** paired with a **Live Coupe Glass Liquid Fill Gauge**:
  - Interactive draggable/tappable balance field plotting Sweet, Tart, Balanced, Boozy, and Zero-Proof Crisp regions (paired with text labels + zone borders so state is never conveyed by color alone).
  - Spring-animated liquid fill level and meniscus shimmer inside an Editorial Ink coupe silhouette reflecting live predicted ice dilution % and post-dilution ABV.
  - `HapticFeedbackType.TextHandleMove` when crossing balance zones or adjusting technique/dilution factors.

## 5. Native Android Superpowers
1. **Android Share Sheet Text/JSON Spec Importer:** Receives `ACTION_SEND` (`text/plain` or `application/json`) cocktail recipes or Coupesmith JSON specs from external apps directly into the Spec Importer bottom sheet.
2. **Dynamic & Static App Shortcuts:** `shortcuts.xml` + `ShortcutManagerCompat` shortcuts jumping directly into **Acid-Brix Lab**, **Bar Matcher**, and **Batch Scaler**.
3. **Zero-Permission Photo Picker:** Uses Android `ActivityResultContracts.PickVisualMedia` for Pro AI backbar shelf photo analysis (`gemini-2.5-flash`) with zero camera/storage runtime permissions.
