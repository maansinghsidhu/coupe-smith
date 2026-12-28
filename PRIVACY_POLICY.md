# Privacy Policy — Coupesmith

**Last Updated:** December 28, 2026  
**Developer:** Northfield Software LTD (`maanindersinghsidhu@gmail.com`)  
**Package:** `com.northfield.coupesmith`

## 1. Local-First Privacy
Coupesmith works 100% offline for cocktail balancing, home-bar bottle matching, batch scaling, and Super-Juice calculations. All recipes, custom specs, and bottle inventories are stored locally on your device using Android Room and DataStore. Coupesmith contains **no third-party advertising SDKs** and **no behavioral analytics trackers**.

## 2. Optional Cloud Sync & AI Shelf Scanner (Pro)
- **Google Sign-In & Cloud Firestore Sync (Optional):** Only activated if you choose to sign in from the Sync & AI Hub. Your bar inventory and custom specs are stored in your tenant-isolated Firestore workspace (`fleet-04-maani` / `coupe-smith`) solely to sync across your devices.
- **AI Backbar Photo Scanner (Optional):** When you select a shelf photo via the zero-permission Android Photo Picker and trigger a scan, the selected image is transmitted securely to Firebase AI Logic (`gemini-2.5-flash`) solely to identify bottles and return structured cocktail specs. Images are not stored permanently by Coupesmith.
- **Google Play Billing:** Subscriptions and lifetime unlocks are processed directly by Google Play. Coupesmith never accesses or stores your payment card details.

## 3. Permissions
Coupesmith requests zero sensitive runtime permissions (no camera, contacts, or location access).

## 4. Data Deletion & Contact
You can sign out and clear local app data anytime from Android Settings, or request deletion of synced cloud records by emailing `maanindersinghsidhu@gmail.com`.
