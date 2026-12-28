import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

// Bir üyenin üyelik türünü, tarihlerini ve dondurma bilgisini tutar.
public class Uyelik {

    public static final String[] TURLER = {"Aylık", "3 Aylık", "6 Aylık", "Yıllık"};

    private String tur;
    private LocalDate baslangicTarihi;
    private LocalDate bitisTarihi;
    private boolean dondurulmus;
    private LocalDate dondurmaTarihi;

    // Tarih verilmezse üyelik bugün başlar.
    public Uyelik(String tur) {
        this(tur, LocalDate.now());
    }

    public Uyelik(String tur, LocalDate baslangicTarihi) {
        this.tur = tur;
        this.baslangicTarihi = baslangicTarihi;
        this.bitisTarihi = baslangicTarihi.plusMonths(aySayisi(tur));
        this.dondurulmus = false;
    }

    public static int aySayisi(String tur) {
        switch (tur) {
            case "Aylık":
                return 1;
            case "3 Aylık":
                return 3;
            case "6 Aylık":
                return 6;
            case "Yıllık":
                return 12;
            default:
                return 0;
        }
    }

    public String getTur() {
        return tur;
    }

    public LocalDate getBaslangicTarihi() {
        return baslangicTarihi;
    }

    public LocalDate getBitisTarihi() {
        return bitisTarihi;
    }

    public boolean isDondurulmus() {
        return dondurulmus;
    }

    public int getKalanGun() {
        LocalDate hesapTarihi = LocalDate.now();
        // Dondurulmuş üyelikte gün azalmasın diye dondurma tarihinden sayılır.
        if (dondurulmus) {
            hesapTarihi = dondurmaTarihi;
        }
        int kalan = (int) ChronoUnit.DAYS.between(hesapTarihi, bitisTarihi);
        if (kalan < 0) {
            return 0;
        }
        return kalan;
    }

    public boolean aktifMi() {
        return !dondurulmus && getKalanGun() > 0;
    }

    public String getDurum() {
        if (dondurulmus) {
            return "Donduruldu";
        }
        if (aktifMi()) {
            return "Aktif";
        }
        return "Süresi Doldu";
    }

    public boolean dondur() {
        if (!aktifMi()) {
            return false;
        }
        dondurulmus = true;
        dondurmaTarihi = LocalDate.now();
        return true;
    }

    public boolean devamEttir() {
        if (!dondurulmus) {
            return false;
        }
        // Dondurulan günler üyenin hakkından gitmesin diye bitişe eklenir.
        long dondurulanGun = ChronoUnit.DAYS.between(dondurmaTarihi, LocalDate.now());
        bitisTarihi = bitisTarihi.plusDays(dondurulanGun);
        dondurulmus = false;
        dondurmaTarihi = null;
        return true;
    }

    public boolean yenile(String yeniTur) {
        if (dondurulmus) {
            return false;
        }
        if (aktifMi()) {
            // Kalan günler kaybolmasın diye süre bitiş tarihinin üstüne eklenir.
            bitisTarihi = bitisTarihi.plusMonths(aySayisi(yeniTur));
        } else {
            baslangicTarihi = LocalDate.now();
            bitisTarihi = baslangicTarihi.plusMonths(aySayisi(yeniTur));
        }
        tur = yeniTur;
        return true;
    }
}
