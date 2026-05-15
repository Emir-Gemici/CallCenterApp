package callcenter;

public enum CallPriority {
    VIP(1,    "VIP Müşteri",     "🔴"),
    YUKSEK(2, "Yüksek Öncelik",  "🟠"),
    NORMAL(3, "Normal",          "🟡"),
    DUSUK(4,  "Düşük Öncelik",   "🟢");

    private final int seviye;
    private final String aciklama;
    private final String icon;

    CallPriority(int s, String a, String i) {
        this.seviye = s; this.aciklama = a; this.icon = i;
    }

    public int getSeviye()      { return seviye; }
    public String getAciklama() { return aciklama; }
    public String getIcon()     { return icon; }

    @Override
    public String toString() { return icon + " " + aciklama; }
}