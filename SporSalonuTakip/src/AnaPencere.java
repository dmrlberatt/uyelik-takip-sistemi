import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.UIManager;
import javax.swing.table.DefaultTableModel;

// Programın penceresi. Formdan alınan bilgileri kontrol edip SporSalonu nesnesine iletir.
public class AnaPencere {

    // STRICT olmazsa 31.02 gibi tarihler hata vermeden ayın son gününe çevrilir.
    private static final DateTimeFormatter TARIH_BICIMI =
            DateTimeFormatter.ofPattern("dd.MM.uuuu").withResolverStyle(ResolverStyle.STRICT);

    private SporSalonu salon;
    private String aramaMetni;

    private JFrame pencere;
    private JTextField adAlani;
    private JTextField soyadAlani;
    private JTextField telefonAlani;
    private JComboBox<String> turKutusu;
    private JTextField baslangicAlani;
    private JTextField aramaAlani;
    private JTable uyeTablosu;
    private DefaultTableModel uyeModeli;
    private DefaultTableModel girisModeli;
    private JLabel ozetEtiketi;

    public AnaPencere(SporSalonu salon) {
        this.salon = salon;
        this.aramaMetni = "";

        // Swing'in hazır pencerelerindeki düğmeler Türkçe görünsün.
        UIManager.put("OptionPane.yesButtonText", "Evet");
        UIManager.put("OptionPane.noButtonText", "Hayır");
        UIManager.put("OptionPane.okButtonText", "Tamam");

        JTabbedPane sekmeler = new JTabbedPane();
        sekmeler.addTab("Üyeler", uyelerSekmesiniOlustur());
        sekmeler.addTab("Giriş Kayıtları", girisSekmesiniOlustur());

        pencere = new JFrame(salon.getAd() + " - Üye ve Üyelik Takip Sistemi");
        pencere.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        pencere.add(sekmeler);
        pencere.setSize(1100, 650);
        pencere.setMinimumSize(new Dimension(900, 500));
        pencere.setLocationRelativeTo(null);

        formuTemizle();
        ekraniYenile();
    }

    public void goster() {
        pencere.setVisible(true);
    }

    // --- Ekranın oluşturulması ---

    private JPanel uyelerSekmesiniOlustur() {
        JPanel ustPanel = new JPanel(new BorderLayout(0, 10));
        ustPanel.add(formPaneliniOlustur(), BorderLayout.NORTH);
        ustPanel.add(butonPaneliniOlustur(), BorderLayout.CENTER);
        ustPanel.add(aramaPaneliniOlustur(), BorderLayout.SOUTH);

        ozetEtiketi = new JLabel();

        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(ustPanel, BorderLayout.NORTH);
        panel.add(new JScrollPane(uyeTablosunuOlustur()), BorderLayout.CENTER);
        panel.add(ozetEtiketi, BorderLayout.SOUTH);
        return panel;
    }

    private JPanel formPaneliniOlustur() {
        adAlani = new JTextField();
        soyadAlani = new JTextField();
        telefonAlani = new JTextField();
        turKutusu = new JComboBox<>(Uyelik.TURLER);
        baslangicAlani = new JTextField();

        // İlk satır etiketler, ikinci satır giriş alanları
        JPanel panel = new JPanel(new GridLayout(2, 5, 10, 4));
        panel.add(new JLabel("Ad"));
        panel.add(new JLabel("Soyad"));
        panel.add(new JLabel("Telefon (05XXXXXXXXX)"));
        panel.add(new JLabel("Üyelik Türü"));
        panel.add(new JLabel("Başlangıç (gg.aa.yyyy)"));
        panel.add(adAlani);
        panel.add(soyadAlani);
        panel.add(telefonAlani);
        panel.add(turKutusu);
        panel.add(baslangicAlani);
        return panel;
    }

    private JPanel butonPaneliniOlustur() {
        JButton ekleButonu = new JButton("Ekle");
        JButton guncelleButonu = new JButton("Güncelle");
        JButton silButonu = new JButton("Sil");
        JButton temizleButonu = new JButton("Temizle");
        JButton yenileButonu = new JButton("Üyeliği Yenile");
        JButton dondurButonu = new JButton("Dondur");
        JButton devamButonu = new JButton("Devam Ettir");
        JButton girisButonu = new JButton("Giriş Yap");

        ekleButonu.addActionListener(e -> uyeEkle());
        guncelleButonu.addActionListener(e -> uyeGuncelle());
        silButonu.addActionListener(e -> uyeSil());
        temizleButonu.addActionListener(e -> formuTemizle());
        yenileButonu.addActionListener(e -> uyeligiYenile());
        dondurButonu.addActionListener(e -> uyeligiDondur());
        devamButonu.addActionListener(e -> uyeligiDevamEttir());
        girisButonu.addActionListener(e -> girisYap());

        JPanel panel = new JPanel(new GridLayout(2, 4, 10, 6));
        panel.add(ekleButonu);
        panel.add(guncelleButonu);
        panel.add(silButonu);
        panel.add(temizleButonu);
        panel.add(yenileButonu);
        panel.add(dondurButonu);
        panel.add(devamButonu);
        panel.add(girisButonu);
        return panel;
    }

    private JPanel aramaPaneliniOlustur() {
        aramaAlani = new JTextField(25);
        JButton araButonu = new JButton("Ara");
        JButton tumuButonu = new JButton("Tümünü Göster");

        aramaAlani.addActionListener(e -> ara());
        araButonu.addActionListener(e -> ara());
        tumuButonu.addActionListener(e -> tumunuGoster());

        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        panel.add(new JLabel("Ad, telefon veya üye no:"));
        panel.add(aramaAlani);
        panel.add(araButonu);
        panel.add(tumuButonu);
        return panel;
    }

    private JTable uyeTablosunuOlustur() {
        String[] sutunlar = {"Üye No", "Ad", "Soyad", "Telefon", "Üyelik Türü",
            "Başlangıç", "Bitiş", "Kalan Gün", "Durum"};
        uyeModeli = new DefaultTableModel(sutunlar, 0);
        uyeTablosu = new JTable(uyeModeli);
        uyeTablosu.setDefaultEditor(Object.class, null);
        uyeTablosu.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        uyeTablosu.setRowHeight(24);
        uyeTablosu.getSelectionModel().addListSelectionListener(e -> seciliUyeyiFormaDoldur());
        return uyeTablosu;
    }

    private JPanel girisSekmesiniOlustur() {
        String[] sutunlar = {"Üye No", "Ad Soyad", "Giriş Zamanı"};
        girisModeli = new DefaultTableModel(sutunlar, 0);
        JTable girisTablosu = new JTable(girisModeli);
        girisTablosu.setDefaultEditor(Object.class, null);
        girisTablosu.setRowHeight(24);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        panel.add(new JScrollPane(girisTablosu), BorderLayout.CENTER);
        return panel;
    }

    // --- Buton işlemleri ---

    private void uyeEkle() {
        // Yeni üyenin numarası henüz yok, 0 hiçbir üyeyle eşleşmez.
        if (!kisiBilgileriGecerliMi(0)) {
            return;
        }
        LocalDate baslangic = baslangicTarihiniOku();
        if (baslangic == null) {
            return;
        }
        Uyelik uyelik = new Uyelik(seciliTur(), baslangic);
        Uye uye = new Uye(metinAl(adAlani), metinAl(soyadAlani), metinAl(telefonAlani), uyelik);
        salon.uyeEkle(uye);
        formuTemizle();
        // Arama açık kalırsa yeni üye tabloda görünmeyebilir.
        tumunuGoster();
        bilgiVer(uye.getAdSoyad() + " eklendi. Üye no: " + uye.getUyeNo());
    }

    private void uyeGuncelle() {
        Uye uye = seciliUyeyiAl();
        if (uye == null || !kisiBilgileriGecerliMi(uye.getUyeNo())) {
            return;
        }
        uye.setAd(metinAl(adAlani));
        uye.setSoyad(metinAl(soyadAlani));
        uye.setTelefon(metinAl(telefonAlani));
        tumunuGoster();
        bilgiVer("Üye bilgileri güncellendi.");
    }

    private void uyeSil() {
        Uye uye = seciliUyeyiAl();
        if (uye == null) {
            return;
        }
        if (onayAl(uye.getAdSoyad() + " silinsin mi?") && salon.uyeSil(uye.getUyeNo())) {
            formuTemizle();
            ekraniYenile();
        }
    }

    private void uyeligiYenile() {
        Uye uye = seciliUyeyiAl();
        if (uye == null) {
            return;
        }
        if (uye.getUyelik().isDondurulmus()) {
            uyar("Dondurulmuş üyelik yenilenemez. Önce üyeliği devam ettirin.");
            return;
        }
        String tur = seciliTur();
        if (onayAl(uye.getAdSoyad() + " için üyelik \"" + tur + "\" olarak yenilensin mi?")) {
            uye.getUyelik().yenile(tur);
            ekraniYenile();
            bilgiVer("Üyelik yenilendi. Yeni bitiş tarihi: "
                    + uye.getUyelik().getBitisTarihi().format(TARIH_BICIMI));
        }
    }

    private void uyeligiDondur() {
        Uye uye = seciliUyeyiAl();
        if (uye == null) {
            return;
        }
        if (uye.getUyelik().dondur()) {
            ekraniYenile();
            bilgiVer("Üyelik donduruldu. Kalan gün: " + uye.getUyelik().getKalanGun());
        } else {
            uyar("Yalnızca aktif üyelik dondurulabilir. Durum: " + uye.getUyelik().getDurum());
        }
    }

    private void uyeligiDevamEttir() {
        Uye uye = seciliUyeyiAl();
        if (uye == null) {
            return;
        }
        if (uye.getUyelik().devamEttir()) {
            ekraniYenile();
            bilgiVer("Üyelik devam ediyor. Bitiş tarihi: "
                    + uye.getUyelik().getBitisTarihi().format(TARIH_BICIMI));
        } else {
            uyar("Bu üyelik dondurulmuş değil.");
        }
    }

    private void girisYap() {
        Uye uye = seciliUyeyiAl();
        if (uye == null) {
            return;
        }
        Uyelik uyelik = uye.getUyelik();
        if (salon.girisYap(uye)) {
            ekraniYenile();
            bilgiVer(uye.getAdSoyad() + " giriş yaptı. Kalan gün: " + uyelik.getKalanGun());
        } else if (uyelik.isDondurulmus()) {
            uyar("Giriş yapılamaz: üyelik dondurulmuş.");
        } else {
            uyar("Giriş yapılamaz: üyeliğin süresi " + uyelik.getBitisTarihi().format(TARIH_BICIMI)
                    + " tarihinde doldu.");
        }
    }

    private void ara() {
        aramaMetni = metinAl(aramaAlani);
        ekraniYenile();
    }

    private void tumunuGoster() {
        aramaAlani.setText("");
        ara();
    }

    // --- Form ---

    private void formuTemizle() {
        uyeTablosu.clearSelection();
        adAlani.setText("");
        soyadAlani.setText("");
        telefonAlani.setText("");
        turKutusu.setSelectedIndex(0);
        baslangicAlani.setText(LocalDate.now().format(TARIH_BICIMI));
    }

    private void seciliUyeyiFormaDoldur() {
        Uye uye = salon.uyeBul(seciliUyeNo());
        if (uye == null) {
            return;
        }
        adAlani.setText(uye.getAd());
        soyadAlani.setText(uye.getSoyad());
        telefonAlani.setText(uye.getTelefon());
        turKutusu.setSelectedItem(uye.getUyelik().getTur());
        baslangicAlani.setText(uye.getUyelik().getBaslangicTarihi().format(TARIH_BICIMI));
    }

    private boolean kisiBilgileriGecerliMi(int haricUyeNo) {
        String ad = metinAl(adAlani);
        String soyad = metinAl(soyadAlani);
        String telefon = metinAl(telefonAlani);

        if (ad.isEmpty() || soyad.isEmpty()) {
            uyar("Ad ve soyad boş bırakılamaz.");
            return false;
        }
        if (rakamVarMi(ad) || rakamVarMi(soyad)) {
            uyar("Ad ve soyad rakam içeremez.");
            return false;
        }
        // 05 ve ardından 9 rakam
        if (!telefon.matches("05[0-9]{9}")) {
            uyar("Telefon 05 ile başlamalı ve 11 rakam olmalı.");
            return false;
        }
        if (salon.telefonKayitliMi(telefon, haricUyeNo)) {
            uyar("Bu telefon numarası başka bir üyede kayıtlı.");
            return false;
        }
        return true;
    }

    private boolean rakamVarMi(String metin) {
        for (int i = 0; i < metin.length(); i++) {
            if (Character.isDigit(metin.charAt(i))) {
                return true;
            }
        }
        return false;
    }

    // Tarih hatalıysa uyarı gösterip null döndürür.
    private LocalDate baslangicTarihiniOku() {
        LocalDate tarih;
        try {
            tarih = LocalDate.parse(metinAl(baslangicAlani), TARIH_BICIMI);
        } catch (DateTimeParseException hata) {
            uyar("Geçerli bir tarih girin. Örnek: 05.03.2026");
            return null;
        }
        if (tarih.isAfter(LocalDate.now())) {
            uyar("Başlangıç tarihi gelecekte olamaz.");
            return null;
        }
        return tarih;
    }

    private String metinAl(JTextField alan) {
        return alan.getText().trim();
    }

    private String seciliTur() {
        return (String) turKutusu.getSelectedItem();
    }

    // --- Tablolar ---

    private void ekraniYenile() {
        uyeTablosunuDoldur();
        girisTablosunuDoldur();
        ozetEtiketi.setText("Toplam üye: " + salon.getUyeler().size()
                + "   |   Aktif üye: " + salon.getAktifUyeSayisi()
                + "   |   Bugünkü giriş: " + salon.getBugunkuGirisSayisi());
    }

    private void uyeTablosunuDoldur() {
        // Satırlar silinince seçim de kaybolur, bu yüzden numara önceden alınır.
        int seciliNo = seciliUyeNo();
        uyeModeli.setRowCount(0);
        for (Uye uye : salon.uyeAra(aramaMetni)) {
            Uyelik uyelik = uye.getUyelik();
            Object[] satir = {uye.getUyeNo(), uye.getAd(), uye.getSoyad(), uye.getTelefon(), uyelik.getTur(),
                uyelik.getBaslangicTarihi().format(TARIH_BICIMI), uyelik.getBitisTarihi().format(TARIH_BICIMI),
                uyelik.getKalanGun(), uyelik.getDurum()};
            uyeModeli.addRow(satir);
        }
        if (seciliNo != 0) {
            uyeyiSec(seciliNo);
        }
    }

    // Son giriş en üstte görünsün diye liste sondan başa okunur.
    private void girisTablosunuDoldur() {
        girisModeli.setRowCount(0);
        ArrayList<GirisKaydi> kayitlar = salon.getGirisKayitlari();
        for (int i = kayitlar.size() - 1; i >= 0; i--) {
            GirisKaydi kayit = kayitlar.get(i);
            Object[] satir = {kayit.getUye().getUyeNo(), kayit.getUye().getAdSoyad(), kayit.getZamanMetni()};
            girisModeli.addRow(satir);
        }
    }

    private void uyeyiSec(int uyeNo) {
        for (int i = 0; i < uyeModeli.getRowCount(); i++) {
            if ((int) uyeModeli.getValueAt(i, 0) == uyeNo) {
                uyeTablosu.setRowSelectionInterval(i, i);
                return;
            }
        }
        // Üye arama sonucunda yoksa bilgileri formda kalmasın.
        formuTemizle();
    }

    // Seçim yoksa 0 döner.
    private int seciliUyeNo() {
        int satir = uyeTablosu.getSelectedRow();
        if (satir == -1) {
            return 0;
        }
        return (int) uyeModeli.getValueAt(satir, 0);
    }

    private Uye seciliUyeyiAl() {
        Uye uye = salon.uyeBul(seciliUyeNo());
        if (uye == null) {
            uyar("Önce tablodan bir üye seçin.");
        }
        return uye;
    }

    // --- Mesaj pencereleri ---

    private void uyar(String mesaj) {
        JOptionPane.showMessageDialog(pencere, mesaj, "Uyarı", JOptionPane.WARNING_MESSAGE);
    }

    private void bilgiVer(String mesaj) {
        JOptionPane.showMessageDialog(pencere, mesaj, "Bilgi", JOptionPane.INFORMATION_MESSAGE);
    }

    private boolean onayAl(String soru) {
        int cevap = JOptionPane.showConfirmDialog(pencere, soru, "Onay", JOptionPane.YES_NO_OPTION);
        return cevap == JOptionPane.YES_OPTION;
    }
}
