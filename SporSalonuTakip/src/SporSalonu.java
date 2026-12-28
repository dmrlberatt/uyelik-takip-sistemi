import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Locale;

// Üye listesini ve giriş kayıtlarını yönetir. Arayüzle ilgili kod içermez.
public class SporSalonu {

    // I-ı ve İ-i harfleri aramada doğru eşleşsin diye Türkçe kuralları kullanılır.
    private static final Locale TURKCE = Locale.forLanguageTag("tr");

    private String ad;
    private ArrayList<Uye> uyeler;
    private ArrayList<GirisKaydi> girisKayitlari;

    public SporSalonu(String ad) {
        this.ad = ad;
        this.uyeler = new ArrayList<>();
        this.girisKayitlari = new ArrayList<>();
    }

    public String getAd() {
        return ad;
    }

    public ArrayList<Uye> getUyeler() {
        return uyeler;
    }

    public ArrayList<GirisKaydi> getGirisKayitlari() {
        return girisKayitlari;
    }

    public void uyeEkle(Uye uye) {
        uyeler.add(uye);
    }

    // Üye silinse de önceki giriş kayıtları listede kalır.
    public boolean uyeSil(int uyeNo) {
        Uye uye = uyeBul(uyeNo);
        if (uye == null) {
            return false;
        }
        uyeler.remove(uye);
        return true;
    }

    public Uye uyeBul(int uyeNo) {
        for (Uye uye : uyeler) {
            if (uye.getUyeNo() == uyeNo) {
                return uye;
            }
        }
        return null;
    }

    // Metin boşsa bütün üyeler döner.
    public ArrayList<Uye> uyeAra(String metin) {
        ArrayList<Uye> sonuc = new ArrayList<>();
        String aranan = metin.trim().toLowerCase(TURKCE);
        for (Uye uye : uyeler) {
            String adSoyad = uye.getAdSoyad().toLowerCase(TURKCE);
            String no = String.valueOf(uye.getUyeNo());
            if (adSoyad.contains(aranan) || uye.getTelefon().contains(aranan) || no.equals(aranan)) {
                sonuc.add(uye);
            }
        }
        return sonuc;
    }

    // Güncellemede üyenin kendi numarası hataya yol açmasın diye haricUyeNo atlanır.
    public boolean telefonKayitliMi(String telefon, int haricUyeNo) {
        for (Uye uye : uyeler) {
            if (uye.getUyeNo() != haricUyeNo && uye.getTelefon().equals(telefon)) {
                return true;
            }
        }
        return false;
    }

    public boolean girisYap(Uye uye) {
        if (!uye.getUyelik().aktifMi()) {
            return false;
        }
        girisKayitlari.add(new GirisKaydi(uye));
        return true;
    }

    public int getAktifUyeSayisi() {
        int sayac = 0;
        for (Uye uye : uyeler) {
            if (uye.getUyelik().aktifMi()) {
                sayac++;
            }
        }
        return sayac;
    }

    public int getBugunkuGirisSayisi() {
        int sayac = 0;
        LocalDate bugun = LocalDate.now();
        for (GirisKaydi kayit : girisKayitlari) {
            if (kayit.getZaman().toLocalDate().equals(bugun)) {
                sayac++;
            }
        }
        return sayac;
    }
}
