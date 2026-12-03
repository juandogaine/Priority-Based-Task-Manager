package taskmanager.service;

import java.time.LocalDate;

import taskmanager.ds.CompletedTaskList;
import taskmanager.ds.MaxHeap;
import taskmanager.ds.PriorityQueue;
import taskmanager.ds.TaskHashMap;
import taskmanager.model.Priority;
import taskmanager.model.Task;
import taskmanager.model.TaskComparators;

/**
 * Uygulamanın iş mantığı. Üç veri yapısını birlikte, tutarlı biçimde yönetir:
 *
 * <pre>
 *   TaskHashMap activeTasks  : ID ile O(1) erişim       (aktif görevler)
 *   PriorityQueue queue      : en öncelikli göreve O(1)  (aktif görevler, heap)
 *   CompletedTaskList history: tamamlanan görevler       (linked list)
 * </pre>
 *
 * Değişmez (invariant): Aktif her görev hem {@code activeTasks}'ta hem {@code queue}'da
 * bulunur; tamamlanan görev ise yalnızca {@code history}'dedir.
 * UI katmanından bağımsızdır; hatalı girişlerde {@link IllegalArgumentException} fırlatır.
 */
public class TaskManager {
    private final TaskHashMap activeTasks = new TaskHashMap();
    private final PriorityQueue queue = new PriorityQueue();
    private final CompletedTaskList history = new CompletedTaskList();
    private int nextId = 1;

    /** Yeni görev oluşturur. O(log n) — hash put O(1) + heap insert O(log n). */
    public Task createTask(String title, String description, Priority priority, LocalDate deadline) {
        Task task = new Task(nextId, title, description, priority, deadline);
        nextId++;
        activeTasks.put(task.getId(), task);
        queue.enqueue(task);
        return task;
    }

    /**
     * ID ile arama. Önce aktif görevlerde (hash map, O(1)), bulunamazsa
     * geçmişte (linked list, O(n)) arar. Hiçbirinde yoksa null.
     */
    public Task findTask(int id) {
        Task task = activeTasks.get(id);
        return task != null ? task : history.findById(id);
    }

    /** En yüksek öncelikli aktif görev (silmeden). O(1). Görev yoksa null. */
    public Task peekHighestPriority() {
        return queue.peek();
    }

    /**
     * Görevi günceller. {@code null} geçilen alanlar değiştirilmez.
     * Öncelik veya son tarih değişirse görev heap'ten çıkarılıp yeniden eklenir
     * ki heap özelliği bozulmasın. O(n) (heap'te arama), aksi halde O(1).
     */
    public Task updateTask(int id, String title, String description, Priority priority, LocalDate deadline) {
        Task task = requireActive(id);

        boolean orderChanges = (priority != null && priority != task.getPriority())
                || (deadline != null && !deadline.equals(task.getDeadline()));

        // Heap içindeki elemanı yerinde değiştirmek heap özelliğini bozar;
        // bu yüzden önce çıkar, değiştir, sonra tekrar ekle.
        if (orderChanges) {
            queue.remove(id);
        }
        try {
            if (title != null) {
                task.setTitle(title);
            }
            if (description != null) {
                task.setDescription(description);
            }
            if (priority != null) {
                task.setPriority(priority);
            }
            if (deadline != null) {
                task.setDeadline(deadline);
            }
        } finally {
            if (orderChanges) {
                queue.enqueue(task);
            }
        }
        return task;
    }

    /**
     * Görevi siler. Aktifse hash map + heap'ten, tamamlanmışsa geçmişten silinir.
     * Bulunamazsa {@link IllegalArgumentException}.
     */
    public Task deleteTask(int id) {
        Task task = activeTasks.remove(id);
        if (task != null) {
            queue.remove(id);
            return task;
        }
        task = history.removeById(id);
        if (task == null) {
            throw new IllegalArgumentException("Görev bulunamadı: #" + id);
        }
        return task;
    }

    /** Görevi tamamlandı olarak işaretler ve geçmişin başına taşır. */
    public Task completeTask(int id) {
        Task task = requireActive(id);
        activeTasks.remove(id);
        queue.remove(id);
        task.markCompleted();
        history.addFirst(task);
        return task;
    }

    /** En yüksek öncelikli görevi tamamlar (kuyruktan dequeue). Görev yoksa null. O(log n) */
    public Task completeHighestPriority() {
        Task task = queue.dequeue();
        if (task == null) {
            return null;
        }
        activeTasks.remove(task.getId());
        task.markCompleted();
        history.addFirst(task);
        return task;
    }

    /** Aktif görevler, oluşturulma (ID) sırasına göre. */
    public Task[] listTasks() {
        Task[] tasks = activeTasks.values();
        MaxHeap.heapSort(tasks, TaskComparators.BY_ID);
        return tasks;
    }

    /** Aktif görevler: önce öncelik, sonra son tarih. O(n log n) */
    public Task[] getTasksSortedByPriority() {
        return queue.toSortedArray();
    }

    /** Aktif görevler: önce son tarih, sonra öncelik. O(n log n) */
    public Task[] getTasksSortedByDeadline() {
        return queue.toSortedArray(TaskComparators.BY_DEADLINE_THEN_PRIORITY);
    }

    /** Tamamlanan görevler, en yeniden en eskiye. */
    public Task[] getCompletedHistory() {
        return history.toArray();
    }

    public int activeCount() {
        return activeTasks.size();
    }

    public int completedCount() {
        return history.size();
    }

    private Task requireActive(int id) {
        Task task = activeTasks.get(id);
        if (task == null) {
            if (history.findById(id) != null) {
                throw new IllegalArgumentException("Görev #" + id + " zaten tamamlanmış");
            }
            throw new IllegalArgumentException("Aktif görev bulunamadı: #" + id);
        }
        return task;
    }
}
