# ConcertHub

Konser keşfi, numaralı koltuk rezervasyonu ve QR kodlu bilet yönetimi için yerel web uygulaması. ConcertHub’ın temel tasarım problemi, iki kişi aynı koltuğu aynı anda seçtiğinde yalnızca birine geçerli rezervasyon vermektir.

**Java 21** · **Spring Boot 3.5.9** · **PostgreSQL 17** · **Thymeleaf** · **Bootstrap 5.3.8**

[Kurulum](#kurulum) · [Ekran görüntüleri](#ekran-görüntüleri) · [Çift satışın önlenmesi](#çift-satışın-önlenmesi) · [Mimari](#mimari) · [Testler](#testler)

![Konser keşif ekranında öne çıkan etkinlik, arama filtreleri ve yaklaşan konserler](docs/screenshots/kesfet.png)

Ziyaretçiler konser ve sanatçı adına göre arama yapabilir, sonuçları mekân ve tarihe göre filtreleyebilir. Üyeler aynı konserden birden fazla koltuğu tek ödemeyle alabilir. Yöneticiler konserleri, fiyatları ve kapasiteyi yönetebilir, kategori bazında satışları takip edebilir.

> Örnek etkinlikler kurgusaldır. Kart ve cüzdan işlemleri yerel simülasyonla çalışır. Gerçek ödeme bilgisi gerekmez.

## Kurulum

### İlk çalıştırma

Komutlar macOS ve Homebrew içindir. Git kurulu olmalıdır. İlk derlemede Maven bağımlılıklarını indirmek için internet bağlantısı gerekir.

```bash
brew install openjdk@21 maven postgresql@17
git clone https://github.com/Aylin-Urumi/ConcertHub.git
cd ConcertHub
./setup-db.sh
./dev.sh package
./start.sh
```

Tarayıcıda [ConcertHub’ı aç](http://127.0.0.1:8080). İlk açılışta katalog boşsa altı örnek konser eklenir. **Kayıt ol** ile bir üye hesabı oluşturup koltuk seçebilirsin.

### Yönetici girişi

İlk `./start.sh` çalıştırmasında oluşturulan yönetici hesabı `admin@concerthub.local` adresini kullanır. Aşağıdaki komut yerel parolayı ekrana yazdırmadan macOS panosuna kopyalar.

```bash
tr -d '\r\n' < "$HOME/.config/concerthub/admin-password" | pbcopy
```

[Giriş yaptıktan](http://127.0.0.1:8080/login) sonra **Yönetim** bağlantısını aç. PostgreSQL verileri ve yerel parolalar `~/.config/concerthub/` altında saklanır. Bu dizini paylaşma veya Git’e ekleme.

### Sonraki çalıştırmalar

- Derlenmiş uygulamayı yeniden açmak için proje klasöründe `./start.sh` çalıştır. Betik gerekirse yerel PostgreSQL sunucusunu da başlatır.
- Kod değiştiğinde önce `./setup-db.sh`, ardından `./dev.sh -o package` ile çevrimdışı derleme yap. Yeni sürümü `./start.sh` ile başlat.
- Uygulamayı durdurmak için çalıştığı terminalde **Ctrl+C** kullan. 8080 portu doluysa ikinci bir örnek başlatmadan önce açık siteyi kontrol et.
- Projeye ait PostgreSQL örneği 55432 portunda çalışır. Ayrı olarak durdurmak için aşağıdaki komutu kullan.

```bash
"$(brew --prefix postgresql@17)/bin/pg_ctl" -D "$HOME/.config/concerthub/pg17" stop
```

## Ekran görüntüleri

Aşağıdaki akış ayrı bir demo veritabanında oluşturuldu. Görüntülerdeki QR kodlar yalnızca bu geçici örnekteki biletlere aittir.

### Koltuk seçimi

Her koltuğun kendi 10 dakikalık süresi vardır. Örnekte V3 ve S12 seçilmiş, V7 başka bir üyeye ayrılmış, S4 ve S5 satılmıştır.

![Nova konserinin salon planında VIP ve standart koltuklar, öğrenci seçeneği ve geri sayım](docs/screenshots/koltuklar.png)

### Ödeme ve dijital biletler

Öğrenci indirimi %20, konsere en az 30 gün kaldığında erken alım indirimi %10’dur. Her bilet için en avantajlı tek indirim uygulanır. Örnekte VIP bilet 1.360 ₺, standart bilet 765 ₺ tutar. **Toplam 2.125 ₺** tek işlemde ödenir.

<table>
<tr><th width="30%">Ödeme özeti</th><th>Biletlerim ve bildirimler</th></tr>
<tr>
<td valign="top"><img src="docs/screenshots/odeme.png" alt="Öğrenci ve erken alım indirimleriyle ödeme özeti"></td>
<td valign="top"><img src="docs/screenshots/biletler.png" alt="Aynı ödemeden üretilen iki ayrı QR bilet ve satın alma bildirimi"></td>
</tr>
</table>

Üye konser başlayana kadar kendi biletini iptal edebilir. İptal edilen biletin QR kodu geçersizleşir ve aynı ödemedeki diğer bilet geçerli kalır.

### Yönetim paneli

Yönetici konser ekleyebilir, düzenleyebilir ve iptal edebilir. Doluluk hesabına yalnızca aktif biletler girer. Rezerve koltuklar satış sayılmaz.

![Yönetim panelinde kategori bazında satış, kapasite, doluluk, gelir ve yeni konser formu](docs/screenshots/yonetim.png)

## Çift satışın önlenmesi

1. **Seçim.** [BookingFacade](src/main/java/com/concerthub/application/BookingFacade.java) konseri okuma kilidiyle alır. [JpaSeatRepository](src/main/java/com/concerthub/infrastructure/JpaSeatRepository.java) ilgili koltukları artan kimlik sırasıyla yazma kilidine alır. Kilit yalnızca işlem süresince tutulur.
2. **Süre.** On dakikalık hak rezervasyonun bitiş zamanıyla izlenir. Zamanlayıcı gecikse bile yeni bir seçim sırasında eski rezervasyonun süresi kontrol edilir.
3. **Ödeme.** Sunucu her seçimin kimliğini, sahibini, durumunu ve süresini doğrular. Ödeme, biletler ve koltuk güncellemeleri tek veritabanı işleminde kaydedilir. Bir seçim geçersizse sepetin tamamı reddedilir.
4. **Veritabanı güvencesi.** [PostgreSQL şemasındaki](src/main/resources/schema.sql) koşullu benzersiz indeksler aynı koltuk için en fazla bir aktif rezervasyona ve en fazla bir aktif bilete izin verir. İptal geçmişi korunur.

Koltuk planı seçim veya sayfa yenileme sırasında güncellenir. İki tarayıcıda aynı koltuk boş görünse bile son kararı sunucu verir.

## Mimari

Tek Spring Boot uygulaması dört mantıksal katmana ayrılır. Spring MVC tarayıcı isteklerini işler. Satış ve iptal bildirimleri başarılı işlemden sonra ayrı bir işlemde oluşturulur.

| Katman | Sorumluluk | Kod örneği |
| --- | --- | --- |
| Sunum | HTTP istekleri, Thymeleaf sayfaları ve QR çıktısı | [Web](src/main/java/com/concerthub/presentation/Web.java) |
| Uygulama | Rezervasyon, ödeme ve işlem sınırları | [BookingFacade](src/main/java/com/concerthub/application/BookingFacade.java) |
| Alan | Koltuk durumları, süre ve bilet kuralları | [Reservation](src/main/java/com/concerthub/domain/entity/Reservation.java) |
| Altyapı | JPA kilitleri, güvenlik, ödeme adaptörleri ve bildirimler | [NotificationListener](src/main/java/com/concerthub/infrastructure/NotificationListener.java) |

**Tasarım desenleri.** Builder konseri yapılandırır, Factory Method kategoriye uygun bileti üretir. State izin verilen koltuk geçişlerini, Strategy fiyat hesaplamasını yönetir. Facade satın alma adımlarını bir araya getirir. Adapter iki ödeme simülatörünü ortak arayüze bağlar. Observer satış ve iptal olaylarını dinler. Repository veri erişimini soyutlar.

[Kullanım senaryoları](docs/uml/kullanim.svg) · [Bileşenler](docs/uml/mimari.svg) · [Sınıflar](docs/uml/sinif.svg) · [Satın alma sırası](docs/uml/satin-alma.svg)

## Testler

PostgreSQL çalışırken tüm testleri veya yalnızca eşzamanlılık senaryolarını çalıştırabilirsin. İlk derlemeden sonra bu komutlar Maven’in yerel önbelleğini kullanır.

```bash
./dev.sh -o test
./dev.sh -o '-Dtest=BookingTest#race+simultaneousCheckout' test
```

[BookingTest](src/test/java/com/concerthub/BookingTest.java) iki ayrı isteği aynı anda başlatır. Rezervasyon yarışında tek hak sahibi, aynı sepetin iki kez ödenmesinde tek ödeme kaydı beklenir. Entegrasyon testleri yerel veritabanında kendi kayıtlarını oluşturur ve test sonunda temizler.

## Proje belgeleri

[Gereksinimler](docs/01-gereksinimler.md) · [Sistem tasarımı](docs/02-tasarim.md) · [Dersle eşleştirme](docs/03-ders-eslestirmesi.md) · [Demo rehberi](docs/04-demo.md)
