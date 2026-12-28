# Coupesmith — Laboratoire de Cocktail Artisanal & Sans Alcool

**Coupesmith** (`com.northfield.coupesmith`) est un établi de mixologie de précision hors-ligne, une calculatrice de thermodynamique de cocktails et un sélecteur de bouteilles de bar à la maison, développé en Kotlin natif et Jetpack Compose.

## Fonctionnalités Clés
- **Graphique Ternaire Interactif Acide · Brix · Dilution :** Carte d'équilibre doux/acidulé/alcoolisé en direct avec indicateur de remplissage de coupe animé et physique de dilution par la glace selon la technique (Secoué, Remué, Construit, En lot).
- **Parité Sans Alcool & Verjus :** Modélisation complète des acides tartrique/citrique, sirops et plantes à 0,0% ABV aux côtés des cocktails classiques.
- **Sélecteur de Bouteilles de Bar à la Maison :** Livre de recettes hors-ligne avec des suggestions « Préparer maintenant » et « À 1 bouteille près ».
- **Masseur de Lots & Porte de Congélateur :** Ajustez les recettes par portions ou par rendement de bouteille de 750 mL avec un calcul précis de l'eau de prédilution et des contrôles d'aptitude au congélateur à -18°C.
- **Partage et Raccourcis Android :** Importez des recettes depuis du texte/JSON via la feuille de partage Android et accédez directement au Lab Acide-Brix, au Sélecteur de Bar ou au Masseur de Lots.
- **Coupesmith Pro (Optionnel) :** Scanner photo d'étagère de bar par Gemini 2.5 Flash, synchronisation cloud optionnelle sur Firestore et exportation de livret PDF pour menus de bar.

## Confidentialité & Architecture
- Calculateur central 100% hors-ligne, sans publicités ni SDK de suivi.
- Zéro permission sensible à l'exécution (utilise le sélecteur de photos Android sans permission).
- Développé par **Northfield Software LTD** (`maanindersinghsidhu@gmail.com`).

## Compilation
```bash
./gradlew assembleDebug testDebugUnitTest
```
