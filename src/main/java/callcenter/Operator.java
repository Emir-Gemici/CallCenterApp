package callcenter;

import java.util.ArrayList;
import java.util.List;

/**
 * Çağrı merkezinde çalışan bir operatörü temsil eder.
 * Her operatörün geçmiş kayıtları ve anlık durumu tutulur.
 */
public class Operator {

    private static int sayac = 100;

    private final String operatorId;
    private final String ad;
    private final String departman;
    private boolean muzait;          // true = müsait, false = meşgul
    private Call aktifCagri;
    private final List<Call> gecmisCagrilar;

    // ---- Kurucu ----

    public Operator(String ad, String departman) {
        this.operatorId     = "OP-" + (++sayac);
        this.ad             = ad;
        this.departman      = departman;
        this.muzait         = true;
        this.gecmisCagrilar = new ArrayList<>();
    }

    // ---- Çağrı Atama & Bitirme ----

    /**
     * Operatöre bir çağrı atar.
     * @return true = atama başarılı, false = operatör meşgul
     */
    public boolean cagriAta(Call cagri) {
        if (!muzait) return false;
        this.aktifCagri = cagri;
        this.muzait     = false;
        cagri.basla();
        return true;
    }

    /**
     * Aktif çağrıyı tamamlar, operatörü müsait duruma alır.
     */
    public void cagriBitir() {
        if (aktifCagri != null) {
            aktifCagri.tamamla();
            gecmisCagrilar.add(aktifCagri);
            aktifCagri = null;
        }
        muzait = true;
    }

    // ---- İstatistik Hesaplamaları ----

    public int getToplaTamamlananCagri() {
        return gecmisCagrilar.size();
    }

    public double getOrtalamaIslemSuresi() {
        if (gecmisCagrilar.isEmpty()) return 0.0;
        return gecmisCagrilar.stream()
            .mapToLong(Call::getIslemSuresi)
            .average()
            .orElse(0.0);
    }

    public long getToplaCalismaS() {
        return gecmisCagrilar.stream()
            .mapToLong(Call::getIslemSuresi)
            .sum();
    }

    // ---- Getterlar ----

    public String getOperatorId() { return operatorId; }
    public String getAd()         { return ad; }
    public String getDepartman()  { return departman; }
    public boolean isMuzait()     { return muzait; }
    public Call getAktifCagri()   { return aktifCagri; }
    public List<Call> getGecmisCagrilar() { return gecmisCagrilar; }

    // ---- toString ----

    @Override
    public String toString() {
        String durum = muzait
            ? "✅ Müsait"
            : "📞 Meşgul → " + (aktifCagri != null ? aktifCagri.getMusteriAdi() : "-");
        return String.format("[%s] %-15s | Dept: %-12s | %s | Tamamlanan: %d",
            operatorId, ad, departman, durum, getToplaTamamlananCagri());
    }
}
