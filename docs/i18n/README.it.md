# YieldHawk — Terminale di Analisi Immobiliare &amp; BRRRR

**YieldHawk** (`com.northfield.yieldhawk`) è un terminale Android offline-first per la valutazione immobiliare, sviluppato con Jetpack Compose e Material 3. Sottoponi a stress test i tassi di capitalizzazione, il ritorno Cash-on-Cash, la liquidità di rifinanziamento BRRRR e i rapporti DSCR durante i sopralluoghi, anche nei seminterrati senza campo.

## Funzionalità Principali
- **Matrice di Sensibilità 2D Tasso vs Offerta:** Matrice interattiva `Canvas` in Compose per evidenziare zone sicure (`>= 1.25x` DSCR), di attenzione (`1.00–1.24x`) e di pericolo (`< 1.00x`).
- **Motore BRRRR &amp; Debito Completo:** Calcola NOI, Tasso Cap, Cash-on-Cash, DSCR, Cash-Out di rifinanziamento (`ARV * LTV - (Acquisto + Ristrutturazione + Costi di mantenimento)`), capitale rimasto nell'affare e piano di ammortamento a 5 anni.
- **Computo Metrico Ristrutturazione Offline:** Elenca tetti, impianti HVAC, cucine, bagni e pavimenti offline con sincronizzazione in tempo reale.
- **Superpoteri Nativi Android:** Ricevitore di condivisione (`ACTION_SEND`) per importare annunci, widget Glance per i Top 3 affari e collegamenti rapidi.
- **YieldHawk Pro (Google Play Billing v8):** Sblocca l'estrazione AI Gemini 2.5 Flash, memo di investimento PDF professionali, confronto a 4 proprietà e sincronizzazione cloud opzionale.

## Privacy &amp; Garanzia Offline-First
Tutti i calcoli, gli stress test e l'archiviazione Room locale operano al 100% offline senza pubblicità o login obbligatori.

## Compilazione dal Sorgente
```bash
./gradlew assembleDebug testDebugUnitTest
```
