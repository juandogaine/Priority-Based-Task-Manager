package taskmanager.ds;

import taskmanager.model.Task;

/**
 * ID (int) → Task eşlemesi yapan, <b>separate chaining</b> (ayrı zincirleme)
 * yöntemiyle çakışma çözen Hash Map.
 *
 * <pre>
 * buckets: [0] -> null
 *          [1] -> (17, T) -> (1, T) -> null     &lt;- çakışma zinciri
 *          [2] -> (2, T) -> null
 *          ...
 * </pre>
 *
 * Doluluk oranı (size / capacity) {@value #LOAD_FACTOR} değerini aşınca
 * kapasite ikiye katlanır ve tüm elemanlar yeniden dağıtılır (rehash).
 *
 * <pre>
 *              Ortalama   En kötü (tüm anahtarlar aynı bucket'ta)
 * put          O(1)       O(n)
 * get          O(1)       O(n)
 * remove       O(1)       O(n)
 * rehash       O(n)       (nadiren; amortize O(1))
 * values       O(n + capacity)
 * </pre>
 */
public class TaskHashMap {
    private static final int DEFAULT_CAPACITY = 16;      // 2'nin kuvveti olmalı
    private static final double LOAD_FACTOR = 0.75;

    /** Zincirdeki tek bir anahtar-değer düğümü. */
    private static final class Node {
        final int key;
        Task value;
        Node next;

        Node(int key, Task value, Node next) {
            this.key = key;
            this.value = value;
            this.next = next;
        }
    }

    private Node[] buckets;
    private int size;

    public TaskHashMap() {
        this(DEFAULT_CAPACITY);
    }

    public TaskHashMap(int initialCapacity) {
        int cap = 1;
        while (cap < initialCapacity) {
            cap <<= 1;               // en yakın 2'nin kuvvetine yuvarla
        }
        buckets = new Node[cap];
    }

    /**
     * Hash fonksiyonu: ardışık ID'ler (1,2,3...) iyi dağılsın diye
     * Fibonacci hashing ile bitleri karıştırır, sonra kapasiteye göre maskeler.
     * Kapasite 2'nin kuvveti olduğundan {@code h & (cap - 1)} == {@code h mod cap}.
     */
    private static int indexFor(int key, int capacity) {
        int h = key * 0x9E3779B9;    // altın oran sabiti
        h ^= (h >>> 16);
        return h & (capacity - 1);
    }

    /** Ekler veya günceller. Anahtar zaten varsa eski değeri döndürür, yoksa null. */
    public Task put(int key, Task value) {
        if (value == null) {
            throw new IllegalArgumentException("Null değer eklenemez");
        }
        int idx = indexFor(key, buckets.length);
        for (Node n = buckets[idx]; n != null; n = n.next) {
            if (n.key == key) {
                Task old = n.value;
                n.value = value;
                return old;
            }
        }
        buckets[idx] = new Node(key, value, buckets[idx]);   // zincirin başına ekle: O(1)
        size++;
        if (size > buckets.length * LOAD_FACTOR) {
            resize();
        }
        return null;
    }

    /** Anahtara karşılık gelen görevi döndürür, yoksa null. */
    public Task get(int key) {
        int idx = indexFor(key, buckets.length);
        for (Node n = buckets[idx]; n != null; n = n.next) {
            if (n.key == key) {
                return n.value;
            }
        }
        return null;
    }

    public boolean containsKey(int key) {
        return get(key) != null;
    }

    /** Anahtarı siler ve değerini döndürür; yoksa null. */
    public Task remove(int key) {
        int idx = indexFor(key, buckets.length);
        Node prev = null;
        for (Node n = buckets[idx]; n != null; prev = n, n = n.next) {
            if (n.key == key) {
                if (prev == null) {
                    buckets[idx] = n.next;   // zincirin başı siliniyor
                } else {
                    prev.next = n.next;      // aradaki/sondaki düğüm atlanıyor
                }
                size--;
                return n.value;
            }
        }
        return null;
    }

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    public int capacity() {
        return buckets.length;
    }

    /** Tüm değerleri (sırasız) dizi olarak döndürür. */
    public Task[] values() {
        Task[] result = new Task[size];
        int i = 0;
        for (Node head : buckets) {
            for (Node n = head; n != null; n = n.next) {
                result[i++] = n.value;
            }
        }
        return result;
    }

    /** En uzun çakışma zincirinin uzunluğu (dağılım kalitesini göstermek için). */
    public int longestChain() {
        int max = 0;
        for (Node head : buckets) {
            int len = 0;
            for (Node n = head; n != null; n = n.next) {
                len++;
            }
            max = Math.max(max, len);
        }
        return max;
    }

    /** Kapasiteyi ikiye katlar ve tüm düğümleri yeni indekslerine taşır. O(n) */
    private void resize() {
        Node[] old = buckets;
        buckets = new Node[old.length * 2];
        for (Node head : old) {
            Node n = head;
            while (n != null) {
                Node next = n.next;
                int idx = indexFor(n.key, buckets.length);
                n.next = buckets[idx];
                buckets[idx] = n;
                n = next;
            }
        }
    }
}
