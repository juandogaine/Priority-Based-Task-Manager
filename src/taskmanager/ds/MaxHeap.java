package taskmanager.ds;

import java.util.Comparator;
import java.util.NoSuchElementException;
import java.util.function.IntFunction;
import java.util.function.Predicate;

/**
 * Array-based, generic Binary Max Heap.
 *
 * <pre>
 * Array representation (0-indexed):
 *   parent(i) = (i - 1) / 2
 *   left(i)   = 2i + 1
 *   right(i)  = 2i + 2
 *
 * Heap property: every node is "greater than or equal to" its children
 * (greatness is defined by the given Comparator).
 * </pre>
 *
 * Time complexities:
 * <ul>
 *   <li>insert      : O(log n)  (amortized; growing the array is O(n) but rare)</li>
 *   <li>extractMax  : O(log n)</li>
 *   <li>peek        : O(1)</li>
 *   <li>heapify     : O(n)      (Floyd's bottom-up algorithm)</li>
 *   <li>indexOf     : O(n)      (a heap is not ordered for searching)</li>
 *   <li>removeAt    : O(log n)</li>
 *   <li>heapSort    : O(n log n)</li>
 * </ul>
 *
 * @param <T> element type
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
            throw new IllegalArgumentException("Comparator cannot be null");
        }
        this.comparator = comparator;
        this.data = new Object[Math.max(1, initialCapacity)];
        this.size = 0;
    }

    // ------------------------------------------------------------------
    // Core operations
    // ------------------------------------------------------------------

    /**
     * Appends the element to the end of the array and moves it up (sift-up). O(log n)
     */
    public void insert(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot insert null into the heap");
        }
        if (size == data.length) {
            grow();
        }
        data[size] = item;
        size++;
        siftUp(size - 1);
    }

    /** Returns the largest element (the root) without removing it. O(1) */
    public T peek() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        return elementAt(0);
    }

    /**
     * Removes the largest element (the root): the last element is moved to the
     * root and sifted down. O(log n)
     */
    public T extractMax() {
        if (isEmpty()) {
            throw new NoSuchElementException("Heap is empty");
        }
        T max = elementAt(0);
        size--;
        data[0] = data[size];
        data[size] = null; // release the reference (for garbage collection)
        if (size > 0) {
            siftDown(0);
        }
        return max;
    }

    /**
     * Builds a new heap from the given array in O(n) time (Floyd's heapify algorithm).
     * Sift-down is applied to every node from the last non-leaf node up to the root.
     * The original array is not modified.
     */
    public static <T> MaxHeap<T> heapify(T[] items, Comparator<? super T> comparator) {
        MaxHeap<T> heap = new MaxHeap<>(comparator, items.length);
        for (int i = 0; i < items.length; i++) {
            if (items[i] == null) {
                throw new IllegalArgumentException("Cannot insert null into the heap (index " + i + ")");
            }
            heap.data[i] = items[i];
        }
        heap.size = items.length;
        heap.buildHeap();
        return heap;
    }

    /**
     * Heap Sort: heapifies the array (O(n)), then calls extractMax n times (O(n log n)).
     * Result: array sorted <b>from greatest to smallest</b> according to the comparator.
     */
    public static <T> void heapSort(T[] array, Comparator<? super T> comparator) {
        MaxHeap<T> heap = heapify(array, comparator);
        for (int i = 0; i < array.length; i++) {
            array[i] = heap.extractMax();
        }
    }

    // ------------------------------------------------------------------
    // Removal / update support (for the Priority Queue)
    // ------------------------------------------------------------------

    /** Returns the array index of the first element matching the condition, or -1. O(n) */
    public int indexOf(Predicate<? super T> condition) {
        for (int i = 0; i < size; i++) {
            if (condition.test(elementAt(i))) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Removes the element at an arbitrary index. The last element fills the gap;
     * it is sifted up if it is greater than its parent, otherwise sifted down. O(log n)
     */
    public T removeAt(int index) {
        checkIndex(index);
        T removed = elementAt(index);
        size--;
        if (index == size) {          // the removed element was already the last one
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
    // Helper / query methods
    // ------------------------------------------------------------------

    public int size() {
        return size;
    }

    public boolean isEmpty() {
        return size == 0;
    }

    /** Capacity of the internal array (for tests and demonstration). */
    public int capacity() {
        return data.length;
    }

    /** The i-th element of the array (in heap order, not sorted). */
    public T get(int index) {
        checkIndex(index);
        return elementAt(index);
    }

    /** Copy of the heap's array representation (in heap order). O(n) */
    public T[] toArray(IntFunction<T[]> generator) {
        T[] result = generator.apply(size);
        for (int i = 0; i < size; i++) {
            result[i] = elementAt(i);
        }
        return result;
    }

    /** Verifies that the heap property holds at every node (for tests). O(n) */
    public boolean isValidHeap() {
        for (int i = 1; i < size; i++) {
            if (greater(i, parent(i))) {
                return false;
            }
        }
        return true;
    }

    // ------------------------------------------------------------------
    // Internal algorithms
    // ------------------------------------------------------------------

    /** Sift-down from the last internal node (parent(size-1)) up to the root. */
    private void buildHeap() {
        for (int i = parent(size - 1); i >= 0; i--) {
            siftDown(i);
        }
    }

    /** Moves the element up while it is greater than its parent. */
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

    /** Moves the element down while it is smaller than its larger child. */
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

    /** Doubles the capacity (dynamic array). O(n), amortized O(1). */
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
