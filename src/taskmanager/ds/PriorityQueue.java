package taskmanager.ds;

import java.util.Comparator;

import taskmanager.model.Task;
import taskmanager.model.TaskComparators;

/**
 * Görevler için Priority Queue (öncelik kuyruğu) soyut veri tipi.
 * <p>
 * Priority Queue bir <b>ADT</b>'dir (ne yapılacağını tanımlar: enqueue, dequeue, peek);
 * Max Heap ise onun <b>implementasyonudur</b> (nasıl yapılacağını tanımlar).
 * Bu sınıf, işi içerdeki {@link MaxHeap}'e devreder; ileride heap yerine
 * başka bir yapı (ör. sıralı liste) kullanılmak istenirse yalnızca bu sınıf değişir.
 *
 * <pre>
 * enqueue          O(log n)
 * dequeue          O(log n)
 * peek             O(1)
 * remove(id)       O(n)  (heap'te arama O(n) + silme O(log n))
 * update(task)     O(n)
 * toSortedArray    O(n log n)  (kopya üzerinde heap sort, kuyruk bozulmaz)
 * </pre>
 */
public class PriorityQueue {
    private final MaxHeap<Task> heap;
    private final Comparator<Task> comparator;

    /** Varsayılan sıralama: öncelik > son tarih > ID. */
    public PriorityQueue() {
        this(TaskComparators.BY_PRIORITY_THEN_DEADLINE);
    }

    public PriorityQueue(Comparator<Task> comparator) {
        this.comparator = comparator;
        this.heap = new MaxHeap<>(comparator);
    }

    public void enqueue(Task task) {
        heap.insert(task);
    }

    /** En yüksek öncelikli görevi kuyruktan çıkarır. Kuyruk boşsa null. */
    public Task dequeue() {
        return heap.isEmpty() ? null : heap.extractMax();
    }

    /** En yüksek öncelikli görevi çıkarmadan döndürür. Kuyruk boşsa null. */
    public Task peek() {
        return heap.isEmpty() ? null : heap.peek();
    }

    /** Verilen ID'ye sahip görevi kuyruktan çıkarır. Bulunamazsa null. */
    public Task remove(int taskId) {
        int index = heap.indexOf(t -> t.getId() == taskId);
        return index < 0 ? null : heap.removeAt(index);
    }

    public boolean contains(int taskId) {
        return heap.indexOf(t -> t.getId() == taskId) >= 0;
    }

    public int size() {
        return heap.size();
    }

    public boolean isEmpty() {
        return heap.isEmpty();
    }

    /** Kuyruğun varsayılan sıralamaya göre sıralı kopyası. */
    public Task[] toSortedArray() {
        return toSortedArray(comparator);
    }

    /** Kuyruğun başka bir ölçüte göre sıralı kopyası (ör. son tarihe göre). */
    public Task[] toSortedArray(Comparator<Task> order) {
        Task[] copy = heap.toArray(Task[]::new);
        MaxHeap.heapSort(copy, order);
        return copy;
    }
}
