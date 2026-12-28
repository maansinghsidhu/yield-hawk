# YieldHawk — Kiralık Mülk & BRRRR Fizibilite Terminali

**YieldHawk** (`com.northfield.yieldhawk`), Jetpack Compose ve Material 3 ile oluşturulmuş çevrimdışı öncelikli bir Android gayrimenkul yatırım ve analiz terminalidir. Sinyal olmayan bodrum katlarında bile mülk gezileri sırasında CapRate, Cash-on-Cash Return, BRRRR Refinansman Nakit Çıkışı ve DSCR oranlarını stres testine tabi tutun.

## Temel Özellikler
- **2B Faiz Oranı ve Teklif Sensitivite Isı Haritası:** Faiz ve satın alma fiyatı farklarında güvenli (`>= 1.25x` DSCR), takip (`1.00–1.24x`) ve tehlike (`< 1.00x`) bölgelerini renklendiren, 1 dokunuşla senaryo uygulaması sunan interaktif Compose `Canvas` matrisi.
- **Tam BRRRR ve Borç Motoru:** NOI, Cap Rate, Cash-on-Cash Return, DSCR, Refi Nakit Çıkışı (`ARV * LTV - (Alım + Tadilat + Elde Tutma)`), Anlaşmada Kalan Nakit, Sınırsız Getiri tespiti ve 5 yıllık itfa takvimi hesaplar.
- **Çevrimdışı Tadilat Kapsamı Oluşturucu:** Toplam analize canlı senkronizasyon ile çatı, klima, mutfak, banyo, zemin, elektrik, tesisat ve beklenmeyen durum maliyetlerini çevrimdışı olarak kaleme alın.
- **Yerel Android Süper Güçleri:** İlan URL'lerinden/metinlerinden anlaşmaları önceden doldurmak için paylaşım sayfası alıcısı (`ACTION_SEND`), İlk 3 yatırım hattı anlaşmanızı takip eden Jetpack Glance Ana Ekran Widget'ı ve başlatıcı kısayolları.
- **YieldHawk Pro (Google Play Billing v8):** Gemini 2.5 Flash MLS & müteahhit teklif fotoğrafları çıkarma, markalı PDF Yatırım Notu, 4 mülk yan yana karşılaştırma, sınırsız kaydedilmiş anlaşma ve isteğe bağlı çok kiracılı Cloud Firestore yedeğinin kilidini açar.

## Gizlilik ve Çevrimdışı Öncelikli Garanti
Temel analiz, hassaslık stres testi, tadilat bütçelemesi, CSV/JSON dışa aktarımları ve yerel Room depolaması; reklamlar ve zorunlu oturum açma olmadan %100 çevrimdışı çalışır. İsteğe bağlı Google ile Oturum Açma ve Gemini 2.5 Flash analizi yalnızca kullanıcı tarafından açıkça tetiklendiğinde çalışır.

## Kaynaktan Derleme
```bash
./gradlew assembleDebug testDebugUnitTest
```