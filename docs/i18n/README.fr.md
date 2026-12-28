# YieldHawk — Terminal d'Analyse d'Investissement Locatif & BRRRR

**YieldHawk** (`com.northfield.yieldhawk`) est un terminal Android d'investissement immobilier hors ligne, conçu avec Jetpack Compose et Material 3. Évaluez le CapRate, le rendement Cash-on-Cash, le refinancement BRRRR (Cash-Out) et les ratios DSCR lors de vos visites de biens — même dans les sous-sols sans réseau.

## Fonctionnalités Clés
- **Matrice de Sensibilité 2D Taux vs. Offre :** Canevas interactif Compose colorant les zones sûres (`>= 1.25x` DSCR), de surveillance (`1.00–1.24x`) et de danger (`< 1.00x`) selon les variations de taux d'intérêt et de prix d'achat, avec application de scénarios en 1 clic.
- **Moteur BRRRR & Dette Complet :** Calcule le NOI, le Cap Rate, le Cash-on-Cash, le DSCR, le prêt de refinancement (`ARV * LTV - (Achat + Rénovation + Détention)`), la trésorerie restante, la détection de rendement infini et un calendrier d'amortissement sur 5 ans.
- **Constructeur de Devis de Rénovation Hors Ligne :** Détailliez poste par poste (toiture, CVC, cuisine, salle de bains, sols, électricité, plomberie et imprévus) hors ligne avec synchronisation en direct.
- **Superpouvoirs Android Natifs :** Récepteur de partage (`ACTION_SEND`) pour importer des annonces depuis des URL ou du texte, widget Glance sur l'écran d'accueil pour suivre vos 3 meilleures affaires, et raccourcis de lanceur.
- **YieldHawk Pro (Google Play Billing v8) :** Débloque l'analyse par IA Gemini 2.5 Flash de photos de devis et d'annonces MLS, les mémorandums d'investissement PDF professionnels, la comparaison comparative de 4 biens et la sauvegarde optionnelle sur Cloud Firestore.

## Confidentialité & Garantie Hors Ligne
L'analyse de base, les stress tests, la budgétisation des travaux, les exports CSV/JSON et le stockage local Room fonctionnent à 100 % hors ligne, sans publicité ni connexion obligatoire. La connexion Google et l'analyse Gemini ne s'activent qu'à la demande explicite de l'utilisateur.

## Compilation à partir des sources
```bash
./gradlew assembleDebug testDebugUnitTest
```
