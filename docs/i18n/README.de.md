# YieldHawk — Mietdeal- &amp; BRRRR-Analyseterminal

**YieldHawk** (`com.northfield.yieldhawk`) ist ein offline-fähiges Android-Terminal für die Immobilienbewertung, entwickelt mit Jetpack Compose und Material 3. Testen Sie Kapitalrendite (CapRate), Cash-on-Cash-Rendite, BRRRR-Refinanzierungs-Cash-Out und DSCR-Verhältnisse direkt bei Objektbesichtigungen – selbst im Keller ohne Mobilfunksignal.

## Hauptfunktionen
- **2D-Zins- vs. Angebot-Sensitivitätsmatrix:** Interaktive Compose-`Canvas`-Matrix zur farblichen Hervorhebung sicherer (`>= 1,25x` DSCR), beobachtenswerter (`1,00–1,24x`) und kritischer (`< 1,00x`) Zonen über Zins- und Kaufpreisabweichungen hinweg.
- **Vollständige BRRRR- &amp; Kreditberechnung:** Berechnet NOI, Kapitalrendite, Cash-on-Cash, DSCR, Refinanzierungs-Cash-Out (`ARV * LTV - (Kauf + Sanierung + Haltekosten)`), im Deal gebundenes Kapital und 5-Jahres-Amortisationspläne.
- **Offline-Sanierungskalkulator:** Erfassen Sie Dach, HVAC, Küche, Bad, Böden und Sanitärinstallationen offline mit Live-Synchronisation.
- **Native Android-Superkräfte:** Teilen-Empfänger (`ACTION_SEND`) zum Importieren von Inseraten, Glance-Home-Screen-Widget für Ihre Top-3-Deals und Schnellstart-Verknüpfungen.
- **YieldHawk Pro (Google Play Billing v8):** Schaltet Gemini 2.5 Flash KI-Extraktion, professionelle PDF-Investmentdossiers, 4-Objekt-Vergleiche und optionalen Cloud-Sync frei.

## Datenschutz &amp; Offline-Garantie
Alle Berechnungen, Stress- und Sanierungsanalysen sowie die lokale Room-Speicherung erfolgen zu 100 % offline ohne Werbung und Zwangsanmeldung.

## Aus dem Quellcode bauen
```bash
./gradlew assembleDebug testDebugUnitTest
```
