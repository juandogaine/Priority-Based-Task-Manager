package taskmanager.ds;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import java.util.function.Predicate;

/**
 * Dizi tabanlı, generic Binary Max Heap.
 *
 * <pre>
 * Dizi temsili (0-indeksli):
 *   parent(i) = (i - 1) / 2
 *   left(i)   = 2i + 1
 *   right(i)  = 2i + 2
 *
 * Heap özelliği: her düğüm, çocuklarından "büyük veya eşit"tir
 * (büyüklük, verilen Comparator'a göre tanımlanır).
 * </pre>
 *
 * Zaman karmaşıklıkları:
 * <ul>
 *   <li>insert      : O(log n)  (amortize; dizi büyütme O(n) ama nadiren)</li>
 *   <li>extractMax  : O(log n)</li>
 *   <li>peek        : O(1)</li>
 *   <li>heapify     : O(n)      (Floyd'un aşağıdan-yukarı algoritması)</li>
 *   <li>indexOf     : O(n)      (heap arama için düzenli değildir)</li>
 *   <li>removeAt    : O(log n)</li>
 *   <li>heapSort    : O(n log n)</li>
 * </ul>
 *
 * @param <T> saklanan eleman tipi
 */
public class MaxHeap<T> {
    private static final int DEFAULT_CAPACITY = 16;

    private Object[] data;
    private int size;
    private final Comparator<? super T> comparator;

    public MaxHeap(Comparator<? super T> comparator) {
        this(comparator, DEFAULT_CAPACITY);
    }

    public MaxHeap(Comparator<? super T> comparator, int initialCapacity) {
        if (comparator == null) {
            throw new IllegalArgumentException("Comparator null olamaz");
        }
        this.comparator = comparator;
        this.data = new Object[Math.max(1, initialCapacity)];
        this.size = 0;
    }

    // ------------------------------------------------------------------
    // Temel operasyonlar
    // ------------------------------------------------------------------

    /**
     * Elemanı dizinin sonuna ekler ve yukarı doğru kaydırır (sift-up). O(log n)
     */
    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Heap'e null eklenemez");
        }
        if (size == data.length) {
            grow();
        }
        data[size] = item;
        size++;
        siftUp(size - 1);
    }

    /** En büyük elemanı (kök) silmeden döndürür. O(1) */
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap boş");
        }
        return elementAt(0);
    }

    /**
     * En büyük elemanı (kök) çıkarır: son eleman köke taşınır ve
     * aşağı doğru kaydırılır (sift-down). O(log n)
     */
    public T extractMax() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap boş");
        }
        T max = elementAt(0);
        size--;
        data[0] = data[size];
        data[size] = null; // referansı bırak (garbage collection için)
        if (size > 0) {
            siftDown(0);
        }
        return max;
    }

    /**
     * Verilen diziden O(n) sürede yeni bir heap kurar (Floyd'un heapify algoritması).
     * Yaprak olmayan son düğümden köke kadar her düğüme sift-down uygulanır.
     * Orijinal dizi değiştirilmez.
     */
    public static <T> MaxHeap<T> heapify(T[] items, Comparator<? super T> comparator) {
        MaxHeap<T> heap = new MaxHeap<>(comparator, items.length);
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                throw new IllegalArgumentException("Heap'e null eklenemez (index " + i + ")");
            }
            heap.data[i] = items[i];
        }
        heap.size = items.length;
        heap.buildHeap();
        return heap;
    }

    /**
     * Heap Sort: diziyi heapify eder (O(n)), sonra n kez extractMax yapar (O(n log n)).
     * Sonuç: comparator'a göre <b>en büyükten en küçüğe</b> sıralı dizi.
     */
    public static <T> void heapSort(T[] array, Comparator<? super T> comparator) {
        MaxHeap<T> heap = heapify(array, comparator);
        for (int i = 0; i < array.length; i++) {
            array[i] = heap.extractMax();
        }
    }

    // ------------------------------------------------------------------
    // Silme / güncelleme desteği (Priority Queue için)
    // ------------------------------------------------------------------

    /** Koşulu sağlayan ilk elemanın dizideki indeksini döndürür, yoksa -1. O(n) */
    public int indexOf(Predicate<? super T> condition) {
        for (int i = 0; i < size; i++) {
            if (condition.test(elementAt(i))) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Rastgele bir indeksteki elemanı siler. Son eleman boşluğa taşınır;
     * bu eleman ebeveyninden büyükse yukarı, değilse aşağı kaydırılır. O(log n)
     */
    public T removeAt(int index) {
        checkIndex(index);
        T removed = elementAt(index);
        size--;
        if (index == size) {          // silinen zaten son elemandı
            data[size] = null;
            return removed;
        }
        data[index] = data[size];
        data[size] = null;
        if (index > 0 && greater(index, parent(index))) {
            siftUp(index);
        } else {
            siftDown(index);
        }
        return removed;
    }

    // ------------------------------------------------------------------
    // Yardımcı / sorgu metotları
    // ------------------------------------------------------------------

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** Dahili dizinin kapasitesi (test ve gösterim amaçlı). */
    public int capacity() {
        return data.length;
    }

    /** Dizideki i. eleman (heap sırasında, sıralı değil). */
    public T get(int index) {
        checkIndex(index);
        return elementAt(index);
    }

    /** Heap'in dizi temsilinin kopyası (heap sırasında). O(n) */
    public T[] toArray(IntFunction<T[]> generator) {
        T[] result = generator.apply(size);
        for (int i = 0; i < size; i++) {
            result[i] = elementAt(i);
        }
        return result;
    }

    /** Heap özelliğinin tüm düğümlerde sağlandığını doğrular (test amaçlı). O(n) */
    public boolean isValidHeap() {
        for (int i = 1; i < size; i++) {
            if (greater(i, parent(i))) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Dahili algoritmalar
    // ------------------------------------------------------------------

    /** Son iç düğümden (parent(size-1)) köke kadar sift-down. */
    private void buildHeap() {
        for (int i = parent(size - 1); i >= 0; i--) {
            siftDown(i);
        }
    }

    /** Eleman ebeveyninden büyük olduğu sürece yer değiştirerek yukarı çıkar. */
    private void siftUp(int i) {
        while (i > 0) {
            int p = parent(i);
            if (!greater(i, p)) {
                break;
            }
            swap(i, p);
            i = p;
        }
    }

    /** Eleman, çocuklarından büyüğünden küçük olduğu sürece aşağı iner. */
    private void siftDown(int i) {
        while (true) {
            int l = left(i);
            int r = right(i);
            int largest = i;
            if (l < size && greater(l, largest)) {
                largest = l;
            }
            if (r < size && greater(r, largest)) {
                largest = r;
            }
            if (largest == i) {
                return;
            }
            swap(i, largest);
            i = largest;
        }
    }

    /** Kapasiteyi ikiye katlar (dinamik dizi mantığı). O(n), amortize O(1). */
    private void grow() {
        Object[] bigger = new Object[data.length * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = data[i];
        }
        data = bigger;
    }

    private static int parent(int i) {
        return (i - 1) / 2;
    }

    private static int left(int i) {
        return 2 * i + 1;
    }

    private static int right(int i) {
        return 2 * i + 2;
    }

    private boolean greater(int i, int j) {
        return comparator.compare(elementAt(i), elementAt(j)) > 0;
    }

    private void swap(int i, int j) {
        Object tmp = data[i];
        data[i] = data[j];
        data[j] = tmp;
    }

    @SuppressWarnings("unchecked")
    private T elementAt(int i) {
        return (T) data[i];
    }

    private void checkIndex(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("Index: " + index + ", Size: " + size);
        }
    }
}
