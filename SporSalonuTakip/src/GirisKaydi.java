import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// Bir üyenin salona yaptığı tek bir girişi tutar.
public class GirisKaydi {

    private static final DateTimeFormatter ZAMAN_BICIMI = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private Uye uye;
    private LocalDateTime zaman;

    public GirisKaydi(Uye uye) {
        this.uye = uye;
        this.zaman = LocalDateTime.now();
    }

    public Uye getUye() {
        return uye;
    }

    public LocalDateTime getZaman() {
        return zaman;
    }

    public String getZamanMetni() {
        return zaman.format(ZAMAN_BICIMI);
    }
}
