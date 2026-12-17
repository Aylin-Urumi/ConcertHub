# ConcertHub

Konser bileti satış ve yönetim sistemi · Tasarım aşaması

1. [Gereksinimler ve kabul testleri](docs/01-gereksinimler.md)
2. [Mimari, desenler ve işlem kuralları](docs/02-tasarim.md)

| Diyagram | Savunmada cevapladığı soru | PlantUML |
|---|---|---|
| [Kullanım senaryoları](docs/uml/kullanim.svg) | Hangi aktör hangi işlemi yapar? | [Kaynak](docs/uml/kullanim.puml) |
| [Mimari](docs/uml/mimari.svg) | Ödeme sağlayıcısı değiştiğinde hangi katman etkilenir? | [Kaynak](docs/uml/mimari.puml) |
| [Alan sınıfları](docs/uml/sinif.svg) | Aynı koltuğun geçmişte birçok bileti olabilirken neden tek aktif bileti olabilir? | [Kaynak](docs/uml/sinif.puml) |
| [Satın alma sırası](docs/uml/satin-alma.svg) | İkinci koltuk geçersizse ilk koltuğa ne olur? | [Kaynak](docs/uml/satin-alma.puml) |

## Değerlendirme planı

| Ölçüt | Puan | Gösterilecek kanıt |
|---|---:|---|
| Problem ve gereksinimler | 5 | G01–G12 ve iki alıcının A1 yarışı |
| Mimari ve desenler | 45 | Tasarım kararları, alternatifler ve ileride ilgili sınıflar |
| Sınıf diyagramı | 10 | Alan modeli, çokluklar ve uygulama sonrası kodla karşılaştırma |
| Kullanım senaryoları | 5 | Aktörler, sistem sınırı ve zorunlu alt işlemler |
| Tasarım ilkeleri | 15 | Tasarım bölümündeki kontroller ve kod örnekleri |
| Çalışabilirlik | 5 | Çevrimdışı açılış, JUnit, Mockito ve PostgreSQL yarış testleri |
| Rapor | 5 | Gerçek uygulama ve tasarım arasındaki farkların açıklaması |
| Savunma | 10 | İki oturumlu demo, başarısız ödeme ve iptal sonrası yeniden satış |

## İlk geliştirme adımı

Java 21, Maven ve yerel PostgreSQL ortamını doğrula. Spring Boot temel projesinde veritabanı bağlantısını ve çevrimdışı test çalıştırmayı doğruladıktan sonra alan modeline geç. İlk kritik testte iki kullanıcı A1 için yarışmalı ve yalnız biri rezervasyon almalıdır.

[Ders sunumlarıyla tasarım kontrolü](docs/03-ders-eslestirmesi.md)
