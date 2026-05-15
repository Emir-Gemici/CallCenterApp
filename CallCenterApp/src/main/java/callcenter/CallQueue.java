package callcenter;

import java.util.PriorityQueue;
import java.util.ArrayList;
import java.util.List;

/**
 * Öncelik tabanlı çağrı kuyruğu.
 *
 * Kullanılan veri yapısı: Java PriorityQueue (Min-Heap)
 *   - Call.compareTo() ile VIP çağrılar her zaman önde yer alır.
 *   - Aynı öncelikte FIFO (geliş sırasına göre) davranır.
 *
 * Zaman karmaşıklığı:
 *   - Ekleme (offer):  O(log n)
 *   - En önde olan (peek): O(1)
 *   - Çıkarma (poll):  O(log n)
 */
public class CallQueue {

    private final PriorityQueue<Call> kuyruk;
    private final List<Call> tamamlananlar;
    private int toplamEklenen;

    public CallQueue() {
        this.kuyruk        = new PriorityQueue<>();
        this.tamamlananlar = new ArrayList<>();
        this.toplamEklenen = 0;
    }

    // ---- Temel Operasyonlar ----

    /** Kuyruğa yeni çağrı ekler. O(log n) */
    public void ekle(Call cagri) {
        kuyruk.offer(cagri);
        toplamEklenen++;
        System.out.printf("  ➕ Kuyruğa eklendi: %s%n", cagri);
    }

    /** Kuyruktan en yüksek öncelikli çağrıyı çeker. O(log n) */
    public Call bir_sonraki_cagriyi_al() {
        return kuyruk.poll();
    }

    /** En önce işlenecek çağrıyı gösterir (kuyruktan çıkarmaz). O(1) */
    public Call siradaki() {
        return kuyruk.peek();
    }

    /** Kuyruğu iptal et: tüm bekleyen çağrıları iptal durumuna geçirir. */
    public void tumunuIptalEt() {
        while (!kuyruk.isEmpty()) {
            Call c = kuyruk.poll();
            c.iptalEt();
            tamamlananlar.add(c);
        }
    }

    /** Tamamlanan çağrıyı geçmiş listesine ekler. */
    public void tamamlandiyiKaydet(Call cagri) {
        tamamlananlar.add(cagri);
    }

    // ---- Sorgular ----

    public boolean bos()        { return kuyruk.isEmpty(); }
    public int bekleyenSayi()   { return kuyruk.size(); }
    public int toplamEklenen()  { return toplamEklenen; }
    public int tamamlananSayi() { return tamamlananlar.size(); }
    public List<Call> getTamamlananlar() { return tamamlananlar; }

    /** VIP çağrı var mı? */
    public boolean vipBekliyor() {
        Call baş = kuyruk.peek();
        return baş != null && baş.getOncelik() == CallPriority.VIP;
    }

    // ---- Kuyruk Görüntüleme ----

    public void kuyruguGoster() {
        if (kuyruk.isEmpty()) {
            System.out.println("  📭 Kuyruk boş.");
            return;
        }
        // PriorityQueue'yu kopyalayarak sıralı çıktı al
        PriorityQueue<Call> kopya = new PriorityQueue<>(kuyruk);
        int sira = 1;
        System.out.println("  ┌─────────────────────────────────────────────────────────────────┐");
        System.out.printf ("  │ %-3s %-60s│%n", "Sıra", "Çağrı Bilgisi");
        System.out.println("  ├─────────────────────────────────────────────────────────────────┤");
        while (!kopya.isEmpty()) {
            Call c = kopya.poll();
            System.out.printf("  │ %-3d %-60s│%n", sira++, c.toString().substring(0, Math.min(c.toString().length(), 60)));
        }
        System.out.println("  └─────────────────────────────────────────────────────────────────┘");
    }
}
