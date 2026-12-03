package taskmanager.ds;

import taskmanager.model.Task;

/**
 * Tamamlanan görevlerin geçmişini tutan <b>singly linked list</b>.
 * <p>
 * Yeni tamamlanan görev listenin başına eklenir; böylece geçmiş
 * "en yeniden en eskiye" sıralı tutulur ve ekleme O(1) olur.
 * {@code tail} referansı sayesinde sona ekleme de O(1)'dir.
 *
 * <pre>
 * head -> [#7] -> [#3] -> [#5] -> null
 *                          ^ tail
 *
 * addFirst / addLast   O(1)
 * getFirst             O(1)
 * findById             O(n)
 * removeById           O(n)
 * toArray              O(n)
 * </pre>
 */
public class CompletedTaskList {

    private static final class Node {
        final Task task;
        Node next;

        Node(Task task, Node next) {
            this.task = task;
            this.next = next;
        }
    }

    private Node head;
    private Node tail;
    private int size;

    /** Başa ekler (en yeni tamamlanan görev). O(1) */
    public void addFirst(Task task) {
        requireNonNull(task);
        head = new Node(task, head);
        if (tail == null) {
            tail = head;
        }
        size++;
    }

    /** Sona ekler. O(1) */
    public void addLast(Task task) {
        requireNonNull(task);
        Node node = new Node(task, null);
        if (tail == null) {
            head = tail = node;
        } else {
            tail.next = node;
            tail = node;
        }
        size++;
    }

    /** En son eklenen (baştaki) görev; liste boşsa null. */
    public Task getFirst() {
        return head == null ? null : head.task;
    }

    public Task getLast() {
        return tail == null ? null : tail.task;
    }

    /** Doğrusal arama. O(n) */
    public Task findById(int id) {
        for (Node n = head; n != null; n = n.next) {
            if (n.task.getId() == id) {
                return n.task;
            }
        }
        return null;
    }

    /** ID'ye göre siler ve silinen görevi döndürür; yoksa null. O(n) */
    public Task removeById(int id) {
        Node prev = null;
        for (Node n = head; n != null; prev = n, n = n.next) {
            if (n.task.getId() == id) {
                if (prev == null) {
                    head = n.next;           // baştan silme
                } else {
                    prev.next = n.next;      // ortadan/sondan silme
                }
                if (n == tail) {
                    tail = prev;             // son düğüm silindiyse tail geri çekilir
                }
                size--;
                return n.task;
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

    /** Baştan sona (en yeniden en eskiye) dizi. O(n) */
    public Task[] toArray() {
        Task[] result = new Task[size];
        int i = 0;
        for (Node n = head; n != null; n = n.next) {
            result[i++] = n.task;
        }
        return result;
    }

    private static void requireNonNull(Task task) {
        if (task == null) {
            throw new IllegalArgumentException("Null görev eklenemez");
        }
    }
}
