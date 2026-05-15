package callcenter;

public enum CallStatus {
    KUYRUKTA("⏳ Kuyrukta Bekliyor"),
    ISLENIYOR("📞 İşleniyor"),
    TAMAMLANDI("✅ Tamamlandı"),
    IPTAL_EDILDI("❌ İptal Edildi");

    private final String aciklama;

    CallStatus(String a) { this.aciklama = a; }

    public String getAciklama() { return aciklama; }

    @Override
    public String toString() { return aciklama; }
}