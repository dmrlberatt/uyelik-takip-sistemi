// Spor salonuna kayıtlı bir kişiyi temsil eder. Her üyenin bir üyeliği vardır.
public class Uye {

    // Bütün üyeler için ortaktır, son verilen numarayı tutar.
    private static int sonUyeNo = 1000;

    private int uyeNo;
    private String ad;
    private String soyad;
    private String telefon;
    private Uyelik uyelik;

    public Uye(String ad, String soyad, String telefon, Uyelik uyelik) {
        sonUyeNo++;
        this.uyeNo = sonUyeNo;
        this.ad = ad;
        this.soyad = soyad;
        this.telefon = telefon;
        this.uyelik = uyelik;
    }

    // Numara sonradan değişmemeli, bu yüzden setUyeNo metodu yok.
    public int getUyeNo() {
        return uyeNo;
    }

    public String getAd() {
        return ad;
    }

    public void setAd(String ad) {
        this.ad = ad;
    }

    public String getSoyad() {
        return soyad;
    }

    public void setSoyad(String soyad) {
        this.soyad = soyad;
    }

    public String getTelefon() {
        return telefon;
    }

    public void setTelefon(String telefon) {
        this.telefon = telefon;
    }

    public Uyelik getUyelik() {
        return uyelik;
    }

    public String getAdSoyad() {
        return ad + " " + soyad;
    }
}
