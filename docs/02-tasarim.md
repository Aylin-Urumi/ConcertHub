# ConcertHub | Sistem tasarımı

## Mimari karar

Tek Spring Boot uygulaması ve tek PostgreSQL veritabanı, çoklu koltuk satışını tek yerel işlemde tutar. Dört katman sorumlulukları ayırır. Bedeli küçük değişikliklerde bile birkaç sınıfa dokunabilmektir. Paket kökü önerisi src/main/java/com/concerthub altında aşağıdaki gibidir.

| Paket | Sorumluluk | Sınır |
|---|---|---|
| presentation | MVC Controller, form doğrulaması, Thymeleaf görünüm modeli | Repository çağırmaz. Şablonlar resources/templates, yerel Bootstrap, CSS ve JS resources/static altında. |
| application | BookingFacade, ConcertService, işlem yönetimi, ödeme ve veri erişim arayüzleri | Oturum sahibi ve işlem sırasını denetler. |
| domain | Concert, Seat, Reservation, Ticket, fiyat kuralları ve olaylar | Controller, Spring Data ve ödeme sağlayıcısını bilmez. |
| infrastructure | JPA Repository uygulamaları, Spring Security, ödeme adaptörleri, zamanlayıcı, bildirim dinleyicisi | İç katmanın arayüzlerini uygular. |

Tarayıcı ve localhost sunucusu istemci-sunucu modelidir. Merkezi doğrulama sağlar, her seçim ağ isteği gerektirir. MVC ile Thymeleaf ilk planı üretir, JavaScript seçim sonuçlarını günceller. İki görünümün tutarlılığı için durum kaynağı sunucudur. Olay tabanlı bildirim satıştan ayrılır, ancak işlem sonrasındaki dinleyici hatası bildirimi kaybettirebilir. Hata kayda alınır, kullanıcıya tamamlanmış satış için tekrar ödeme önerilmez.

Mikroservisler bağımsız dağıtım sağlar ancak çoklu satışta dağıtık tutarlılık maliyeti getirir. SOA farklı kurumsal sistemleri bağlamakta yararlıdır, burada bağımsız tüketici yoktur. Sunucusuz işlevlerin talebe göre ölçeklenmesi yerel çevrimdışı kullanımda ek çalışma ortamını haklı çıkarmaz.

## Veri bütünlüğü ve işlem sırası

1. Her konser kendi Seat satırlarına sahiptir. UNIQUE(concert_id, code) aynı konser içinde yinelenen kodu engeller. Kapasite kategoriye göre koltuk sayısından türetilir. Durum Seat üzerinde tutulur. Reservation sahibi, bitişi, fiyatı ve benzersiz seçim kimliğini taşır. Seat üzerinde en fazla bir güncel rezervasyon bağlantısı bulunur.
2. Her yazma işlemi önce konseri okuma kilidiyle, sonra ilgili koltukları artan kimlik sırasıyla JPA PESSIMISTIC_WRITE ile alır. Konser düzenleme ve iptalinde konser kilidi yazma kilididir. Aynı sıra zamanlayıcı için de geçerlidir. Bu sıra kilitlenme riskini azaltır. Kilit zaman aşımında işlem geri alınır ve plan yenilenir.
3. Seçimde eski hak sona ermişse kaldırılır. Boş koltuk 10 dakika tutulur. Süre hesabında kilit bekleyişinden sonraki Clock.instant() kullanılır. @Scheduled görevi adayları bulur ve kilit altında kimlik ile bitişi yeniden kontrol eder.
4. BookingFacade.checkout tek @Transactional sınırıdır. Boş, yinelenen, farklı konserlere ait veya eksik seçimleri reddeder. Her koltuk için güncel rezervasyon kimliği, sahip, durum, bitiş ve konser açıklığı doğrulanır. Fiyat BigDecimal ile bilet başına kuruşa yuvarlanır ve toplanır.
5. Yerel simülatör toplam için bir kez çağrılır. Ret durumunda satış yapılmaz. Başarıdan hemen sonra zaman tekrar kontrol edilir. Süre dolmuşsa simülasyon sonucu geri alınır. Ödeme kaydı, tüm biletler ve SATILDI geçişleri birlikte kaydedilir. Hata tüm yazımları geri alır. Gerçek banka çağrıları bu işlem garantisine sahip olmaz.
6. PostgreSQL için önerilen ikinci koruma aşağıdadır. İptal geçmişi korunur. Aynı rezervasyondan tekrar bilet üretimi ayrıca UNIQUE(reservation_id) ile engellenir.

```sql
CREATE UNIQUE INDEX uq_active_ticket_seat
ON tickets (seat_id) WHERE status = 'ACTIVE';
```

7. Bilet iptalinde aynı kilit sırası ve sahiplik kontrolünden sonra bilet pasifleştirilir, koltuk boşaltılır. Geçmişi olan koltuk kapasite azaltılırken fiziksel silinmez, satış dışı bırakılır. Konser iptalinde konser durumu yeni satışı engeller.
8. ApplicationEventPublisher işlem içinde PurchaseCompleted veya TicketCancelled yayımlar. @TransactionalEventListener(AFTER_COMMIT) NotificationListener içinde REQUIRES_NEW ile bildirimi yazar. Dinleyiciye değişmez kimlikler iletilir.

## Desenlerin savunması

| Desen | Problem ve uygulama | Alternatif ve tercih gerekçesi |
|---|---|---|
| Factory Method | TicketCreator.issue ortak doğrulamadan sonra createTicket çağırır. VipCreator ve StandardCreator kendi kategorilerinin biletini üretir. | Tek switch daha kısa olur. Alt sınıflar kategori doğrulamasını satıştan ayırır. Yalnızca etiket farkı kalırsa ek sınıfların maliyeti savunmada belirtilmeli. |
| Builder | Concert.Builder ad, sanatçı, başlangıç, mekân ve kategori ayarlarını isimlendirir. build eksik değerleri reddeder. | Uzun kurucuda aynı tipteki fiyat ve kapasite değerleri karışabilir. |
| Adapter | CardAdapter kuruş ve sonuç kodu, WalletAdapter TL ve boolean kullanan iki yerel simülatörü PaymentPort altında birleştirir. | Sağlayıcıya göre koşulları ödeme akışına yaymak testi zorlaştırır. |
| Facade | BookingFacade seçim, bırakma, özet ve satın alma için tek giriş sağlar. | Controller içinde sıralama, doğrulamanın atlanması riskini artırır. |
| Strategy | Normal, Student ve EarlyBird uygun tutarı hesaplar. PricingService en küçüğünü seçer. | Zincirleme indirim iki kuralı yanlışlıkla birleştirebilir. |
| Observer | Satış ve iptal olaylarını NotificationListener dinler. | Doğrudan bildirim çağrısı geri alınan satışta yanlış mesaj oluşturabilir. |
| State | SeatState davranışı durumlara dağıtır. AvailableState tutar, ReservedState satar veya bırakır, SoldState yalnız geçerli iptalle açılır. Kalıcı durum kodu davranışa eşlenir. | Dağınık koşullar geçersiz geçişlere yol açabilir. |
| Repository | SeatRepository.lockOrdered kilitli sorguyu soyutlar. JpaSeatRepository uygular. | Serviste SQL kullanmak PostgreSQL ayrıntılarını iş akışına taşır. |

## İlkelerin kod incelemesinde aranacak kanıtları

- SRP ve yüksek uyum için PricingService yalnız fiyatla ilgilenir, tüm indirim kuralları aynı pakettedir.
- OCP için yeni fiyat stratejisi eklenirken checkout değişmemelidir. LSP için iki adaptör aynı ret ve başarı sözleşme testlerini geçmelidir.
- ISP için ödeme arayüzünde yalnız ödeme işlemi bulunur. DIP için facade somut adaptörü tanımaz, PaymentPort kurucuya enjekte edilir. Bu aynı zamanda düşük bağımlılığı destekler.
- DRY için tek sahiplik ve süre kontrolü kullanılır. KISS için tek yerel işlem yeterlidir. YAGNI gereği mesaj kuyruğu ve gerçek banka entegrasyonu eklenmez.

## Uygulama öncesi test planı

JUnit ile sabit saat, eşik indirimleri ve yasak durum geçişleri sınanır. Mockito ile bir geçersiz seçimde ödeme çağrısının sıfır, iki geçerli seçimde bir olduğu doğrulanır. PostgreSQL entegrasyon testinde iki ayrı işlem bir bariyerden birlikte başlar. A1 yarışında bir kazanan, aynı sepetin iki ödemesinde tek ödeme kaydı beklenir. İkinci bilet yazımına hata verilince ilk bilet ve ödeme de geri alınmalıdır. Ayrıca süresi geçen rezervasyonu yeniden alan kullanıcının hakkı eski zamanlayıcıyla silinmemelidir. Olay testleri gerçek commit ve rollback sonrası yapılır.
