# Politique de Confidentialité — Coupesmith

**Dernière mise à jour :** 28 décembre 2026  
**Développeur :** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Package :** `com.northfield.coupesmith`

## 1. Confidentialité Locale d'Abord
Coupesmith fonctionne 100% hors-ligne pour l'équilibrage des cocktails, l'association de bouteilles de bar, le dimensionnement des lots et les calculs de super-jus. Toutes les recettes, fiches personnalisées et l'inventaire des bouteilles sont stockés localement sur votre appareil à l'aide d'Android Room et DataStore. Coupesmith ne contient **aucun SDK publicitaire tiers** et **aucun traqueur d'analyse comportementale**.

## 2. Synchronisation Cloud Optionnelle & Scanner d'Étagère IA (Pro)
- **Connexion Google & Synchronisation Cloud Firestore (Optionnelle) :** Activée uniquement si vous choisissez de vous connecter depuis le hub de synchronisation et d'IA. Votre inventaire de bar et vos recettes personnalisées sont stockés dans votre espace de travail Firestore isolé (`fleet-04-maani` / `coupe-smith`) uniquement pour la synchronisation entre vos appareils.
- **Scanner Photo d'Étagère par IA (Optionnel) :** Lorsque vous sélectionnez une photo d'étagère via le sélecteur de photos Android (sans permission) et lancez une analyse, l'image sélectionnée est transmise en toute sécurité à Firebase AI Logic (`gemini-2.5-flash`) uniquement pour identifier les bouteilles et retourner des recettes structurées. Les images ne sont pas stockées de manière permanente par Coupesmith.
- **Facturation Google Play :** Les abonnements et déblocages à vie sont traités directement par Google Play. Coupesmith n'accède jamais et ne stocke jamais les détails de votre carte de paiement.

## 3. Permissions
Coupesmith ne demande aucune permission sensible à l'exécution (pas d'accès à l'caméra, aux contacts ou à la localisation).

## 4. Suppression de Données & Contact
Vous pouvez vous déconnecter et effacer les données locales de l'application à tout moment depuis les Paramètres Android, ou demander la suppression des enregistrements cloud synchronisés en envoyant un e-mail à `maanindersinghsidhu@gmail.com`.
