# Coupesmith (`coupe-smith`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #85 of 150 (Wave 3 · Position #25/30)
- **Package ID:** `com.northfield.coupesmith`
- **Google Play Title (`<= 30` chars):** `Coupesmith: Cocktail & Bar Lab`
- **Cluster & Pillar:** `C3` — Specialty Beverage, Fermentation, Pizza, BBQ & Precision Culinary Labs (Pillar C — High-Habit Prosumer, Study, Mastery & Creator Workbenches)
- **Research Rubric Score:** **91/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `coupe-smith-ftcoh`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `coupe-smith`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#coupe-smith`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Craft cocktail & zero-proof bar inventory, dilution/ABV & acid-Brix lab
- **Competitor Gap Verified:** Top mixology apps like Mixel draw negative reviews for locking large recipe databases behind subscriptions/extra packs and cross-device bar-inventory sync glitches, while offering zero mathematical balance tools. Craft bartenders and zero-proof mixologists want Dave Arnold-style dilution/ABV/acid-Brix balancing alongside a local bar-bottle matcher with zero paywalled core database.
- **Primary ASO Keyword:** `cocktail balance calculator`
- **Secondary ASO Keywords:** `home bar bottle inventory`, `cocktail batch dilution calculator`, `zero proof mixology app`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Bottom-Sheet Inspector Deck & Matrix**
- **Design Archetype:** Editorial Ink
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F7F4EE` · Dark Surface: `#0E1318`
  - Primary Accent: `#9E3B33` · Secondary Accent: `#1F6357`
- **Typography Pairing:** Cormorant Garamond (Display/Drink Titles) + Inter / JetBrains Mono (Tabular Specs) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Interactive Acid-vs-Brix-vs-Dilution Ternary Balance Plot with live Sweet/Tart/Boozy zone indicator and coupe liquid fill animation
- **Native Android Superpower:** Android Share Sheet text/JSON spec importer and Dynamic App Shortcuts for quick Bar Matcher, Batch Scaler, and Acid-Brix Lab
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Liquid Intelligence cocktail thermodynamics: pre-dilution ABV, predicted ice dilution % by technique (stirred ~22-27%, shaken ~30-38%, built ~12-18%), post-dilution final ABV, titratable acid % (citric/malic/tartaric/super-juice), Brix sugar concentration, and Acid-to-Brix ratio balance gauge; zero-proof botanical/verjus ABV=0% parity; batch-scaling engine with pre-dilution water volume for bottled/freezer-door cocktails.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline ad-free cocktail spec book & dilution/ABV/acid-Brix balance calculator with zero account gate
- Local home-bar bottle matcher showing makeable alcoholic & zero-proof cocktails plus 1-bottle-away suggestions
- Batch & freezer-door cocktail water-dilution scaler with super-juice acid adjuster calculator
- Clean text/CSV recipe card & shopping list share

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`coupesmith_pro_monthly`): `$3.99/mo`
  - Annual Subscription (`coupesmith_pro_yearly`): `$24.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`coupesmith_pro_lifetime`): `$49.99`
- **Pro Features:**
- AI backbar bottle-shelf photo inventory scanner via Firebase AI Logic (gemini-2.5-flash)
- Multi-device bar inventory & house spec-book sync via Firebase Auth and Cloud Firestore
- Branded bar-menu & prep-spec PDF booklet export with batch dilution yields and cost-per-pour
- Unlimited custom spec versioning, spirit substitution matrix, and flavor-balance radar comparisons
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  Home-bar shelf photo scanner via gemini-2.5-flash that identifies bottles from an image and outputs a structured JSON bar inventory plus custom balanced/zero-proof specs using available ingredients.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`bar_bottles`, `cocktail_specs`, `batch_preps`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

## 5. Required Skills for This App's Dedicated Builder Chat
- `android-design-craft`
- `ui-ux-craft`
- `firebase-ai-logic-basics`
- `firebase-auth-basics`
- `firestore-rules-author`
- `app-security-audit`
- `android-qa-testing`
- `android-release-aso`

## 6. Mandatory Maestro KVM E2E Flows
- `.maestro/01-cocktail-dilution-acid-brix-balance.yaml`
- `.maestro/02-home-bar-bottle-matcher-and-batch.yaml`
- `.maestro/03-pro-shelf-photo-ai-and-spec-sync.yaml`
