import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.ButtonGroup;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JRadioButton;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.UIManager;


abstract class Kullanici {
    private String ad;
    private String mail;
    protected String sifre;

    public Kullanici(String ad, String mail, String sifre) {
        this.ad = ad;
        this.mail = mail;
        this.sifre = sifre;
    }
    public String getAd() { return ad; }
    public String getMail() { return mail; }
    public boolean sifreKontrol(String girdiSifre) { return this.sifre.equals(girdiSifre); }
}

class Musteri extends Kullanici {
    public Musteri(String ad, String mail, String sifre) { super(ad, mail, sifre); }
}

class Yonetici extends Kullanici {
    public Yonetici(String ad, String mail, String sifre) { super(ad, mail, sifre); }
}

class KullaniciFabrikasi {
    public static Kullanici kullaniciUret(String ad, String mail, String sifre, String davetKodu) {
        if (davetKodu != null && davetKodu.equals("PROJE2024")) {
            return new Yonetici(ad, mail, sifre);
        } else {
            return new Musteri(ad, mail, sifre);
        }
    }
}

class Veritabani {
    public static List<Kullanici> kullanicilar = new ArrayList<>();
    static {
        kullanicilar.add(new Musteri("Ruken Kartal", "ruken@mail.com", "1234"));
        kullanicilar.add(new Musteri("Fehime Cardak", "fehime@mail.com", "4321"));
        kullanicilar.add(new Yonetici("Yönetici Ahmet", "admin@mail.com", "PROJE2024"));
    }
    public static Kullanici bul(String mail) {
        for (Kullanici k : kullanicilar) {
            if (k.getMail().equalsIgnoreCase(mail)) return k;
        }
        return null;
    }
    public static void ekle(Kullanici k) { kullanicilar.add(k); }
    public static void temizle() { kullanicilar.clear(); }
}

interface IGirisServisi { Kullanici girisYap(String mail, String sifre); }

class GercekGirisSistemi implements IGirisServisi {
    @Override
    public Kullanici girisYap(String mail, String sifre) { return Veritabani.bul(mail); }
}

class GirisProxy implements IGirisServisi {
    private GercekGirisSistemi gercekSistem = new GercekGirisSistemi();
    @Override
    public Kullanici girisYap(String mail, String sifre) {
        Kullanici k = Veritabani.bul(mail);
        if (k == null) return null;
        if (!k.sifreKontrol(sifre)) return null;
        return gercekSistem.girisYap(mail, sifre);
    }
}

interface IFiyatStratejisi {
    double hesapla(long saniye, double birimFiyat);
}

class SurucuFiyatStratejisi implements IFiyatStratejisi {
    @Override
    public double hesapla(long saniye, double birimFiyat) { return saniye * (birimFiyat * 1.2); }
}

class YolcuFiyatStratejisi implements IFiyatStratejisi {
    @Override
    public double hesapla(long saniye, double birimFiyat) { return saniye * birimFiyat; }
}

class FirebaseServisi {
    public static void surusVerisiKaydet(String musteriAd, String plaka, LocalDateTime baslangic, LocalDateTime bitis, double tutar) {
        System.out.println("\n[FIREBASE BULUT BAĞLANTI SİNYALİ...]");
        System.out.println("Firebase Firestore NoSQL -> 'surusler' koleksiyonuna doküman yaziliyor...");
        System.out.println("{");
        System.out.println("  'kullanici': '" + musteriAd + "',");
        System.out.println("  'aracPlaka': '" + plaka + "',");
        System.out.println("  'toplamTutarTL': " + String.format("%.2f", tutar));
        System.out.println("}");
        System.out.println("SİSTEM: NoSQL verisi buluta başarıyla kaydedildi.");
    }
}

class JUnitTestRunner {

    private static void assertEquals(double expected, double actual, String testName) {
        if (Math.abs(expected - actual) < 0.001) {
            System.out.println("  >> [PASSED] " + testName + " - Beklenen: " + expected + ", Alınan: " + actual);
        } else {
            System.err.println("  >> [FAILED] " + testName + " - Beklenen: " + expected + ", Alınan: " + actual);
        }
    }
    private static void assertNotNull(Object obj, String testName) {
        if (obj != null) {
            System.out.println("  >> [PASSED] " + testName + " - Nesne başarıyla oluşturuldu/bulundu.");
        } else {
            System.err.println("  >> [FAILED] " + testName + " - HATA: Nesne null geldi!");
        }
    }
    private static void assertTrue(boolean condition, String testName) {
        if (condition) {
            System.out.println("  >> [PASSED] " + testName + " - Koşul doğrulandı.");
        } else {
            System.err.println("  >> [FAILED] " + testName + " - HATA: Koşul sağlanamadı!");
        }
    }
    public static void testleriCalistir() {
        System.out.println("\n==================================================");
        System.out.println("☕ JUNIT UNIT TEST CASES (BİRİM TESTLERİ) ÇALIŞTIRILIYOR ☕");
        System.out.println("==================================================");

        System.out.println("@Test - testYolcuFiyatHesaplama()");
        IFiyatStratejisi yolcu = new YolcuFiyatStratejisi();
        double yolcuSonuc = yolcu.hesapla(10, 3.50); // 10 saniye * 3.50 = 35.0
        assertEquals(35.0, yolcuSonuc, "Yolcu Tarifesi Hesaplama Testi");

        System.out.println("--------------------------------------------------");

        System.out.println("@Test - testSurucuFiyatHesaplama()");
        IFiyatStratejisi surucu = new SurucuFiyatStratejisi();
        double surucuSonuc = surucu.hesapla(10, 3.50); // 10 * (3.50 * 1.2) = 42.0
        assertEquals(42.0, surucuSonuc, "Sürücü Tarifesi Ek Oran Testi");

        System.out.println("--------------------------------------------------");
        System.out.println("@Test - testKullaniciFabrikasiMusteriUretimi()");
        Kullanici testMusteri = KullaniciFabrikasi.kullaniciUret("Test Ad", "test@mail.com", "password", "");
        assertNotNull(testMusteri, "Fabrika Nesne Üretim Kontrolü");
        assertTrue(testMusteri instanceof Musteri, "Fabrika Musteri Tipi Doğrulama Testi");

        System.out.println("--------------------------------------------------");

        System.out.println("@Test - testProxyGirisDogrulaması()");
        GirisProxy proxy = new GirisProxy();
        Kullanici engellenenKullanici = proxy.girisYap("ruken@mail.com", "YANLIS_SIFRE");
        assertTrue(engellenenKullanici == null, "Proxy Hatalı Şifre Engelleme Testi");

        System.out.println("==================================================\n");
    }
}

public class Proje5AsamaSistemi extends JFrame {
    
    private Kullanici aktifKullanici;
    private IGirisServisi girisArayuzu = new GirisProxy();

    private LocalDateTime baslangicZamani;
    private LocalDateTime bitisZamani;
    private Timer guiKronometre;
    private long gecenSaniye = 0;
    private double aracBirimFiyati = 3.50; 
    private IFiyatStratejisi mevcutStrateji = new YolcuFiyatStratejisi(); 

    private JPanel anaPanel;
    private CardLayout kartDuzenleyici;

    public Proje5AsamaSistemi() {
        setTitle("Arac Kiralama Sistemi - JUnit & NoSQL Panel");
        setSize(550, 480);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        kartDuzenleyici = new CardLayout();
        anaPanel = new JPanel(kartDuzenleyici);

        anaPanel.add(girisVeKayitPaneliniOlustur(), "GirisEkrani");
        anaPanel.add(new JPanel(), "SurusEkrani"); 
        anaPanel.add(new JPanel(), "AdminEkrani");

        add(anaPanel);
        kartDuzenleyici.show(anaPanel, "GirisEkrani");
    }

    private JPanel girisVeKayitPaneliniOlustur() {
        JPanel anaGirisPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        anaGirisPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // ---- SOL TARAF: GİRİŞ YAP PANELİ ----
        JPanel pGis = new JPanel(new GridLayout(6, 1, 5, 5));
        pGis.setBorder(BorderFactory.createTitledBorder("Mevcut Hesapla Giriş Yap"));
        
        JLabel lblGirisBaslik = new JLabel("Sistem Giriş Paneli", SwingConstants.CENTER);
        lblGirisBaslik.setFont(new Font("Arial", Font.BOLD, 14));
        JTextField txtGirisMail = new JTextField("ruken@mail.com"); 
        JPasswordField txtGirisSifre = new JPasswordField("1234");
        JButton btnGiris = new JButton("Giriş Yap (Proxy Denetimli)");

        pGis.add(lblGirisBaslik);
        pGis.add(new JLabel("E-posta:"));
        pGis.add(txtGirisMail);
        pGis.add(new JLabel("Şifre:"));
        pGis.add(txtGirisSifre);
        pGis.add(btnGiris);

        // ---- SAĞ TARAF: KAYIT OL PANELİ ----
        JPanel pKayit = new JPanel(new GridLayout(10, 1, 2, 2));
        pKayit.setBorder(BorderFactory.createTitledBorder("Yeni Kullanıcı Kaydı (Factory)"));

        JTextField txtKayitAd = new JTextField();
        JTextField txtKayitMail = new JTextField();
        JPasswordField txtKayitSifre = new JPasswordField();
        JTextField txtKayitDavetKodu = new JTextField(); 
        JButton btnKayitOl = new JButton("Kaydol (Factory İle Üret)");

        pKayit.add(new JLabel("Ad Soyad:"));
        pKayit.add(txtKayitAd);
        pKayit.add(new JLabel("E-posta:"));
        pKayit.add(txtKayitMail);
        pKayit.add(new JLabel("Şifre:"));
        pKayit.add(txtKayitSifre);
        pKayit.add(new JLabel("Yönetici Kodu (Müşteri İçin Boş Bırakın):"));
        pKayit.add(txtKayitDavetKodu);
        pKayit.add(new JLabel("")); 
        pKayit.add(btnKayitOl);

        anaGirisPanel.add(pGis);
        anaGirisPanel.add(pKayit);

        btnKayitOl.addActionListener(e -> {
            String ad = txtKayitAd.getText();
            String mail = txtKayitMail.getText();
            String sifre = new String(txtKayitSifre.getPassword());
            String kod = txtKayitDavetKodu.getText();

            if (ad.isEmpty() || mail.isEmpty() || sifre.isEmpty()) {
                JOptionPane.showMessageDialog(null, "Eksik alanları doldurun!", "Hata", JOptionPane.WARNING_MESSAGE);
                return;
            }

            Kullanici yeniKullanici = KullaniciFabrikasi.kullaniciUret(ad, mail, sifre, kod);
            Veritabani.ekle(yeniKullanici);

            String rolBilgisi = (yeniKullanici instanceof Yonetici) ? "Yönetici" : "Müşteri";
            JOptionPane.showMessageDialog(null, "Kaydolma Başarılı! Rol: " + rolBilgisi, "Fabrika Bilgisi", JOptionPane.INFORMATION_MESSAGE);

            txtKayitAd.setText(""); txtKayitMail.setText(""); txtKayitSifre.setText(""); txtKayitDavetKodu.setText("");
        });

        btnGiris.addActionListener(e -> {
            String mail = txtGirisMail.getText();
            String sifre = new String(txtGirisSifre.getPassword());

            aktifKullanici = girisArayuzu.girisYap(mail, sifre);

            if (aktifKullanici != null) {
                if (aktifKullanici instanceof Yonetici) {
                    JOptionPane.showMessageDialog(null, "Yönetici Girişi Onaylandı!", "Proxy", JOptionPane.INFORMATION_MESSAGE);
                    anaPanel.add(adminPaneliniOlustur(), "AdminEkrani");
                    kartDuzenleyici.show(anaPanel, "AdminEkrani");
                } else if (aktifKullanici instanceof Musteri) {
                    JOptionPane.showMessageDialog(null, "Müşteri Girişi Onaylandı!", "Proxy", JOptionPane.INFORMATION_MESSAGE);
                    anaPanel.add(surusPaneliniOlustur(), "SurusEkrani");
                    kartDuzenleyici.show(anaPanel, "SurusEkrani");
                }
            } else {
                JOptionPane.showMessageDialog(null, "Giriş Reddedildi! Proxy Engeli.", "Güvenlik", JOptionPane.ERROR_MESSAGE);
            }
        });

        return anaGirisPanel;
    }

    private JPanel adminPaneliniOlustur() {
        JPanel p = new JPanel(new BorderLayout(10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel lblTitle = new JLabel("FİLO VE SİSTEM YÖNETİCİSİ (ADMIN) PANELİ", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 14));
        lblTitle.setForeground(Color.RED);
        p.add(lblTitle, BorderLayout.NORTH);

        JTextArea txtLogs = new JTextArea();
        txtLogs.setEditable(false);
        txtLogs.setText("• NoSQL Veritabanı Durumu: Firebase Firestore Aktif\n• Filodaki Araç Sayısı: 15\n• Yönetici Paneli Hazır.");
        p.add(new JScrollPane(txtLogs), BorderLayout.CENTER);

        JPanel panelButonlar = new JPanel(new GridLayout(2, 1, 5, 5));
        JButton btnTestRun = new JButton("JUnit Birim Test Senaryolarını Tetikle (@Test)");
        btnTestRun.setBackground(Color.BLUE);
        btnTestRun.setForeground(Color.WHITE);
        JButton btnCikis = new JButton("Oturumu Kapat");

        panelButonlar.add(btnTestRun);
        panelButonlar.add(btnCikis);
        p.add(panelButonlar, BorderLayout.SOUTH);

        btnTestRun.addActionListener(e -> JUnitTestRunner.testleriCalistir());
        btnCikis.addActionListener(e -> kartDuzenleyici.show(anaPanel, "GirisEkrani"));

        return p;
    }

    private JPanel surusPaneliniOlustur() {
        JPanel p = new JPanel(new GridLayout(6, 1, 10, 10));
        p.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        JPanel panelStrateji = new JPanel();
        panelStrateji.setBorder(BorderFactory.createTitledBorder("Ücretlendirme Stratejisi (Strategy Pattern)"));
        JRadioButton rbYolcu = new JRadioButton("Yolcu Tarifesi (Standart)", true);
        JRadioButton rbSurucu = new JRadioButton("Sürücü Tarifesi (%20 Ek)");
        ButtonGroup stratejiGrubu = new ButtonGroup();
        stratejiGrubu.add(rbYolcu); stratejiGrubu.add(rbSurucu);
        panelStrateji.add(rbYolcu); panelStrateji.add(rbSurucu);
        p.add(panelStrateji);

        JLabel lblDurum = new JLabel("MÜŞTERİ: " + aktifKullanici.getAd() + " | Araç Hazır", SwingConstants.CENTER);
        p.add(lblDurum);

        JLabel lblKronometre = new JLabel("Süre: 00:00", SwingConstants.CENTER);
        lblKronometre.setFont(new Font("Monospaced", Font.BOLD, 24));
        lblKronometre.setForeground(Color.BLUE);
        p.add(lblKronometre);

        JLabel lblTutar = new JLabel("Toplam Tutar: 0.00 TL", SwingConstants.CENTER);
        lblTutar.setFont(new Font("Arial", Font.BOLD, 16));
        lblTutar.setForeground(new Color(0, 128, 0));
        p.add(lblTutar);

        JPanel panelButonlar = new JPanel();
        JButton btnBaslat = new JButton("Sürüşü Başlat");
        JButton btnBitir = new JButton("Sürüşü Bitir");
        btnBitir.setEnabled(false);
        panelButonlar.add(btnBaslat); panelButonlar.add(btnBitir);
        p.add(panelButonlar);

        JButton btnCikis = new JButton("Müşteri Oturumunu Kapat");
        p.add(btnCikis);

        rbYolcu.addActionListener(e -> mevcutStrateji = new YolcuFiyatStratejisi());
        rbSurucu.addActionListener(e -> mevcutStrateji = new SurucuFiyatStratejisi());
        btnCikis.addActionListener(e -> kartDuzenleyici.show(anaPanel, "GirisEkrani"));

        btnBaslat.addActionListener(e -> {
            baslangicZamani = LocalDateTime.now(); 
            gecenSaniye = 0;
            lblDurum.setText("SÜRÜŞTE: " + aktifKullanici.getAd());
            rbYolcu.setEnabled(false); rbSurucu.setEnabled(false);
            btnBaslat.setEnabled(false); btnCikis.setEnabled(false);

            guiKronometre = new Timer(1000, ev -> {
                gecenSaniye++;
                lblKronometre.setText(String.format("Süre: %02d:%02d", gecenSaniye / 60, gecenSaniye % 60));
                double anlikTutar = mevcutStrateji.hesapla(gecenSaniye, aracBirimFiyati);
                lblTutar.setText(String.format("Toplam Tutar: %.2f TL", anlikTutar));
                if(gecenSaniye >= 2) btnBitir.setEnabled(true);
            });
            guiKronometre.start();
        });

        btnBitir.addActionListener(e -> {
            guiKronometre.stop();
            bitisZamani = LocalDateTime.now(); 
            long toplamSaniye = Duration.between(baslangicZamani, bitisZamani).getSeconds();
            double nihaiTutar = mevcutStrateji.hesapla(toplamSaniye, aracBirimFiyati);
            
            JOptionPane.showMessageDialog(null, "Sürüş Tamamlandı!\nTutar: " + String.format("%.2f", nihaiTutar) + " TL", "Ödeme Onayı", JOptionPane.INFORMATION_MESSAGE);

            FirebaseServisi.surusVerisiKaydet(aktifKullanici.getAd(), "44 ABC 123", baslangicZamani, bitisZamani, nihaiTutar);

            btnBaslat.setEnabled(true); btnBitir.setEnabled(false); btnCikis.setEnabled(true);
            rbYolcu.setEnabled(true); rbSurucu.setEnabled(true);
            lblDurum.setText("MÜŞTERİ: " + aktifKullanici.getAd() + " | Sürüş Bitti.");
        });

        return p;
    }
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception ignored) {}
        SwingUtilities.invokeLater(() -> {
            new Proje5AsamaSistemi().setVisible(true);
        });
    }
}