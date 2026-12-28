# YieldHawk — Terminal de Análise de Investimento Imobiliário & BRRRR

**YieldHawk** (`com.northfield.yieldhawk`) é um terminal Android de análise imobiliária offline, construído com Jetpack Compose e Material 3. Avalie CapRate, retorno Cash-on-Cash, refinanciamento BRRRR (Cash-Out) e índices DSCR durante visitas a propriedades — mesmo em porões sem sinal de rede.

## Principais Recursos
- **Matriz de Sensibilidade 2D Taxa vs. Oferta :** Tela interativa em Compose que colore zonas seguras (`>= 1.25x` DSCR), monitoramento (`1.00–1.24x`) e perigo (`< 1.00x`) com base em variações de taxas de juros e preço de oferta, aplicando cenários com 1 toque.
- **Motor BRRRR & Dívida Completo :** Calcula NOI, Cap Rate, Cash-on-Cash, DSCR, empréstimo de refinanciamento (`ARV * LTV - (Compra + Reforma + Retenção)`), caixa retido, detecção de retorno infinito e amortização de 5 anos.
- **Construtor de Orçamento de Reforma Offline :** Detalhe item por item (telhado, HVAC, cozinha, banheiros, pisos, elétrica, hidráulica e imprevistos) offline com sincronização em tempo real.
- **Superpoderes Android Nativos :** Receptor de compartilhamento (`ACTION_SEND`) para importar listagens de URLs ou textos, widget Glance na tela inicial para monitorar seus 3 principais negócios e atalhos de inicialização.
- **YieldHawk Pro (Google Play Billing v8) :** Desbloqueia a análise por IA Gemini 2.5 Flash de fotos de propostas e anúncios MLS, memoriais de investimento em PDF profissionais, comparação de até 4 propriedades e backup opcional no Cloud Firestore.

## Privacidade & Garantia Offline
A análise principal, os testes de estresse, a orçamentação de reformas, as exportações CSV/JSON e o armazenamento local Room funcionam 100% offline, sem anúncios ou logins obrigatórios. O login do Google e a análise do Gemini são executados apenas mediante solicitação explícita do usuário.

## Compilação a partir do código-fonte
```bash
./gradlew assembleDebug testDebugUnitTest
```
