# Gösterim ve savunma

## İki saatlik son çalışma

| Süre | Uygulama |
|---|---|
| 25 dk | Normal ve gizli pencerelerde iki ayrı üye oluştur. İlk hesapta V1 seç, ikinci hesapta aynı koltuğu dene. Sonra ilk hesapta S1 ekle. V1 için öğrenci seç. Ödeme reddini ve süre dolmadan başarıyı göster. |
| 20 dk | İki QR biletin birini iptal et. Yönetici oturumunda satışları kontrol et. Bir konser ekle, fiyat ve kapasiteyi düzenle, konseri iptal et. Ekran görüntülerini kaydet. |
| 35 dk | Raporun 6. bölümündeki eski durum tespitini yeni test sonuçları ve kendi gözlemlerinle güncelle. Güncel sınıf diyagramını kullan. Öğretim elemanının beyan ve kaynak kurallarını kontrol et. |
| 30 dk | Sunumda problem, mimari, desenler, demo, test kanıtı ve sınırlamaları anlat. Aşağıdaki soruları kodu açarak cevapla. |
| 10 dk | git status ve git diff ile değişiklikleri incele. Yalnızca proje dosyalarını commit edip GitHub'a gönder. |

## Kod üzerinden savunma

1. **A1 aynı anda seçilirse ne olur?** BookingFacade önce konseri okuma kilidiyle alır. JpaSeatRepository.lockOrdered koltukları artan kimlikle yazma kilidine alır. İkinci istek bekledikten sonra güncel rezervasyonu görür. PostgreSQL aktif rezervasyon ve aktif bilet için iki koşullu benzersiz indeks uygular.
2. **Kilit on dakika sürüyor mu?** Kilit kısa veritabanı işlemi boyunca tutulur. On dakika Reservation.expiresAt üzerindeki iş kuralıdır. Zamanlayıcı gecikse bile yeni istek sürenin dolduğunu kontrol eder.
3. **İki koltuktan biri geçersizse?** quote tüm seçimleri doğrular. checkout tek ödeme simülasyonundan sonra her koltuk için TicketCreator.issue çağırır. Hata işlemdeki bütün yazımları geri alır.
4. **Strategy ile State nasıl ayrılır?** PricingService en yüksek uygun indirimi seçer. SeatState bir koltuğun o an izin verdiği davranışları belirler. İkisi de tek başına yarış koşulunu çözmez.
5. **Bildirim başarısız olursa?** NotificationListener işlem tamamlandıktan sonra ayrı bir işlem açar. Satış korunur. Kalıcı yeniden deneme kuyruğu bulunmaz.
6. **Bu sürümün sınırları neler?** Ödeme ve öğrenci beyanı simüledir. QR yalnızca rastgele bilet anahtarı taşır. Turnike uygulaması yoktur. Koltuk planı seçimde veya yenilemede güncellenir. İki tarayıcı arasında canlı yayın yapılmaz.
