# Priority-Based Task Manager

🇹🇷 Türkçe | 🇬🇧 [English](README.en.md)

Data Structures dersi için geliştirilmiş, konsol tabanlı bir görev yöneticisi.
Görevler öncelik (Low / Medium / High / Critical) ve son teslim tarihine göre yönetilir.
Projenin amacı **Binary Max Heap, Priority Queue, Hash Map ve Linked List** yapılarını
sıfırdan yazıp gerçek bir problemde birlikte kullanmak ve zaman karmaşıklıklarını göstermektir.

> Veri yapılarında `java.util` koleksiyonları (`ArrayList`, `HashMap`, `PriorityQueue`, `LinkedList`)
> **kullanılmamıştır**. Yalnızca `Comparator` / `Predicate` gibi arayüzler ve `java.time.LocalDate` kullanılır.

---

## Çalıştırma

Gereksinim: JDK 17+ (harici kütüphane yok).

```bash
./build.sh run           # masaüstü arayüzü (GUI), boş başlar
./build.sh demo          # GUI, 7 örnek görevle
./build.sh console       # konsol menüsü
./build.sh console-demo  # konsol menüsü, 7 örnek görevle
./build.sh test          # tüm unit testleri çalıştır (42 test)
./build.sh clean         # derleme çıktılarını sil
```

Manuel:
```bash
javac -encoding UTF-8 -d out $(find src -name "*.java")
java -cp out taskmanager.Main --demo             # GUI
java -cp out taskmanager.Main --console --demo   # konsol
```

Ekran (görüntü) yoksa program otomatik olarak konsol modunda açılır.

## Masaüstü arayüzü (Swing)

![Priority-Based Task Manager GUI](docs/screenshot.png)

- **Üst bant:** Heap'in kökündeki, yani en yüksek öncelikli görev (`peek`, O(1)). Rengi önceliğe göre değişir; tıklanınca o görev seçilir.
- **Active / History sekmeleri:** Aktif görevler ve tamamlanan görevlerin geçmişi (linked list, en yeniden en eskiye).
- **Sıralama:** Priority + deadline, Deadline + priority veya ID; hepsi kendi heap sort'umuzla yapılır.
- **Find by ID:** Hash map ile arama; tamamlanmış görev bulunursa History sekmesine geçer.
- **Renkler:** Critical kırmızı, High turuncu, Medium sarı, Low yeşil. Gecikmiş görevler kırmızı, bugün bitecekler turuncu.
- **Butonlar:** New Task, Edit, Details, Complete, Delete (onay ister), Complete Top Priority (`extractMax`).
- **Form:** Başlık zorunlu, öncelik açılır listeden, tarih seçici (`yyyy-MM-dd`); geçmiş bir tarih girilirse uyarır.
- **Kısayollar:** Çift tıklama / Enter düzenle, Delete sil, ⌘N (Ctrl+N) yeni görev, ⌘D tamamla, ⌘⇧D en öncelikliyi tamamla.

## Özellikler

Aşağıdaki tablo konsol menüsünün numaralarını kullanır; GUI'deki butonlar aynı işlemleri çağırır.

| # | Menü seçeneği | Kullanılan yapı | Karmaşıklık |
|---|---|---|---|
| 1 | Yeni görev oluştur (başlık, açıklama, öncelik, son tarih) | HashMap.put + Heap.insert | O(log n) |
| 2 | Görevleri listele (ID sırası) | HashMap.values + Heap Sort | O(n log n) |
| 3 | En yüksek öncelikli görevi göster | Heap.peek | **O(1)** |
| 4 | ID ile ara | HashMap.get (aktif) → LinkedList (geçmiş) | **O(1)** ort. / O(m) geçmiş |
| 5 | Görev güncelle | HashMap.get + Heap remove/insert | O(1) / O(n)* |
| 6 | Görev sil | HashMap.remove + Heap.removeAt | O(n)* |
| 7 | Tamamlandı olarak işaretle | HashMap + Heap + LinkedList.addFirst | O(n)* |
| 8 | En öncelikli görevi tamamla | Heap.extractMax + LinkedList.addFirst | O(log n) |
| 9 | Tamamlanan görevlerin geçmişi | LinkedList gezinme | O(m) |
| 10 | Öncelik + son tarihe göre sırala | Heap Sort (kopya) | O(n log n) |
| 11 | Son tarih + önceliğe göre sırala | Heap Sort (farklı Comparator) | O(n log n) |

\* Heap'te belirli bir elemanı bulmak O(n)'dir; bkz. [Tasarım kararları](#tasarım-kararları).

Konsol modunda her işlemden sonra bir kontrol paneli çıkar: `y` (yes) menüyü tekrar açar, `n` (no) programdan çıkar.

## Proje yapısı

```
src/taskmanager/
├── Main.java                     Giriş noktası (--demo, --console)
├── model/
│   ├── Priority.java             LOW(1) MEDIUM(2) HIGH(3) CRITICAL(4)
│   ├── Task.java                 Görev modeli + doğrulama
│   └── TaskComparators.java      Heap sıralama kuralları
├── ds/                           ← kendi yazdığımız veri yapıları
│   ├── MaxHeap.java              Generic binary max heap
│   ├── PriorityQueue.java        Görev PQ'su (içte MaxHeap)
│   ├── TaskHashMap.java          Separate chaining hash map
│   └── CompletedTaskList.java    Singly linked list
├── service/
│   └── TaskManager.java          İş mantığı, yapıları senkron tutar
└── ui/
    ├── ConsoleMenu.java          Konsol menüsü, girdi doğrulama
    ├── DateInput.java            Katı (STRICT) tarih ayrıştırma
    └── gui/                      Swing masaüstü arayüzü
        ├── MainWindow.java       Ana pencere: bant, sekmeler, butonlar
        ├── TaskFormDialog.java   Yeni görev / düzenleme formu
        ├── TaskTableModel.java   Task[] → JTable köprüsü
        ├── TaskCellRenderer.java Öncelik ve durum renkleri
        └── PriorityColors.java   Renk paleti
test/taskmanager/                 JUnit'siz mini test çatısı + 7 test sınıfı
docs/screenshot.png               Arayüz ekran görüntüsü
```

### Mimari

```
 MainWindow (GUI) ─┐
                   ├──►  TaskManager
 ConsoleMenu ──────┘         │
       ┌─────────────┼──────────────────┐
       ▼             ▼                  ▼
  TaskHashMap   PriorityQueue     CompletedTaskList
  (id → Task)        │            (tamamlananlar)
                     ▼
                  MaxHeap<Task>
```

**Değişmez (invariant):** Aktif her görev hem `TaskHashMap`'te hem `PriorityQueue`'da bulunur.
Tamamlanan görev ikisinden de çıkarılır ve yalnızca `CompletedTaskList`'te tutulur.
Aynı `Task` nesnesi referans olarak paylaşılır, kopyalanmaz.

### Sıralama kuralı

`TaskComparators.BY_PRIORITY_THEN_DEADLINE`:
1. Yüksek öncelik önce,
2. eşitse son tarihi erken olan önce,
3. o da eşitse ID'si küçük (önce oluşturulan) önce.

Bu kural sıralamayı **deterministik** yapar: iki görev hiçbir zaman "eşit" sayılmaz.

---

## Veri yapıları

### 1. Binary Max Heap — `ds/MaxHeap.java`

Tam ikili ağaç, dizi üzerinde tutulur. Her düğüm çocuklarından büyük/eşittir, dolayısıyla
en öncelikli görev her zaman kökte (`data[0]`) durur.

```
            Critical#2
           /          \
     Critical#6      High#4
      /     \        /    \
  High#1  Medium#5  Low#3  Low#7

örnek dizi temsili: [C#2, C#6, H#4, H#1, M#5, L#3, L#7]
parent(i) = (i-1)/2    left(i) = 2i+1    right(i) = 2i+2
```

| İşlem | Nasıl | Karmaşıklık |
|---|---|---|
| `insert` | Sona ekle, ebeveyninden büyük oldukça yukarı kaydır (sift-up) | O(log n) |
| `extractMax` | Kökü al, son elemanı köke koy, aşağı kaydır (sift-down) | O(log n) |
| `peek` | `data[0]` | O(1) |
| `heapify` | Floyd: son iç düğümden köke sift-down | **O(n)** |
| `removeAt(i)` | Son elemanı i'ye koy, gerekirse yukarı yoksa aşağı kaydır | O(log n) |
| `indexOf` | Doğrusal arama | O(n) |
| `heapSort` | heapify + n × extractMax | O(n log n) |

- **Avantaj:** En büyüğe O(1) erişim, ekleme/çıkarma O(log n); dizi tabanlı olduğu için
  pointer maliyeti yok ve önbellek dostu. Kapasite dolunca ikiye katlanır (amortize O(1)).
- **Dezavantaj:** Arama O(n) — heap yalnızca "kısmi sıralı"dır, sıralı dizi ya da BST değildir.
  Sıralı listeleme için heap sort (O(n log n)) gerekir.
- **Neden heapify O(n)?** Düğümlerin yarısı yapraktır (0 iş), çeyreği 1 seviye iner, ... toplam
  Σ n/2^(h+1) · h = O(n). n kez `insert` yapmak ise O(n log n) olurdu.

### 2. Priority Queue — `ds/PriorityQueue.java`

Priority Queue bir **soyut veri tipidir (ADT)**: "en öncelikliyi ver" sözleşmesi tanımlar.
Max Heap bu ADT'nin **implementasyonudur**. Sınıf işi `MaxHeap<Task>`'e devreder;
heap yerine başka bir yapı kullanılmak istense yalnızca bu sınıf değişir.

| İmplementasyon | enqueue | dequeue | peek |
|---|---|---|---|
| Sırasız dizi | O(1) | O(n) | O(n) |
| Sıralı dizi | O(n) | O(1) | O(1) |
| **Binary heap (bu proje)** | **O(log n)** | **O(log n)** | **O(1)** |

Heap, ekleme ve çıkarmanın ikisinin de sık olduğu görev yöneticisi senaryosu için en dengeli seçimdir.

### 3. Hash Map — `ds/TaskHashMap.java`

`int id → Task` eşlemesi. Çakışmalar **separate chaining** (her bucket'ta bağlı liste) ile çözülür.

- Kapasite 2'nin kuvveti → `index = hash & (capacity - 1)` (mod yerine hızlı bit maskesi)
- Hash fonksiyonu: `key * 0x9E3779B9` (Fibonacci hashing) + `h ^ (h >>> 16)`; ardışık ID'leri dağıtır
- Yük faktörü > 0.75 olunca kapasite ikiye katlanır ve tüm düğümler yeniden dağıtılır (rehash)

| İşlem | Ortalama | En kötü |
|---|---|---|
| `put` | O(1) | O(n) |
| `get` / `containsKey` | O(1) | O(n) |
| `remove` | O(1) | O(n) |
| `resize` | O(n), amortize O(1) | |

- **Avantaj:** ID ile arama ortalama O(1); heap'te bu O(n) olurdu.
- **Dezavantaj:** Sıra tutmaz (listeleme için ayrıca sıralama gerekir), ekstra bellek kullanır,
  kötü hash fonksiyonunda en kötü durum O(n). Testte 10.000 ardışık ID için en uzun zincir ≤ 8 doğrulanır.

### 4. Linked List — `ds/CompletedTaskList.java`

`head` + `tail` referanslı tek yönlü bağlı liste. Yeni tamamlanan görev başa eklenir,
böylece geçmiş doğal olarak **en yeniden en eskiye** sıralı olur.

| İşlem | Karmaşıklık |
|---|---|
| `addFirst` / `addLast` | O(1) |
| `getFirst` / `getLast` | O(1) |
| `findById` / `removeById` | O(n) |
| `toArray` (gezinme) | O(n) |

- **Avantaj:** Ekleme O(1), dizi gibi yeniden boyutlandırma/kaydırma yok; geçmiş günlüğü için ideal
  (sadece eklenir ve baştan okunur).
- **Dezavantaj:** Rastgele erişim ve arama O(n); düğüm başına ekstra pointer belleği.

---

## Tasarım kararları

1. **Güncellemede heap'ten çıkar–değiştir–ekle.** Heap'teki bir görevin önceliğini yerinde değiştirmek
   heap özelliğini bozar. `TaskManager.updateTask` önce görevi kuyruktan çıkarır, alanları değiştirir,
   sonra tekrar ekler. Sadece başlık/açıklama değişiyorsa heap'e dokunulmaz (O(1)).

2. **Heap'ten silme O(n).** `removeAt` O(log n)'dir ama elemanın indeksini bulmak doğrusal aramadır.
   *Olası iyileştirme:* **Indexed heap** — `id → heap indeksi` tutan ek bir hash map; her `swap`'ta
   güncellenir. Böylece silme/güncelleme O(log n) olur, karşılığında kod karmaşıklığı ve bellek artar.
   Ders projesi için okunabilirlik tercih edildi. Diğer alternatif **lazy deletion**'dır
   (silineni işaretle, `peek`/`extractMax` sırasında atla).

3. **Sıralama kopya üzerinde.** "Sırala" komutları kuyruğun kopyasına heap sort uygular,
   asıl kuyruk tüketilmez. Farklı `Comparator` vererek aynı heap kodu farklı ölçütlerle sıralar.

4. **Katmanlı yapı.** `ConsoleMenu` ve `MainWindow` sadece G/Ç yapar; tüm iş kuralları `TaskManager`'dadır.
   Bu sayede iş mantığı arayüzden bağımsız test edilebilir. Nitekim Swing arayüzü eklenirken
   `model/`, `ds/` ve `service/` paketlerinde hiçbir değişiklik gerekmedi.

5. **Bilinen sınırlama: dışarı verilen `Task` referansları.** `Task` setter'ları public ve `TaskManager`
   (`findTask`, `listTasks` vb.) gerçek `Task` nesnelerini döndürür. Arayüz katmanı değişiklikleri her zaman
   `TaskManager.updateTask` üzerinden yapar; ancak dışarıdan doğrudan `setPriority`/`setDeadline` çağrılırsa
   görev heap'te yer değiştirmez ve heap özelliği sessizce bozulur. *Olası çözüm:* setter'ları paket-özel
   yapmak ya da dışarıya salt okunur kopyalar/görünümler vermek.

## Testler

`./build.sh test` — harici kütüphane olmadan çalışan mini test çatısı (`TestRunner`).

- **MaxHeapTest:** insert/extractMax sırası, boş heap istisnaları, büyüme, heapify,
  removeAt (sift-up ve sift-down durumları), 500 rastgele işlemde heap özelliği, heap sort
- **PriorityQueueTest:** öncelik → tarih → ID kuralı, remove, sıralı kopya
- **TaskHashMapTest:** put/get/remove, çakışma zinciri, 10.000 elemanla rehash, dağılım kalitesi
- **CompletedTaskListTest:** baş/orta/son silme, `tail` tutarlılığı
- **TaskManagerTest:** uçtan uca senaryolar (oluştur → güncelle → sıra değişir → tamamla → geçmiş → sil)
- **DateInputTest:** geçersiz tarihlerin (`31.02.2026`, `29.02.2027`, `2026-02-31`) iki biçimde de reddedilmesi
- **ConsoleMenuTest:** hazır girdiyle menü; tamamlanmış görev güncellenirken hiçbir alanın sorulmaması

## Örnek konsol çıktısı

Program arayüzü İngilizcedir. `./build.sh console-demo` → menüde `10`:

```
By priority + deadline — 7 tasks
ID    Priority  Deadline    Status          Title
------------------------------------------------------------------------
2     Critical  2026-12-04  1 day left      Server is down - fix ASAP
6     Critical  2026-12-06  3 days left     Study for midterm
4     High      2026-12-05  2 days left     Algorithms homework
1     High      2026-12-08  5 days left     Data Structures project report
5     Medium    2026-12-04  1 day left      Grocery shopping
7     Low       2026-12-07  4 days left     Clean the room
3     Low       2026-12-13  10 days left    Return library book
```
