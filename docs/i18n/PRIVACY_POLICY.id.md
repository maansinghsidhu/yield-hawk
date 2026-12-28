# Kebijakan Privasi — YieldHawk

**Tanggal Efektif:** 28 Desember 2026  
**Pengembang:** Northfield Software LTD (89 Queens Head Road, Birmingham, UK)  
**Kontak Dukungan:** maanindersinghsidhu@gmail.com  
**URL Kebijakan Online:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#yield-hawk

## 1. Data Analisis Berbasis Lokal (Local-First)
YieldHawk menyimpan data properti, item ruang lingkup renovasi, dan preferensi analisis Anda secara lokal di perangkat Anda menggunakan Android Room dan DataStore. Perhitungan inti, uji stres DSCR 2D, dan ekspor CSV/JSON/PDF bekerja 100% offline tanpa akun atau koneksi internet.

## 2. Sinkronisasi Cloud & Masuk Google Opsional
Jika Anda memilih untuk masuk dengan Google di Pengaturan (YieldHawk Pro), akun Anda diautentikasi melalui Firebase Authentication (tenant Identity Platform `yield-hawk-p22e8`) dan data properti, ruang lingkup renovasi, serta preferensi Anda disinkronkan ke jalur pribadi terisolasi pengguna di Cloud Firestore (`yield-hawk`). Kami tidak pernah menjual, menyewakan, atau membagikan data keuangan Anda kepada pihak ketiga.

## 3. Analis Listing & Penawaran AI Gemini Opsional
Ketika Anda secara eksplisit mengetuk **Analisis Listing**, teks listing atau foto penawaran kontraktor yang ditempelkan akan diproses melalui Firebase AI Logic (`gemini-2.5-flash`) semata-mata untuk mengekstrak asumsi analisis dan bendera risiko.

## 4. Izin & Iklan
YieldHawk tidak berisi SDK iklan pihak ketiga dan meminta nol izin runtime sensitif (menggunakan Android Photo Picker saat Anda memilih untuk melampirkan gambar penawaran kontraktor).

## 5. Penghapusan Data
Anda dapat menghapus properti individual kapan saja di dalam aplikasi, menghapus penyimpanan aplikasi di Android, atau meminta penghapusan data cloud dengan mengirim email ke `maanindersinghsidhu@gmail.com`.