package callcenter;

/**
 * ╔══════════════════════════════════════════════════════════════════════╗
 * ║         ÇAĞRI MERKEZİ İŞLEM KUYRUĞU VE OPERATÖR ATAMA SİSTEMİ     ║
 * ║                                                                      ║
 * ║  Veri Yapıları:                                                      ║
 * ║    • PriorityQueue  → Öncelikli çağrı kuyruğu (Min-Heap)            ║
 * ║    • ArrayList      → Operatör listesi ve geçmiş kayıtlar           ║
 * ║    • Comparable<T>  → Call nesnelerinin sıralanması                 ║
 * ║                                                                      ║
 * ║  OOP Prensipleri:                                                    ║
 * ║    • Encapsulation  → Her sınıf kendi verisini yönetir              ║
 * ║    • Abstraction    → CallCenter detayları gizler                   ║
 * ║    • Polymorphism   → Comparable arayüzü ile esnek sıralama         ║
 * ║    • Enum           → Tip güvenli sabitler                          ║
 * ╚══════════════════════════════════════════════════════════════════════╝
 */
public class Main {

    // Simülasyonda çağrı bitişleri arasındaki bekleme (ms)
    private static final int ISLEM_SURESI_MS = 800;

    public static void main(String[] args) throws InterruptedException {

        baslik("ÇAĞRI MERKEZİ SİSTEMİ BAŞLATILIYOR");

        // ── 1. Çağrı Merkezini Oluştur ──────────────────────────────────
        CallCenter merkez = new CallCenter("Teknofest Destek Merkezi");

        // ── 2. Operatörleri Kaydet ──────────────────────────────────────
        baslik("ADIM 1 → OPERATÖRLER EKLENİYOR");
        Operator op1 = new Operator("Ayşe Kaya",    "Teknik Destek");
        Operator op2 = new Operator("Mehmet Demir", "Satış");
        Operator op3 = new Operator("Zeynep Arslan","Müşteri Hizmetleri");

        merkez.operatorEkle(op1);
        merkez.operatorEkle(op2);
        merkez.operatorEkle(op3);
        merkez.operatorDurumuGoster();

        // ── 3. İlk Çağrılar (Operatörler Müsait) ───────────────────────
        baslik("ADIM 2 → İLK ÇAĞRILAR GELİYOR (Operatörler müsait)");

        merkez.cagriAl(new Call("Ahmet Yılmaz",   "0532-111-1111", CallPriority.NORMAL));
        merkez.cagriAl(new Call("Fatma Öztürk",   "0543-222-2222", CallPriority.YUKSEK));
        merkez.cagriAl(new Call("Ali Vip-Müşteri", "0555-000-0000", CallPriority.VIP));

        merkez.operatorDurumuGoster();

        // ── 4. Tüm Operatörler Doluyken Ek Çağrılar ────────────────────
        baslik("ADIM 3 → TÜM OPERATÖRLER DOLU → ÇAĞRILAR KUYRUĞA DÜŞÜYOR");

        merkez.cagriAl(new Call("Hasan Çelik",    "0531-333-3333", CallPriority.NORMAL));
        merkez.cagriAl(new Call("Elif Güneş",     "0544-444-4444", CallPriority.VIP));       // 2. VIP
        merkez.cagriAl(new Call("Murat Aydın",    "0566-555-5555", CallPriority.DUSUK));
        merkez.cagriAl(new Call("Selin Kılıç",    "0577-666-6666", CallPriority.YUKSEK));
        merkez.cagriAl(new Call("Burak Doğan",    "0588-777-7777", CallPriority.NORMAL));

        merkez.kuyrukDurumuGoster();
        merkez.operatorDurumuGoster();

        // ── 5. Operatörler Çağrıları Bitiriyor (Kuyruktan Otomatik Atama)
        baslik("ADIM 4 → OPERATÖRLER ÇAĞRI BİTİRİYOR → KUYRUKTAN OTOMATİK ATAMA");

        Thread.sleep(ISLEM_SURESI_MS);
        merkez.cagriBitir(op1.getOperatorId());   // Ayşe bitti → sıradaki kuyruktan gelir

        Thread.sleep(ISLEM_SURESI_MS);
        merkez.cagriBitir(op2.getOperatorId());   // Mehmet bitti

        Thread.sleep(ISLEM_SURESI_MS);
        merkez.cagriBitir(op3.getOperatorId());   // Zeynep bitti

        merkez.operatorDurumuGoster();
        merkez.kuyrukDurumuGoster();

        // ── 6. Kalan Çağrıları da Bitir ─────────────────────────────────
        baslik("ADIM 5 → KALAN ÇAĞRILAR TAMAMLANIYOR");

        // Kuyruk boşalana ve tüm operatörler serbest kalana kadar döngü
        boolean devam = true;
        while (devam) {
            Thread.sleep(ISLEM_SURESI_MS);
            devam = false;
            for (Operator op : merkez.getOperatorler()) {
                if (!op.isMuzait()) {
                    merkez.cagriBitir(op.getOperatorId());
                    devam = true;
                    break; // her iterasyonda bir tane bitir (simülasyon netliği)
                }
            }
            if (!merkez.getKuyruk().bos()) devam = true;
        }

        // ── 7. Final Raporu ──────────────────────────────────────────────
        baslik("ADIM 6 → FİNAL DURUMU");
        merkez.kuyrukDurumuGoster();
        merkez.operatorDurumuGoster();
        merkez.istatistikRaporuGoster();

        // ── 8. Algoritma Analizi ─────────────────────────────────────────
        algoritmaAnalizi();
    }

    // ── Yardımcı: Başlık Yazdırıcı ────────────────────────────────────
    private static void baslik(String metin) {
        System.out.println("\n");
        System.out.println("╔" + "═".repeat(70) + "╗");
        System.out.printf ("║  %-68s║%n", metin);
        System.out.println("╚" + "═".repeat(70) + "╝");
    }

    private static void algoritmaAnalizi() {
        System.out.println("\n");
        System.out.println("╔" + "═".repeat(70) + "╗");
        System.out.println("║  ALGORİTMA KARMAŞIKLIK ANALİZİ                                      ║");
        System.out.println("╠" + "═".repeat(70) + "╣");
        System.out.println("║  İşlem              Veri Yapısı        Karmaşıklık                  ║");
        System.out.println("╠" + "─".repeat(70) + "╣");
        System.out.println("║  Çağrı ekleme       PriorityQueue      O(log n)                     ║");
        System.out.println("║  En önce bak        PriorityQueue      O(1)                         ║");
        System.out.println("║  Çağrı al (poll)    PriorityQueue      O(log n)                     ║");
        System.out.println("║  Müsait op bul      ArrayList stream   O(k) — k=operatör sayısı     ║");
        System.out.println("║  İstatistik raporu  ArrayList stream   O(m) — m=çağrı geçmişi       ║");
        System.out.println("╠" + "─".repeat(70) + "╣");
        System.out.println("║  Uzay Karmaşıklığı: O(n + k)  n=çağrı, k=operatör                  ║");
        System.out.println("╚" + "═".repeat(70) + "╝");
    }
}
