# YieldHawk (`yield-hawk`) — Bespoke Commercial Google Play Specification

- **Global Portfolio Number:** App #70 of 150 (Wave 3 · Position #10/30)
- **Package ID:** `com.northfield.yieldhawk`
- **Google Play Title (`<= 30` chars):** `YieldHawk: Rental Deal & BRRRR`
- **Cluster & Pillar:** `A5` — Independent Logistics, Events, Hospitality, Rental & Service Solopreneurs (Pillar A — Field Trade & Solo-Business Estimators/Inspectors)
- **Research Rubric Score:** **95/100**
- **Firebase Blaze Project:** `fleet-04-maani`
- **Identity Platform Auth Tenant ID (`FIREBASE_TENANT_ID`):** `yield-hawk-p22e8`
- **Named Cloud Firestore Database ID (`FIRESTORE_DATABASE_ID`):** `yield-hawk`
- **Privacy Policy URL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#yield-hawk`

---

## 1. Market Research & Competitor Gap Evidence
- **Value Proposition:** Stress-test CapRate, BRRRR & DSCR deals offline on walk-throughs.
- **Competitor Gap Verified:** DealCheck, BiggerPockets, and Stessa users on Play Store complain of $12-$39/mo subscriptions just to save >3 properties or export PDFs, mobile-app sync glitches, and stripped-down mobile rehab itemizers that force desktop logins during property walk-throughs.
- **Primary ASO Keyword:** `rental property calculator brrrr`
- **Secondary ASO Keywords:** `cap rate dscr calculator`, `cash on cash return app`, `real estate rehab estimator offline`

## 2. Strictly Bespoke UX & Visual Identity (ZERO Starter Templates Allowed)
- **UX Navigation Paradigm (Build Ground-Up):** **Matrix Stress-Test Workbench (top KPI strip + interactive 2D DSCR/Interest-Rate vs. Purchase-Price sensitivity heatmap & BRRRR slider deck)**
- **Design Archetype:** Institutional Underwriting Terminal — crisp ledger slate, deep emerald yield highlights, and amber DSCR risk indicators
- **Verified Light/Dark Brand Palette (`>= 4.5:1` WCAG Contrast):**
  - Light Surface: `#F5F7FA` · Dark Surface: `#0F171E`
  - Primary Accent: `#0F766E` · Secondary Accent: `#B45309`
- **Typography Pairing:** Manrope Bold + IBM Plex Mono SemiBold (tabular financial ratios) (use `fontFeatureSettings = "tnum"` on all numeric metrics/calculators).
- **Signature Custom Compose `Canvas` / Interactive Control:** Compose Canvas 2D DSCR & Cash-on-Cash Sensitivity Heatmap Grid coloring safe green (>=1.25 DSCR) vs. danger red zones across interest-rate and offer-price offsets
- **Native Android Superpower:** Android Share Target accepting listing text/URLs to pre-fill deal tabs + Home Screen Glance Widget tracking Top 3 Pipeline Deals by Cash-on-Cash & DSCR
- **Permissions Policy:** None (zero sensitive runtime permissions; use zero-permission Android Photo Picker where image import is needed)

## 3. Core Pure-Kotlin Domain Engine
Real Estate Deal Underwriting Engine: computes NOI = gross_scheduled_rent * (1 - vacancy_pct) - opex (taxes, insurance, capex_reserve, prop_mgmt); CapRate = NOI / purchase_price; CashOnCash = (NOI - annual_debt_service) / total_cash_invested; BRRRR Refi Cash-Out = (ARV * refi_ltv) - (purchase + rehab + holding_costs); DSCR = NOI / annual_debt_service with 2D rate/purchase stress matrix.

## 4. Two-Tier Commercial Value & Monetization (Google Play Billing Library v8)

### Generous Free Tier (100% Offline-Capable, Zero Forced Login, Zero Ads)
- 100% offline CapRate, Cash-on-Cash, BRRRR & DSCR deal calculator with zero login wall and zero ads
- Interactive 2D Interest-Rate vs. Purchase-Price DSCR stress-test sensitivity grid
- Line-by-line mobile rehab budget builder (roof, HVAC, kitchen, contingency) usable in basements with zero signal
- Instant plain-text & CSV deal snapshot share for partners and hard-money lenders

### High-Converting Paid Pro Tier (`com.android.billingclient:billing-ktx:8.0.0`)
- **Play Billing Product IDs & Pricing:**
  - Monthly Subscription (`yieldhawk_pro_monthly`): `$6.99/mo`
  - Annual Subscription (`yieldhawk_pro_yearly`): `$49.99/yr` *(highlighted best-value plan)*
  - Lifetime One-Time Unlock (`yieldhawk_pro_lifetime`): `$79.99`
- **Pro Features:**
- Gemini 2.5 Flash MLS listing & contractor rehab-bid PDF/photo extractor into full underwriting model
- Multi-device portfolio backup & partner deal-room sync via Google Sign-In & Cloud Firestore
- Lender-ready branded PDF Investment Memo with 5-year amortization, BRRRR refi table & sensitivity matrix
- Unlimited saved deals, side-by-side 4-property comparison matrix & custom local property-tax/insurance presets
- **Firebase AI Logic (`com.google.firebase:firebase-ai` -> `gemini-2.5-flash`):**
  MLS Listing & Contractor Bid Analyzer (gemini-2.5-flash): extracts rent roll, tax history, HOA, and itemized rehab line-items from pasted listing text or contractor bid photos into structured underwriting assumptions and risk flags.
  *(Must support deterministic offline/CI preview fallback when `google-services.json` is absent in untrusted PR CI or device is offline, and live `Firebase.ai.generativeModel("gemini-2.5-flash")` when `google-services.json` is present!)*
- **Multi-Device Cloud Sync (Identity Platform Tenant + Named Firestore DB):**
  - Tenant-scoped `FirebaseAuth`: `FirebaseAuth.getInstance().apply { tenantId = BuildConfig.FIREBASE_TENANT_ID }` + Google Credential Manager sign-in (strictly optional in Settings/Sync — never block cold start!).
  - Named `FirebaseFirestore`: `FirebaseFirestore.getInstance(FirebaseApp.getInstance(), BuildConfig.FIRESTORE_DATABASE_ID)` syncing owner-scoped collections (`property_deals`, `rehab_scopes`, `lender_scenarios`) under `/users/{uid}/records/<collection>/items/{docId}`, `/users/{uid}/backups/{docId}`, `/users/{uid}/preferences/{docId}`, and `/users/{uid}/ai_history/{docId}`.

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
- `.maestro/01-run-brrrr-arv-refi-analysis.yaml`
- `.maestro/02-inspect-dscr-stress-matrix.yaml`
- `.maestro/03-add-rehab-scope-items.yaml`
