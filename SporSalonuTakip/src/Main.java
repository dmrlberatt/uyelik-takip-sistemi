import java.time.LocalDate;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SporSalonu salon = new SporSalonu("Spor Salonu");
        ornekUyeleriEkle(salon);

        SwingUtilities.invokeLater(() -> {
            AnaPencere anaPencere = new AnaPencere(salon);
            anaPencere.goster();
        });
    }

    // Kayıtlar dosyada tutulmadığı için program birkaç örnek üyeyle açılır.
    private static void ornekUyeleriEkle(SporSalonu salon) {
        LocalDate bugun = LocalDate.now();

        salon.uyeEkle(new Uye("Ahmet", "Yılmaz", "05001112233", new Uyelik("Yıllık", bugun.minusMonths(2))));
        salon.uyeEkle(new Uye("Işıl", "Çetin", "05002223344", new Uyelik("Aylık")));

        // Bitmesine birkaç gün kalan üyelik
        LocalDate ucAyOnce = bugun.minusMonths(3);
        salon.uyeEkle(new Uye("İrem", "Şahin", "05003334455", new Uyelik("3 Aylık", ucAyOnce.plusDays(5))));

        // Süresi dolmuş üyelik
        salon.uyeEkle(new Uye("Mehmet", "Öztürk", "05004445566", new Uyelik("Aylık", bugun.minusDays(45))));

        // Dondurulmuş üyelik
        Uyelik donmusUyelik = new Uyelik("6 Aylık", bugun.minusDays(40));
        donmusUyelik.dondur();
        salon.uyeEkle(new Uye("Zeynep", "Güneş", "05005556677", donmusUyelik));
    }
}
