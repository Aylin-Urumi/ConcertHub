# ConcertHub | Gereksinim analizi

## Amaç ve başarı ölçütü

İki kişi aynı anda aynı konserin A1 koltuğunu boş görebilir. Ekranı önce açmak hak kazandırmaz. Sunucu aynı konser ve koltuk için en fazla bir geçerli rezervasyona ve en fazla bir aktif bilete izin verir. Aktif bilet varken rezervasyon yapılamaz. Aynı salondaki başka bir konserin A1 koltuğu bağımsızdır.

Sistem tek bilgisayarda localhost üzerinde çalışır. Bağımlılıklar önceden indirilir. PostgreSQL, Bootstrap, JavaScript, görseller ve QR üretimi çevrimdışı çalışmalıdır. Gerçek ödeme, ek hizmetler ve internete dağıtım kapsam dışıdır.

## Aktörler ve kabul testleri

| Kimlik | Kullanım | Doğrulanacak sonuç |
|---|---|---|
| G01 | Ziyaretçi kayıt olur ve oturum açar | Aynı e-posta tekrar kaydedilemez. Parola tek yönlü özetlenir. Kayıt formuyla yönetici olunamaz. |
| G02 | Ziyaretçi veya üye konser arar | Sanatçı veya konser adı ile arama ve tarih, mekân filtreleri birlikte işler. İptal edilmiş konser satışa sunulmaz. |
| G03 | Üye salonu açar | Koltuk kodu, VIP veya standart sınıfı, fiyatı ve durumu görünür. Boş yeşil, rezerve kehribar, satılmış gri olur. Metin ve klavye desteği renk bağımlılığını önler. |
| G04 | İki üye aynı koltuğu seçer | Tek rezervasyon oluşur. Diğer kullanıcı açıklama ve güncel planı görür. Sayfa yenileme 10 dakikayı uzatmaz. |
| G05 | Üye vazgeçer veya süre dolar | Sahibi bırakınca veya süre dolunca koltuk alınabilir. Başkası bırakamaz. Eski ödeme isteği yeni rezervasyonu kullanamaz. |
| G06 | Üye ödeme özetini açar | Kategoriye ait temel tutar, normal, öğrenci veya erken rezervasyon kuralı, indirim ve toplam sunucuda hesaplanır. Tarayıcıdan değiştirilen tutar kabul edilmez. |
| G07 | Üye simülasyonla ödeme yapar | Başarıda koltuk başına tek aktif QR bilet oluşur. Ret halinde bilet ve başarı bildirimi yoktur. Kalan süre içinde tekrar denenebilir. |
| G08 | Üye biletlerini açar ve iptal eder | Yalnız sahibi geçerli koşullarda iptal eder. QR geçersizleşir. Gelecekteki aktif konserde koltuk yeniden satılabilir. |
| G09 | Üye bildirimlerini okur | Satın alma ve iptal kaydedilince ilgili kullanıcıya uygulama içi bildirim gelir. Geri alınan işlem bildirim üretmez. |
| G10 | Yönetici konser ekler veya düzenler | Ad, sanatçı, mekân, tarih, kategori fiyatları ve kapasite doğrulanır. Çakışan koltuk kodu ve dolu koltuğu kaldıran küçültme reddedilir. Üye doğrudan istekle de yönetemez. |
| G11 | Yönetici konseri iptal eder | Satış kapanır, rezervasyonlar bırakılır, aktif biletler geçersizleşir, bilet sahiplerine bildirim gider. Tekrar iptal yan etki üretmez. |
| G12 | Yönetici istatistikleri inceler | Konser ve kategori bazında aktif bilet sayısı, doluluk ve aktif biletlerin ödenmiş tutar toplamı gösterilir. İptaller ve bekleyen rezervasyonlar hariç tutulur. |

## Kritik sınırlar

- Süre başlangıcı sunucuda rezervasyonun oluşturulduğu andır. Bitiş anına eşit zamanda hak sona erer. Sayaç bilgilendirir. Zamanlayıcı gecikse bile sonraki istek güncel durumu hesaplar.
- Sunucu kullanıcıyı oturumdan alır. Her değiştirme isteğinde yetki ve CSRF kontrolü yapılır. QR içinde kişisel veri yerine tahmin edilemez bilet anahtarı bulunur.
- Önerilen fiyat politikası rezervasyon anındaki kategori fiyatını ve erken alım uygunluğunu korur. Sonraki yönetici değişiklikleri yeni rezervasyonlara uygulanır. Tutarlar TL ve iki ondalık basamakla gösterilir.
- Önerilen satış sınırı konser başlangıcıdır. İptal edilen konserin boş koltukları da satışa kapalıdır.

## Aşama kontrolü

G01–G12 manuel kabul senaryolarıdır. Gerçek test sonuçları geliştirmede kaydedilecek. Özellikle G04 için iki bağımsız oturum, G05 için sınır saati, G07 için çift tıklama ve G11 için eşzamanlı ödeme kullanılacak.

## Kesinleşen kurallar ve örnekler

- G04 ve G07 için aynı konserden birden fazla koltuk tek ödemeye girer. Her seçim kendi 10 dakikasını başlatır. Ödeme ekranında en erken bitiş gösterilir. Bir seçim bile geçersizse hiçbir bilet kesilmez, hâlâ geçerli seçimler kendi süreleri boyunca korunur. Başarıda her koltuğa ayrı QR üretilir.
- G06 için öğrenci beyanı %20, konsere en az 30 gün varsa erken alım %10 indirim sağlar. İkisi birlikte geçerliyse yalnızca %20 uygulanır. Öneri olarak beyan her yolcu için ayrı alınır. Tam 30 gün kala 1.000 TL VIP öğrenci ve 500 TL standart normal bilet birlikte 800 + 450 = 1.250 TL tutar. Eşiğin bir saniye altında toplam 1.300 TL olur.
- G08 için kullanıcı konser başlayana kadar kendi biletini iptal edebilir. Tam başlangıç anında istek reddedilir. Tek biletin iptali aynı ödemedeki diğer biletleri etkilemez.
