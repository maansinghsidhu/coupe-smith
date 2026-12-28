# Coupesmith — Craft Kokteyl & Alkolsüz Bar Laboratuvarı

**Coupesmith** (com.northfield.coupesmith), yerel Kotlin ve Jetpack Compose ile geliştirilmiş %100 çevrimdışı çalışabilen hassas bir mixology tezgahı, kokteyl termodinamiği hesaplayıcısı ve ev-bar şişe eşleştiricisidir.

## Temel Özellikler
- **İnteraktif Asit · Brix · Seyreltme Üçlü Grafiği:** Animeli coupe dolum göstergesi ve teknik bazlı buz erime fiziği (Çalkalanmış, Karıştırılmış, Bardakta, Parti) ile canlı tatlı/ekşi denge haritası.
- **Alkolsüz & Verjus Desteği:** Klasik kokteyllerin yanı sıra tam %0.0 ABV botanik, şurup ve asit-brix modellemesi.
- **Ev-Bar Şişe Eşleştiricisi:** 'Şimdi Yapılabilir' ve '1 Şişe Eksik' kilit açma önerilerine sahip çevrimdışı reçete kitabı.
- **Parti & Buzluk Ölçekleyici:** Ön seyreltme suyu, -18 °C dondurucu akışkanlık testleri ve Super-Juice asit ağırlık hesaplamalarıyla porsiyona veya 750 ml şişe verimine göre ölçeklendirme.
- **Android Paylaşım Sayfası & Kısayollar:** Android Paylaşım Sayfası aracılığıyla metin/JSON olarak reçete içe aktarma.
- **Coupesmith Pro (İsteğe Bağlı):** Gemini 2.5 Flash şişe rafı tarayıcısı, isteğe bağlı bulut senkronizasyonu ve markalı PDF menü kitapçıkları.

## Gizlilik & Mimari
- Reklam ve takipçi içermeyen %100 çevrimdışı temel hesap makinesi.
- Hassas çalışma izni gerektirmez (Android Sıfır İzinli Fotoğraf Seçici kullanır).
- **Northfield Software LTD** (maanindersinghsidhu@gmail.com) tarafından geliştirilmiştir.

## Derleme
`ash
./gradlew assembleDebug testDebugUnitTest
`
