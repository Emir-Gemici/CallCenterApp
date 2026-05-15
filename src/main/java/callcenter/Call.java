package callcenter;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Sisteme gelen bir çağrıyı temsil eder.
 * Önceliğe göre sıralanabilir (Comparable).
 */
public class Call implements Comparable<Call> {

    private static int sayac = 1000;

    private final String cagriId;
    private final String musteriAdi;
    private final String telefon;
    private final CallPriority oncelik;
    private CallStatus durum;
    private final LocalDateTime gelisSaati;
    private LocalDateTime baslamaSaati;
    private LocalDateTime bitisSaati;

    // ---- Kurucu ----

    public Call(String musteriAdi, String telefon, CallPriority oncelik) {
        this.cagriId    = "CAGRI-" + (++sayac);
        this.musteriAdi = musteriAdi;
        this.telefon    = telefon;
        this.oncelik    = oncelik;
        this.durum      = CallStatus.KUYRUKTA;
        this.gelisSaati = LocalDateTime.now();
    }

    // ---- Zaman Hesaplamaları ----

    /** Çağrının kuyruktaki bekleme süresini saniye cinsinden döner. */
    public long getBeklemeSuresi() {
        LocalDateTime bitis = (baslamaSaati != null) ? baslamaSaati : LocalDateTime.now();
        return java.time.Duration.between(gelisSaati, bitis).getSeconds();
    }

    /** Çağrının işlem süresini saniye cinsinden döner. */
    public long getIslemSuresi() {
        if (baslamaSaati == null) return 0;
        LocalDateTime bitis = (bitisSaati != null) ? bitisSaati : LocalDateTime.now();
        return java.time.Duration.between(baslamaSaati, bitis).getSeconds();
    }

    // ---- Durum Geçişleri ----

    public void basla() {
        this.durum = CallStatus.ISLENIYOR;
        this.baslamaSaati = LocalDateTime.now();
    }

    public void tamamla() {
        this.durum = CallStatus.TAMAMLANDI;
        this.bitisSaati = LocalDateTime.now();
    }

    public void iptalEt() {
        this.durum = CallStatus.IPTAL_EDILDI;
        this.bitisSaati = LocalDateTime.now();
    }

    // ---- Comparable: Öncelik Sıralaması ----

    @Override
    public int compareTo(Call diger) {
        // Küçük seviye = yüksek öncelik (VIP=1 > DUSUK=4)
        int oncelikKarsilastir = Integer.compare(
            this.oncelik.getSeviye(),
            diger.oncelik.getSeviye()
        );
        if (oncelikKarsilastir != 0) return oncelikKarsilastir;
        // Aynı öncelikte daha önce gelen öne geçer
        return this.gelisSaati.compareTo(diger.gelisSaati);
    }

    // ---- Getterlar ----

    public String getCagriId()    { return cagriId; }
    public String getMusteriAdi() { return musteriAdi; }
    public String getTelefon()    { return telefon; }
    public CallPriority getOncelik() { return oncelik; }
    public CallStatus getDurum()  { return durum; }
    public LocalDateTime getGelisSaati() { return gelisSaati; }
    public LocalDateTime getBaslamaSaati() { return baslamaSaati; }
    public LocalDateTime getBitisSaati() { return bitisSaati; }

    // ---- toString ----

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("HH:mm:ss");

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | %s | Giriş: %s | Bekleme: %ds",
            cagriId,
            musteriAdi,
            telefon,
            oncelik,
            gelisSaati.format(FMT),
            getBeklemeSuresi()
        );
    }
}
