package taskmanager.ds;

import java.util.Comparator;

import taskmanager.model.Task;
import taskmanager.model.TaskComparators;

/**
 * Priority Queue abstract data type for tasks.
 * <p>
 * A Priority Queue is an <b>ADT</b> (it defines <i>what</i> is done: enqueue, dequeue, peek);
 * a Max Heap is its <b>implementation</b> (it defines <i>how</i> it is done).
 * This class delegates the work to an internal {@link MaxHeap}; if a different
 * structure (e.g. a sorted list) were used instead of a heap, only this class would change.
 *
 * <pre>
 * enqueue          O(log n)
 * dequeue          O(log n)
 * peek             O(1)
 * remove(id)       O(n)  (heap search O(n) + removal O(log n))
 * toSortedArray    O(n log n)  (heap sort on a copy, the queue is not modified)
 * </pre>
 */
public class PriorityQueue {
    private final MaxHeap<Task> heap;
    private final Comparator<Task> comparator;

    /** Default ordering: priority > deadline > ID. */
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

    /** Removes and returns the highest-priority task, or null if the queue is empty. */
    public Task dequeue() {
        return heap.isEmpty() ? null : heap.extractMax();
    }

    /** Returns the highest-priority task without removing it, or null if the queue is empty. */
    public Task peek() {
        return heap.isEmpty() ? null : heap.peek();
    }

    /** Removes the task with the given ID from the queue. Returns null if not found. */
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

    /** A copy of the queue sorted by the default ordering. */
    public Task[] toSortedArray() {
        return toSortedArray(comparator);
    }

    /** A copy of the queue sorted by another criterion (e.g. by deadline). */
    public Task[] toSortedArray(Comparator<Task> order) {
        Task[] copy = heap.toArray(Task[]::new);
        MaxHeap.heapSort(copy, order);
        return copy;
    }
}
