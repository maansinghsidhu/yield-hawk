# YieldHawk — Terminal Analisis Properti Sewa & BRRRR

**YieldHawk** (`com.northfield.yieldhawk`) adalah terminal analisis real estate Android offline-first yang dibangun dengan Jetpack Compose dan Material 3. Uji stres CapRate, Cash-on-Cash Return, Pencairan Tunai Refinancing BRRRR, dan rasio DSCR saat melakukan survei properti—bahkan di basement tanpa sinyal.

## Fitur Utama
- **Peta Panas Sensitivitas Suku Bunga vs Penawaran 2D:** Matriks `Canvas` Compose interaktif yang mewarnai zona aman (`>= 1,25x` DSCR), pantau (`1,00–1,24x`), dan bahaya (`< 1,00x`) berdasarkan selisih suku bunga dan harga pembelian dengan penerapan skenario 1 ketukan.
- **Mesin BRRRR & Utang Lengkap:** Menghitung NOI, Cap Rate, Cash-on-Cash Return, DSCR, Pencairan Tunai Refi (`ARV * LTV - (Beli + Renovasi + Penahanan)`), Kas Tertinggal, deteksi Pengembalian Tak Terbatas, dan jadwal amortisasi 5 tahun.
- **Pembuat Ruang Lingkup Renovasi Offline:** Perinci biaya atap, HVAC, dapur, kamar mandi, lantai, kelistrikan, perpipaan, dan kontinjensi secara offline dengan sinkronisasi langsung ke total analisis.
- **Kekuatan Super Android Asli:** Penerima share-sheet (`ACTION_SEND`) untuk mengisi data properti dari URL/teks listing, Widget Layar Utama Jetpack Glance yang melacak 3 properti teratas Anda, dan pintasan peluncur.
- **YieldHawk Pro (Google Play Billing v8):** Membuka ekstraksi foto penawaran kontraktor & MLS Gemini 2.5 Flash, Memo Investasi PDF bermerek, perbandingan 4 properti berdampingan, properti tersimpan tanpa batas, dan cadangan Cloud Firestore multi-tenant opsional.

## Jaminan Privasi & Offline-First
Analisis inti, uji stres sensitivitas, penganggaran renovasi, ekspor CSV/JSON, dan penyimpanan Room lokal beroperasi 100% offline tanpa iklan dan tanpa kewajiban masuk akun. Masuk Google opsional dan analisis Gemini 2.5 Flash hanya berjalan saat dipicu secara eksplisit oleh pengguna.

## Membangun dari Sumber
```bash
./gradlew assembleDebug testDebugUnitTest
```