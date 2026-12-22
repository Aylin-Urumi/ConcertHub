# ConcertHub

Yerel konser keşfi, numaralı koltuk rezervasyonu ve simüle bilet satışı. Örnek konserler kurgusaldır. Gerçek ödeme yapılmaz.

## macOS üzerinde çalıştırma

Homebrew ile openjdk@21, postgresql@17 ve maven kurulu olmalıdır. Proje klasöründe çalıştırın.

```sh
./setup-db.sh
./dev.sh package
./start.sh
```

İlk derlemede Maven paketleri indirilir. Sonraki derlemelerde `./dev.sh -o package` kullanılabilir. [Yerel site](http://127.0.0.1:8080) yalnız bu makineden erişilebilir. Uygulama Ctrl+C ile durur. JAR zaten derlenmişse yeniden başlatmak için ./start.sh yeterlidir.

- Yönetici e-postası admin@concerthub.local. İlk açılışta yerel parola üretilir. Mac terminalinde `pbcopy < ~/.config/concerthub/admin-password` ile kopyalayıp giriş alanına yapıştırın. Yönetim bağlantısı yalnızca yöneticiye görünür.
- PostgreSQL 17, 55432 portunda çalışır. Yerel parola ve veri dizini ~/.config/concerthub içinde kalır. Bu dizini paylaşmayın. Veritabanını durdurmak için `"$(brew --prefix postgresql@17)/bin/pg_ctl" -D "$HOME/.config/concerthub/pg17" stop` çalıştırın.
- schema.sql boş tablolar ve benzersiz indeksler oluşturur. Hibernate şemayı doğrular. Boş konser kataloğuna altı örnek etkinlik eklenir. Testler aynı yerel veritabanında kendi deneme kayıtlarını oluşturur ve temizler.
- İş kuralları için [gereksinimler](docs/01-gereksinimler.md), [tasarım](docs/02-tasarim.md), [ders notları](docs/03-ders-eslestirmesi.md) ve [demo rehberi](docs/04-demo.md) okunabilir.

## Diyagramlar

[Kullanım](docs/uml/kullanim.svg) · [Mimari](docs/uml/mimari.svg) · [Sınıflar](docs/uml/sinif.svg) · [Satın alma](docs/uml/satin-alma.svg)
