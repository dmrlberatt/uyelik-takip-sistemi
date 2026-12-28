# Spor Salonu Üye ve Üyelik Takip Sistemi

Programla üye eklenip güncellenebilir, silinebilir ve aranabilir. Üyelikler yenilenebilir, dondurulabilir ve devam ettirilebilir. Tabloda her üyenin kalan günü ve üyelik durumu görünür. Aktif üyelerin salona girişleri ayrı bir sekmede listelenir.

Kayıtlar bellekte tutulur. Program kapanınca silinir ve her açılışta örnek üyeler yeniden yüklenir.

## Sınıflar

- `Uyelik`: üyelik türü, tarihler, kalan gün ve dondurma
- `Uye`: üyenin kişisel bilgileri ve üyeliği
- `GirisKaydi`: bir üyenin salona giriş zamanı
- `SporSalonu`: üye listesi ve giriş kayıtları
- `AnaPencere`: Swing arayüzü
- `Main`: programın başlangıcı ve örnek üyeler

## Çalıştırma
Proje klasöründe terminali açarak:

```
javac -encoding UTF-8 -d out src/*.java
java -cp out Main
```

