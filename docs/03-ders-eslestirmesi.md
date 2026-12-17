# Ders sunumlarıyla tasarım kontrolü

Sayfalar PDF sırasına göredir. Aşağıdaki sorular geliştirme sırasında sınanacak.

## Mimari seçimi · 13–14. hafta

- **s. 8–10, 17 ve 30** E-ticaret için mikro hizmetler ve olay tabanlı mimari, küçük ve orta ölçek için katmanlı mimari öneriliyor. ConcertHub tek makinede çalışıyor. Çoklu koltuk ödemesini tek işlemde tutmak için dört mantıksal katman seçtik. İş mantığını uygulama akışı ve alan kuralları olarak ayırdık.
- **s. 11–12, 32–33** Tarayıcı istek gönderir. MVC denetleyicisi uygulama servisini çağırır, modeli Thymeleaf görünümüne iletir. Aynı makinede de istemci ve sunucu rolleri ayrıdır.
- **s. 23–24** Ödeme örneğindeki yayıncı ve abone ilişkisini bildirimlere uyguluyoruz. Spring AFTER_COMMIT bildirimin zamanını belirler. Tek başına asenkron çalışma garantisi vermez.

## Yedi GoF deseni

| Grup ve hafta | PDF sayfası | Karar ve kontrol sorusu |
|---|---|---|
| Yaratımsal, 8 | 15–22, 31 | Sunumdaki Factory amacını Factory Method ile uyguluyoruz. TicketCreator.issue içinden çağrılan createTicket yöntemini hangi alt sınıf gerçekleştiriyor? |
| Yaratımsal, 8 | 33–37 | Builder konseri adım adım yapılandırır. build eksik kategori fiyatını reddediyor mu? |
| Yapısal, 6–7 | 28–36 | Adapter ödeme birimi ve yanıt tipini çevirir. Aynı tutar iki simülatöre doğru aktarılıyor mu? |
| Yapısal, 6–7 | 53–55 | Facade işlem sırasını saklar. Controller tek checkout çağrısıyla satışı tamamlayabiliyor mu? |
| Davranışsal, 10–12 | 5–13, 105 | Strategy fiyat algoritmasını değiştirir. İki indirim uygunsa yalnız en avantajlısı seçiliyor mu? |
| Davranışsal, 10–12 | 43–52 | Observer satış olayına tepki verir. Geri alınan işlemde bildirim engelleniyor mu? |
| Davranışsal, 10–12 | 91–95, 105 | State koltuğun durumuna göre davranışını değiştirir. Satılan koltuk aynı hold çağrısını reddediyor mu? |

Repository ayrı bir veri erişim desenidir. State geçiş kurallarını uygular. İki işlemin aynı veriyi aynı anda değiştirmesini PostgreSQL kilidi ve benzersizlik kısıtı önler.
