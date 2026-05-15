package callcenter;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Çağrı merkezinin ana orkestrasyon sınıfı.
 *
 * Sorumluluklar:
 *  1. Yeni çağrıları kuyruğa almak
 *  2. Müsait operatöre çağrı atamak
 *  3. Operatör durumunu yönetmek
 *  4. İstatistik raporları üretmek
 */
public class CallCenter {

    private final String merkezAdi;
    private final CallQueue kuyruk;
    private final List<Operator> operatorler;

    // ---- Kurucu ----

    public CallCenter(String merkezAdi) {
        this.merkezAdi  = merkezAdi;
        this.kuyruk     = new CallQueue();
        this.operatorler = new ArrayList<>();
    }

    // ---- Operatör Yönetimi ----

    public void operatorEkle(Operator op) {
        operatorler.add(op);
        System.out.printf("  👤 Operatör sisteme eklendi: %s (%s)%n", op.getAd(), op.getDepartman());
    }

    // ---- Çağrı Kabulü ----

    /**
     * Yeni gelen çağrıyı sisteme alır.
     * Müsait operatör varsa hemen atar; yoksa kuyruğa ekler.
     */
    public void cagriAl(Call cagri) {
        System.out.println("\n" + "=".repeat(70));
        System.out.printf("📞 YENİ ÇAĞRI: %s - %s%n", cagri.getMusteriAdi(), cagri.getOncelik());
        System.out.println("=".repeat(70));

        Optional<Operator> muzaitOp = muzaitOperatorBul(cagri.getOncelik());

        if (muzaitOp.isPresent()) {
            Operator op = muzaitOp.get();
            op.cagriAta(cagri);
            System.out.printf("  ✅ DOĞRUDAN ATANDI → Operatör: %s%n", op.getAd());
        } else {
            kuyruk.ekle(cagri);
            System.out.printf("  ⏳ Tüm operatörler meşgul. Kuyruk boyutu: %d%n",
                kuyruk.bekleyenSayi());
        }
    }

    // ---- Atama Motoru ----

    /**
     * Müsait operatör bulur.
     * VIP çağrılar için en az çağrı almış operatörü tercih eder (yük dengeleme).
     */
    private Optional<Operator> muzaitOperatorBul(CallPriority oncelik) {
        return operatorler.stream()
            .filter(Operator::isMuzait)
            .min((a, b) -> Integer.compare(
                a.getToplaTamamlananCagri(),
                b.getToplaTamamlananCagri()
            ));
    }

    /**
     * Operatörün aktif çağrısını bitirir, kuyrukta bekleyen varsa hemen atar.
     */
    public void cagriBitir(String operatorId) {
        Operator op = operatorBul(operatorId);
        if (op == null) {
            System.out.println("  ❌ Operatör bulunamadı: " + operatorId);
            return;
        }

        Call biten = op.getAktifCagri();
        if (biten != null) {
            System.out.printf("%n📴 ÇAĞRI TAMAMLANDI: %s → Operatör: %s (Süre: %ds)%n",
                biten.getMusteriAdi(), op.getAd(), biten.getIslemSuresi());
            kuyruk.tamamlandiyiKaydet(biten);
        }
        op.cagriBitir();

        // Kuyrukta bekleyen var mı?
        if (!kuyruk.bos()) {
            Call siradaki = kuyruk.bir_sonraki_cagriyi_al();
            op.cagriAta(siradaki);
            System.out.printf("  🔄 KUYRUKTAN ATANDI → %s | Operatör: %s | Bekleme: %ds%n",
                siradaki.getMusteriAdi(), op.getAd(), siradaki.getBeklemeSuresi());
        } else {
            System.out.printf("  ✅ Operatör %s artık müsait.%n", op.getAd());
        }
    }

    // ---- Yardımcı Metotlar ----

    private Operator operatorBul(String id) {
        return operatorler.stream()
            .filter(o -> o.getOperatorId().equals(id))
            .findFirst()
            .orElse(null);
    }

    public List<Operator> getOperatorler() { return operatorler; }
    public CallQueue getKuyruk()           { return kuyruk; }

    // ---- Raporlar ----

    public void operatorDurumuGoster() {
        System.out.println("\n" + "━".repeat(75));
        System.out.println("👥 OPERATÖR DURUMU");
        System.out.println("━".repeat(75));
        operatorler.forEach(op -> System.out.println("  " + op));
        System.out.println("━".repeat(75));
    }

    public void kuyrukDurumuGoster() {
        System.out.println("\n" + "━".repeat(75));
        System.out.printf("📋 KUYRUK DURUMU  [Bekleyen: %d | Tamamlanan: %d | Toplam: %d]%n",
            kuyruk.bekleyenSayi(), kuyruk.tamamlananSayi(), kuyruk.toplamEklenen());
        System.out.println("━".repeat(75));
        kuyruk.kuyruguGoster();
    }

    public void istatistikRaporuGoster() {
        System.out.println("\n" + "═".repeat(75));
        System.out.printf("📊 %s - GENEL İSTATİSTİK RAPORU%n", merkezAdi.toUpperCase());
        System.out.println("═".repeat(75));

        System.out.printf("%-35s %d%n", "Toplam Alınan Çağrı:", kuyruk.toplamEklenen());
        System.out.printf("%-35s %d%n", "Tamamlanan Çağrı:", kuyruk.tamamlananSayi());
        System.out.printf("%-35s %d%n", "Kuyrukta Bekleyen:", kuyruk.bekleyenSayi());

        long muzaitSayisi = operatorler.stream().filter(Operator::isMuzait).count();
        System.out.printf("%-35s %d / %d%n", "Müsait Operatör:", muzaitSayisi, operatorler.size());

        System.out.println("\n  PER-OPERATÖR İSTATİSTİKLERİ:");
        System.out.println("  " + "-".repeat(60));
        System.out.printf("  %-12s %-15s %-10s %-10s %-10s%n",
            "ID", "Ad", "Tamamlanan", "Ort.Süre(s)", "Toplam(s)");
        System.out.println("  " + "-".repeat(60));
        for (Operator op : operatorler) {
            System.out.printf("  %-12s %-15s %-10d %-10.1f %-10d%n",
                op.getOperatorId(),
                op.getAd(),
                op.getToplaTamamlananCagri(),
                op.getOrtalamaIslemSuresi(),
                op.getToplaCalismaS());
        }
        System.out.println("═".repeat(75));
    }
}
