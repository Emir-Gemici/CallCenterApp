# 📞 Çağrı Merkezi İşlem Kuyruğu ve Operatör Atama Sistemi
## Java ile Veri Yapıları & OOP Uygulaması

---

## ▶️ Hızlı Başlangıç

```bash
# Tek dosya (önerilen):
javac CallCenterApp.java
java CallCenterApp

# Çok dosya (paket versiyonu):
javac -d out src/*.java
java -cp out callcenter.Main
```

---

## 🏗️ Sistem Mimarisi

```
CallCenterApp.java (tek dosya, tüm sınıflar burada)
│
├── enum  CallPriority   ── Öncelik seviyeleri (VIP/YUKSEK/NORMAL/DUSUK)
├── enum  CallStatus     ── Durum makinesi (KUYRUKTA → ISLENIYOR → TAMAMLANDI)
├── class Call           ── Çağrı varlığı, Comparable<Call> uygular
├── class Operator       ── Operatör varlığı, yük dengeleme desteği
├── class CallQueue      ── PriorityQueue sarmalayıcı + istatistik
├── class CallCenter     ── Ana orkestrasyon + atama motoru
└── class CallCenterApp  ── main() + simülasyon senaryosu
```

---

## 🧠 Temel Veri Yapısı: PriorityQueue (Binary Min-Heap)

| İşlem | Yöntem | Karmaşıklık |
|-------|--------|-------------|
| Çağrı ekleme | `offer(call)` | **O(log n)** |
| Bir sonraki çağrıya bak | `peek()` | **O(1)** |
| Bir sonraki çağrıyı al | `poll()` | **O(log n)** |
| Müsait operatör bul | stream filter+min | **O(k)** |

**Toplam Uzay Karmaşıklığı: O(n + k)**  
n = çağrı sayısı, k = operatör sayısı

---

## 🔑 OOP Prensipleri

### Encapsulation
Her sınıf kendi verisini yönetir. Dışarıdan doğrudan erişim yok.

```java
// ❌ Yanlış
operator.muzait = false;

// ✅ Doğru
operator.cagriAta(call);  // içeride state değişir
```

### Comparable<Call> — Polimorfizm
```java
@Override
public int compareTo(Call diger) {
    int k = Integer.compare(this.oncelik.seviye, diger.oncelik.seviye);
    return (k != 0) ? k : this.gelisSaati.compareTo(diger.gelisSaati);
}
```
PriorityQueue bu metodu kullanarak VIP çağrıları otomatik öne alır.

### Yük Dengeleme (Load Balancing)
```java
Optional<Operator> muzaitOperatorBul() {
    return operatorler.stream()
        .filter(o -> o.muzait)
        .min(Comparator.comparingInt(Operator::tamamlananSayi));
}
```
Müsait operatörler arasından **en az çağrı almış olanı** seçer.

---

## 📋 Simülasyon Senaryosu

```
ADIM 1 → 3 operatör ekleniyor
ADIM 2 → İlk 3 çağrı → doğrudan atama (operatörler müsait)
ADIM 3 → 5 yeni çağrı → kuyruk doluyor (VIP önce ekleniyor)
ADIM 4 → Operatörler biriyor → kuyruktan otomatik atama (VIP ilk!)
ADIM 5 → Tüm kuyruk boşaltılıyor
ADIM 6 → Final raporu + per-operatör istatistik
```

---

## 📊 Örnek Çıktı

```
╔══════════════════════════════════════════════════════════════════════╗
║  ADIM 3 — TÜM OPERATÖRLER DOLU → YENİ ÇAĞRILAR KUYRUĞA DÜŞÜYOR    ║
╚══════════════════════════════════════════════════════════════════════╝

  📞 GELEN ÇAĞRI: Hasan Çelik        | 🟡 Normal
    ➕ Kuyruğa eklendi → [CAGRI-1004] Hasan Çelik ...
  ⏳ Kuyrukta bekleniyor. Kuyruk boyutu: 1

  📞 GELEN ÇAĞRI: VIP-Orhan Bey      | 🔴 VIP Müşteri
    ➕ Kuyruğa eklendi → [CAGRI-1005] VIP-Orhan Bey ...
  ⏳ Kuyrukta bekleniyor. Kuyruk boyutu: 2

  🔄 KUYRUKTAN ATANDI: VIP-Orhan Bey  → Operatör: Ayşe Kaya | Bekleme: 1s
```
