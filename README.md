# YieldHawk — Rental Deal & BRRRR Underwriting Terminal

**YieldHawk** (`com.northfield.yieldhawk`) is an offline-first Android real estate underwriting terminal built with Jetpack Compose and Material 3. Stress-test CapRate, Cash-on-Cash Return, BRRRR Refinance Cash-Out, and DSCR ratios during property walk-throughs—even in basements with zero signal.

## Key Capabilities
- **2D Rate vs. Offer Sensitivity Heatmap:** Interactive Compose `Canvas` matrix coloring safe (`>= 1.25x` DSCR), watch (`1.00–1.24x`), and danger (`< 1.00x`) zones across interest-rate and purchase-price offsets with 1-tap scenario application.
- **Full BRRRR & Debt Engine:** Computes NOI, Cap Rate, Cash-on-Cash Return, DSCR, Refinance Cash-Out (`ARV * LTV - (Purchase + Rehab + Holding)`), Cash Left in Deal, Infinite Return detection, and a 5-year amortization schedule.
- **Offline Rehab Scope Builder:** Itemize roof, HVAC, kitchen, bath, flooring, electrical, plumbing, and contingency costs offline with live synchronization to total underwriting.
- **Native Android Superpowers:** Share-sheet receiver (`ACTION_SEND`) to pre-fill deals from listing URLs/text, Jetpack Glance Home Screen Widget tracking your Top 3 pipeline deals, and launcher shortcuts.
- **YieldHawk Pro (Google Play Billing v8):** Unlocks Gemini 2.5 Flash MLS & contractor bid photo extraction, branded PDF Investment Memos, 4-property side-by-side comparison, unlimited saved deals, and optional multi-tenant Cloud Firestore backup.

## Privacy & Offline-First Guarantee
Core underwriting, sensitivity stress testing, rehab budgeting, CSV/JSON exports, and local Room storage operate 100% offline with zero ads and zero forced login. Optional Google Sign-In and Gemini 2.5 Flash analysis run only when explicitly triggered by the user.

## Build from Source
```bash
./gradlew assembleDebug testDebugUnitTest
```
