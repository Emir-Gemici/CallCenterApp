import java.util.*;
import java.time.*;
import java.time.format.*;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║      ÇAĞRI MERKEZİ İŞLEM KUYRUĞU VE OPERATÖR ATAMA SİSTEMİ        ║
 * ║                   Tek Dosya — Kolay Çalıştırma                      ║
 * ║                                                                      ║
 * ║  Çalıştırma:                                                         ║
 * ║    javac CallCenterApp.java && java CallCenterApp                    ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class CallCenterApp {

    // ════════════════════════════════════════════════════════════════════
    //  ENUM: CallPriority  —  Çağrı Öncelik Seviyeleri
    // ════════════════════════════════════════════════════════════════════

    enum CallPriority {
        VIP(1,     "VIP Müşteri",       "🔴"),
        YUKSEK(2,  "Yüksek Öncelik",    "🟠"),
        NORMAL(3,  "Normal",            "🟡"),
        DUSUK(4,   "Düşük Öncelik",     "🟢");

        final int seviye; final String aciklama; final String icon;

        CallPriority(int s, String a, String i) {
            seviye = s; aciklama = a; icon = i;
        }

        @Override public String toString() { return icon + " " + aciklama; }
    }

    // ════════════════════════════════════════════════════════════════════
    //  ENUM: CallStatus  —  Çağrı Durum Makinesi
    // ════════════════════════════════════════════════════════════════════

    enum CallStatus {
        KUYRUKTA("⏳ Kuyrukta"),
        ISLENIYOR("📞 İşleniyor"),
        TAMAMLANDI("✅ Tamamlandı"),
        IPTAL("❌ İptal");

        final String aciklama;
        CallStatus(String a) { aciklama = a; }
        @Override public String toString() { return aciklama; }
    }

    // ════════════════════════════════════════════════════════════════════
    //  SINIF: Call  —  Çağrı Varlığı (Entity)
    //  Implements Comparable<Call> → PriorityQueue sıralaması için
    // ════════════════════════════════════════════════════════════════════

    static class Call implements Comparable<Call> {

        private static int sayac = 1000;
        private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("HH:mm:ss");

        final String cagriId;
        final String musteriAdi;
        final String telefon;
        final CallPriority oncelik;
        CallStatus durum;
        final LocalDateTime gelisSaati;
        LocalDateTime baslamaSaati;
        LocalDateTime bitisSaati;

        Call(String musteriAdi, String telefon, CallPriority oncelik) {
            this.cagriId    = "CAGRI-" + (++sayac);
            this.musteriAdi = musteriAdi;
            this.telefon    = telefon;
            this.oncelik    = oncelik;
            this.durum      = CallStatus.KUYRUKTA;
            this.gelisSaati = LocalDateTime.now();
        }

        void basla() {
            durum = CallStatus.ISLENIYOR;
            baslamaSaati = LocalDateTime.now();
        }

        void tamamla() {
            durum = CallStatus.TAMAMLANDI;
            bitisSaati = LocalDateTime.now();
        }

        long getBeklemeSuresi() {
            LocalDateTime bitis = (baslamaSaati != null) ? baslamaSaati : LocalDateTime.now();
            return Duration.between(gelisSaati, bitis).getSeconds();
        }

        long getIslemSuresi() {
            if (baslamaSaati == null) return 0;
            LocalDateTime bitis = (bitisSaati != null) ? bitisSaati : LocalDateTime.now();
            return Duration.between(baslamaSaati, bitis).getSeconds();
        }

        /**
         * compareTo → PriorityQueue'nun sıralama temeli.
         * Küçük seviye = yüksek öncelik (VIP=1 her zaman önde).
         * Aynı öncelikte daha eski çağrı öne geçer (FIFO garantisi).
         */
        @Override
        public int compareTo(Call diger) {
            int k = Integer.compare(this.oncelik.seviye, diger.oncelik.seviye);
            return (k != 0) ? k : this.gelisSaati.compareTo(diger.gelisSaati);
        }

        @Override
        public String toString() {
            return String.format("[%s] %-18s %-14s %s | Giriş: %s | Bekleme: %ds",
                cagriId, musteriAdi, telefon, oncelik,
                gelisSaati.format(FMT), getBeklemeSuresi());
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  SINIF: Operator  —  Operatör Varlığı
    // ════════════════════════════════════════════════════════════════════

    static class Operator {

        private static int sayac = 100;

        final String operatorId;
        final String ad;
        final String departman;
        boolean muzait = true;
        Call aktifCagri;
        final List<Call> gecmis = new ArrayList<>();

        Operator(String ad, String departman) {
            this.operatorId = "OP-" + (++sayac);
            this.ad         = ad;
            this.departman  = departman;
        }

        boolean cagriAta(Call c) {
            if (!muzait) return false;
            aktifCagri = c;
            muzait     = false;
            c.basla();
            return true;
        }

        void cagriBitir() {
            if (aktifCagri != null) {
                aktifCagri.tamamla();
                gecmis.add(aktifCagri);
                aktifCagri = null;
            }
            muzait = true;
        }

        int tamamlananSayi() { return gecmis.size(); }

        double ortalamaIslemSuresi() {
            return gecmis.stream().mapToLong(Call::getIslemSuresi).average().orElse(0.0);
        }

        long toplamCalisma() {
            return gecmis.stream().mapToLong(Call::getIslemSuresi).sum();
        }

        @Override
        public String toString() {
            String durum = muzait
                ? "✅ Müsait          "
                : "📞 Meşgul → " + String.format("%-10s", aktifCagri != null ? aktifCagri.musteriAdi : "-");
            return String.format("[%s] %-16s Dept: %-20s %s Tamamlanan: %d",
                operatorId, ad, departman, durum, tamamlananSayi());
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  SINIF: CallQueue  —  Öncelikli Kuyruk Yöneticisi
    //
    //  Kullanılan Veri Yapısı: java.util.PriorityQueue (Binary Min-Heap)
    //    ekleme  → O(log n)
    //    peek    → O(1)
    //    poll    → O(log n)
    // ════════════════════════════════════════════════════════════════════

    static class CallQueue {

        private final PriorityQueue<Call> heap = new PriorityQueue<>();
        private final List<Call> tamamlananlar = new ArrayList<>();
        private int toplamEklenen = 0;

        void ekle(Call c) {
            heap.offer(c);
            toplamEklenen++;
            System.out.printf("    ➕ Kuyruğa eklendi  → %s%n", c);
        }

        Call bir_sonraki_al() { return heap.poll(); }
        Call siradaki()       { return heap.peek(); }
        boolean bos()         { return heap.isEmpty(); }
        int bekleyenSayi()    { return heap.size(); }
        int toplamEklenen()   { return toplamEklenen; }
        int tamamlananSayi()  { return tamamlananlar.size(); }

        void tamamlandiyiKaydet(Call c) { tamamlananlar.add(c); }

        void goster() {
            if (heap.isEmpty()) { System.out.println("    📭 Kuyruk boş."); return; }
            PriorityQueue<Call> kopya = new PriorityQueue<>(heap);
            int s = 1;
            System.out.println("    ┌────┬──────────────────────────────────────────────────────────┐");
            while (!kopya.isEmpty())
                System.out.printf("    │ %2d │ %-60s│%n", s++, kopya.poll().toString().substring(0, Math.min(kopya.peek() != null ? 60 : 60, 60)));
            System.out.println("    └────┴──────────────────────────────────────────────────────────┘");
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  SINIF: CallCenter  —  Ana Orkestrasyon Katmanı
    // ════════════════════════════════════════════════════════════════════

    static class CallCenter {

        final String ad;
        final CallQueue kuyruk = new CallQueue();
        final List<Operator> operatorler = new ArrayList<>();

        CallCenter(String ad) { this.ad = ad; }

        void operatorEkle(Operator op) {
            operatorler.add(op);
            System.out.printf("  👤 Eklendi: %-16s Dept: %s%n", op.ad, op.departman);
        }

        /**
         * YÜK DENGELEME: Müsait operatörler arasından
         * en az çağrı almış olanı seçer (min-load-first).
         */
        Optional<Operator> muzaitOperatorBul() {
            return operatorler.stream()
                .filter(o -> o.muzait)
                .min(Comparator.comparingInt(Operator::tamamlananSayi));
        }

        void cagriAl(Call c) {
            System.out.println("\n" + "─".repeat(72));
            System.out.printf("  📞 GELEN ÇAĞRI: %-18s | %s%n", c.musteriAdi, c.oncelik);

            Optional<Operator> op = muzaitOperatorBul();
            if (op.isPresent()) {
                op.get().cagriAta(c);
                System.out.printf("  ✅ DOĞRUDAN ATANDI → Operatör: %s%n", op.get().ad);
            } else {
                kuyruk.ekle(c);
                System.out.printf("  ⏳ Kuyrukta bekleniyor. Kuyruk boyutu: %d%n", kuyruk.bekleyenSayi());
            }
        }

        void cagriBitir(String opId) {
            Operator op = operatorler.stream()
                .filter(o -> o.operatorId.equals(opId))
                .findFirst().orElse(null);
            if (op == null) return;

            Call biten = op.aktifCagri;
            if (biten != null) {
                System.out.printf("%n  📴 BİTTİ: %-18s | Operatör: %-16s | Süre: %ds%n",
                    biten.musteriAdi, op.ad, biten.getIslemSuresi());
                kuyruk.tamamlandiyiKaydet(biten);
            }
            op.cagriBitir();

            if (!kuyruk.bos()) {
                Call siradaki = kuyruk.bir_sonraki_al();
                op.cagriAta(siradaki);
                System.out.printf("  🔄 KUYRUKTAN ATANDI: %-18s → Operatör: %s | Bekleme: %ds%n",
                    siradaki.musteriAdi, op.ad, siradaki.getBeklemeSuresi());
            } else {
                System.out.printf("  ✅ Operatör %s müsait.%n", op.ad);
            }
        }

        void operatorDurumu() {
            System.out.println("\n  " + "━".repeat(70));
            System.out.println("  👥 OPERATÖR DURUMU");
            System.out.println("  " + "━".repeat(70));
            operatorler.forEach(o -> System.out.println("  " + o));
        }

        void kuyrukDurumu() {
            System.out.printf("%n  📋 KUYRUK [Bekleyen: %d | Tamamlanan: %d | Toplam Eklenen: %d]%n",
                kuyruk.bekleyenSayi(), kuyruk.tamamlananSayi(), kuyruk.toplamEklenen());
            kuyruk.goster();
        }

        void finalRapor() {
            System.out.println("\n" + "═".repeat(72));
            System.out.printf("  📊 FİNAL RAPORU — %s%n", ad.toUpperCase());
            System.out.println("  " + "═".repeat(70));
            System.out.printf("  %-35s %d%n", "Toplam Alınan Çağrı:", kuyruk.toplamEklenen());
            System.out.printf("  %-35s %d%n", "Tamamlanan Çağrı:", kuyruk.tamamlananSayi());
            System.out.printf("  %-35s %d%n", "Kuyrukta Kalan:", kuyruk.bekleyenSayi());
            long muz = operatorler.stream().filter(o -> o.muzait).count();
            System.out.printf("  %-35s %d / %d%n", "Müsait Operatör:", muz, operatorler.size());

            System.out.println("\n  PER-OPERATÖR DETAY:");
            System.out.println("  " + "─".repeat(60));
            System.out.printf("  %-10s %-16s %-12s %-12s %-10s%n",
                "ID", "Ad", "Tamamlanan", "Ort.Süre(s)", "Toplam(s)");
            System.out.println("  " + "─".repeat(60));
            for (Operator op : operatorler)
                System.out.printf("  %-10s %-16s %-12d %-12.1f %-10d%n",
                    op.operatorId, op.ad,
                    op.tamamlananSayi(), op.ortalamaIslemSuresi(), op.toplamCalisma());
            System.out.println("═".repeat(72));
        }
    }

    // ════════════════════════════════════════════════════════════════════
    //  MAIN  —  Simülasyon Senaryosu
    // ════════════════════════════════════════════════════════════════════

    public static void main(String[] args) throws InterruptedException {

        final int GECIKME_MS = 600;

        baslik("ÇAĞRI MERKEZİ SİSTEMİ BAŞLATILIYOR");

        CallCenter merkez = new CallCenter("Teknofest Destek Merkezi");

        // ── ADIM 1: Operatörleri Kur ────────────────────────────────────
        baslik("ADIM 1 — OPERATÖRLER KAYDEDİLİYOR");
        Operator op1 = new Operator("Ayşe Kaya",     "Teknik Destek");
        Operator op2 = new Operator("Mehmet Demir",  "Satış");
        Operator op3 = new Operator("Zeynep Arslan", "Müşteri Hizmetleri");

        merkez.operatorEkle(op1);
        merkez.operatorEkle(op2);
        merkez.operatorEkle(op3);
        merkez.operatorDurumu();

        // ── ADIM 2: İlk 3 Çağrı (Operatörler Müsait) ───────────────────
        baslik("ADIM 2 — İLK 3 ÇAĞRI GELİYOR (operatörler müsait → doğrudan atama)");

        merkez.cagriAl(new Call("Ahmet Yılmaz",    "0532-111-1111", CallPriority.NORMAL));
        merkez.cagriAl(new Call("Fatma Öztürk",    "0543-222-2222", CallPriority.YUKSEK));
        merkez.cagriAl(new Call("VIP-Leyla Saraç", "0555-000-0000", CallPriority.VIP));
        merkez.operatorDurumu();

        // ── ADIM 3: Operatörler Dolu → Kuyruk Dolduruluyor ─────────────
        baslik("ADIM 3 — TÜM OPERATÖRLER DOLU → YENİ ÇAĞRILAR KUYRUĞA DÜŞÜYOR");

        merkez.cagriAl(new Call("Hasan Çelik",     "0531-333-3333", CallPriority.NORMAL));
        merkez.cagriAl(new Call("VIP-Orhan Bey",   "0544-000-1111", CallPriority.VIP));    // 2. VIP
        merkez.cagriAl(new Call("Murat Aydın",     "0566-555-5555", CallPriority.DUSUK));
        merkez.cagriAl(new Call("Selin Kılıç",     "0577-666-6666", CallPriority.YUKSEK));
        merkez.cagriAl(new Call("Burak Doğan",     "0588-777-7777", CallPriority.NORMAL));

        System.out.println();
        merkez.kuyrukDurumu();
        merkez.operatorDurumu();

        // ── ADIM 4: Çağrılar Bitiyor → Kuyruktan Otomatik Atama ────────
        baslik("ADIM 4 — ÇAĞRILAR BİTİYOR → KUYRUKTAN OTOMATİK ATAMA (öncelik sırasıyla)");

        Thread.sleep(GECIKME_MS);
        merkez.cagriBitir(op1.operatorId);
        Thread.sleep(GECIKME_MS);
        merkez.cagriBitir(op2.operatorId);
        Thread.sleep(GECIKME_MS);
        merkez.cagriBitir(op3.operatorId);

        merkez.operatorDurumu();
        merkez.kuyrukDurumu();

        // ── ADIM 5: Kalan Kuyruk Boşaltılıyor ───────────────────────────
        baslik("ADIM 5 — TÜM KUYRUK BOŞALTILIYOR");

        for (int tur = 0; tur < 10 && (!merkez.kuyruk.bos() || merkez.operatorler.stream().anyMatch(o -> !o.muzait)); tur++) {
            Thread.sleep(GECIKME_MS);
            for (Operator op : merkez.operatorler) {
                if (!op.muzait) merkez.cagriBitir(op.operatorId);
            }
        }

        // ── ADIM 6: Final Raporu ─────────────────────────────────────────
        baslik("ADIM 6 — FİNAL RAPORU");
        merkez.kuyrukDurumu();
        merkez.operatorDurumu();
        merkez.finalRapor();

        // ── Algoritma Karmaşıklık Tablosu ────────────────────────────────
        baslik("ALGORİTMA KARMAŞIKLIK ANALİZİ");
        System.out.println("  ╔══════════════════════════════╦══════════════════╦═══════════════╗");
        System.out.println("  ║ İşlem                        ║ Veri Yapısı      ║ Karmaşıklık   ║");
        System.out.println("  ╠══════════════════════════════╬══════════════════╬═══════════════╣");
        System.out.println("  ║ Çağrı ekleme (offer)         ║ PriorityQueue    ║ O(log n)      ║");
        System.out.println("  ║ En önde bak (peek)           ║ PriorityQueue    ║ O(1)          ║");
        System.out.println("  ║ Çağrı al (poll)              ║ PriorityQueue    ║ O(log n)      ║");
        System.out.println("  ║ Müsait operatör bul          ║ ArrayList stream ║ O(k)          ║");
        System.out.println("  ║ İstatistik raporu            ║ ArrayList stream ║ O(m)          ║");
        System.out.println("  ╠══════════════════════════════╩══════════════════╩═══════════════╣");
        System.out.println("  ║  Uzay Karmaşıklığı: O(n + k)                                   ║");
        System.out.println("  ║    n = çağrı sayısı,  k = operatör sayısı                      ║");
        System.out.println("  ╚═════════════════════════════════════════════════════════════════╝");
        System.out.println();
    }

    static void baslik(String metin) {
        System.out.println("\n\n╔" + "═".repeat(70) + "╗");
        System.out.printf ("║  %-68s║%n", metin);
        System.out.println("╚" + "═".repeat(70) + "╝");
    }
}
