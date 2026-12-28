# YieldHawk — Design Identity (`docs/DESIGN_IDENTITY.md`)

## 1. Visual Archetype & Brand Mood
- **Archetype:** **Institutional Underwriting Terminal** (crisp ledger slate, deep emerald yield highlights, amber DSCR watch alerts, and crimson negative-leverage zones).
- **Anti-Slop Differentiation:** Rejects generic card-stack calculators and bottom-bar CRUD templates. Opens directly into the **Matrix Stress-Test Workbench** — a persistent top tabular KPI strip paired with an interactive 2D Compose `Canvas` sensitivity heatmap and tactile BRRRR underwriting slider deck, designed to read effortlessly in sunlit walk-throughs and dim basements with zero signal.

## 2. Color System (`>= 4.5:1` WCAG AA Verified)
Material You dynamic color is exposed as an optional toggle in Settings (defaulting **OFF** so YieldHawk's signature underwriting palette defines first impressions and store screenshots).

| Token | Light Mode | Dark Mode | Contrast Role |
|---|---|---|---|
| `background` | `#F5F7FA` | `#0F171E` | Crisp ledger slate / deep terminal night |
| `surface` | `#FFFFFF` | `#141F29` | Elevated underwriting panels |
| `surfaceVariant` | `#E6ECF2` | `#1E2D3B` | Recessed input wells & matrix headers |
| `onBackground` / `onSurface` | `#0D151C` | `#F1F5F9` | Primary ledger ink (`> 14:1` contrast) |
| `onSurfaceVariant` | `#405162` | `#A6B8C9` | Axis labels & metadata (`> 6.5:1` contrast) |
| `primary` | `#0F766E` | `#2DD4BF` | Safe yield (`DSCR >= 1.25`) & primary CTA (`5.48:1` on white, `9.9:1` on `#0F171E`) |
| `onPrimary` | `#FFFFFF` | `#042F2E` | High-legibility button text |
| `primaryContainer` | `#CCFBF1` | `#115E59` | Safe zone badge & active workbench pill |
| `secondary` | `#B45309` | `#F59E0B` | Borderline DSCR (`1.00–1.24`) risk indicator (`5.02:1` on white, `8.4:1` on `#0F171E`) |
| `secondaryContainer` | `#FEF3C7` | `#78350F` | Watch-zone callout tint |
| `error` | `#B91C1C` | `#FCA5A5` | Danger zone (`DSCR < 1.00`) & negative cashflow (`6.47:1` on white, `9.1:1` on `#0F171E`) |
| `tertiary` | `#1E3A5F` | `#60A5FA` | Amortization & Refi LTV analytics accent |

Every financial status cue pairs color with an explicit icon and numeric/text badge (`SAFE`, `WATCH`, `RISK`) — never color alone.

## 3. Typography Pairing (`tnum` Mandatory)
- **Display & Body:** `Manrope` (`Regular`, `Medium`, `SemiBold`, `Bold`) in `res/font/` — geometric editorial clarity for property addresses, workbench tabs, and underwriting labels.
- **Financial Ratios & Matrix Cells:** `IBM Plex Mono` (`Regular`, `Medium`, `SemiBold`) in `res/font/` with `fontFeatureSettings = "tnum"` applied to every currency readout, CapRate, Cash-on-Cash, DSCR ratio, heatmap cell, and amortization row so columns align cleanly as sliders move.
- **Font Scaling Resilience:** Every KPI strip, tab label, button, and table cell scales cleanly up to `150%` (`fontScale = 1.5f`) using flexible `heightIn(min = 48.dp)`, wrapping layouts, and `FlowRow` rather than fixed-height clipping.

## 4. Signature Interactive Control & Motion
- **2D DSCR & Cash-on-Cash Sensitivity Heatmap (`SensitivityHeatmapCanvas`):**
  - Custom Compose `Canvas` rendering a 5x5 matrix of Interest-Rate offsets (`-1.5%`, `-0.75%`, `0.0%`, `+0.75%`, `+1.5%`) against Offer-Price offsets (`-15%`, `-7.5%`, `0.0%`, `+5%`, `+10%`).
  - Tap or drag across cells to pin an exact scenario with `HapticFeedbackType.TextHandleMove`, displaying an inline scenario callout (`Offer Price`, `Interest Rate`, `DSCR`, `Monthly Cash Flow`, `Cash-on-Cash %`) and one-tap **Apply Scenario** action.
  - Supports instant toggle between **DSCR Mode** (safe `>= 1.25`, watch `1.00–1.24`, danger `< 1.00`) and **Cash-on-Cash Mode** (`>= 10%`, `5%–10%`, `< 5%`).
- **Tactile Feedback:** Spring-interpolated KPI readouts (`animateFloatAsState`) and crisp haptic ticks when crossing the `1.25x` DSCR threshold or `100%` BRRRR cash-out threshold.

## 5. Native Android Superpowers
1. **Android Share Target (`ACTION_SEND` `text/plain`):** Share any MLS/Zillow/Redfin listing URL or copied property text directly into YieldHawk from any app to spin up a pre-filled deal tab (with offline heuristic extraction + 1-tap Gemini 2.5 Flash deep analysis).
2. **Jetpack Glance Home Screen Widget (`YieldHawkPipelineWidget`):** Resizable, theme-aware home screen widget tracking the **Top 3 Pipeline Deals** ranked by Cash-on-Cash & DSCR with deep-link tap-to-open.
3. **Static App Shortcuts (`shortcuts.xml`):** Long-press launcher icon shortcuts for **New BRRRR Deal** and **DSCR Stress Matrix**.
