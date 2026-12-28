# Privacy Policy — YieldHawk

**Effective Date:** December 28, 2026  
**Developer:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Support Contact:** maanindersinghsidhu@gmail.com  
**Online Policy URL:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#yield-hawk

## 1. Local-First Underwriting Data
YieldHawk stores your property deals, rehab scope items, and underwriting preferences locally on your device using Android Room and DataStore. Core calculations, 2D DSCR stress testing, and CSV/JSON/PDF exports work 100% offline without an account or internet connection.

## 2. Optional Cloud Sync & Google Sign-In
If you choose to sign in with Google in Settings (YieldHawk Pro), your account is authenticated through Firebase Authentication (Identity Platform tenant `yield-hawk-p22e8`) and your property deals, rehab scopes, and preferences are synced to your private user-scoped path in Cloud Firestore (`yield-hawk`). We never sell, rent, or share your financial deal data with third parties.

## 3. Optional Gemini AI Listing & Bid Analyzer
When you explicitly tap **Analyze Listing**, any pasted listing text or selected contractor bid photo is processed via Firebase AI Logic (`gemini-2.5-flash`) solely to extract underwriting assumptions and risk flags.

## 4. Permissions & Ads
YieldHawk contains zero third-party ad SDKs and requests zero sensitive runtime permissions (using the Android Photo Picker when you choose to attach a contractor bid image).

## 5. Data Deletion
You can delete individual deals at any time inside the app, clear app storage on Android, or request cloud data deletion by emailing `maanindersinghsidhu@gmail.com`.
