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
 * Application business logic. Manages three data structures together, consistently:
 *
 * <pre>
 *   TaskHashMap activeTasks  : O(1) access by ID          (active tasks)
 *   PriorityQueue queue      : O(1) access to top priority (active tasks, heap)
 *   CompletedTaskList history: completed tasks             (linked list)
 * </pre>
 *
 * Invariant: every active task is in both {@code activeTasks} and {@code queue};
 * a completed task is only in {@code history}.
 * Independent of the UI layer; throws {@link IllegalArgumentException} on invalid input.
 */
public class TaskManager {
    private final TaskHashMap activeTasks = new TaskHashMap();
    private final PriorityQueue queue = new PriorityQueue();
    private final CompletedTaskList history = new CompletedTaskList();
    private int nextId = 1;

    /** Creates a new task. O(log n) — hash put O(1) + heap insert O(log n). */
    public Task createTask(String title, String description, Priority priority, LocalDate deadline) {
        Task task = new Task(nextId, title, description, priority, deadline);
        nextId++;
        activeTasks.put(task.getId(), task);
        queue.enqueue(task);
        return task;
    }

    /**
     * Search by ID. Looks in active tasks first (hash map, O(1)); if not found,
     * searches the history (linked list, O(n)). Returns null if found in neither.
     */
    public Task findTask(int id) {
        Task task = activeTasks.get(id);
        return task != null ? task : history.findById(id);
    }

    /** Highest-priority active task (without removing it). O(1). Null if there are no tasks. */
    public Task peekHighestPriority() {
        return queue.peek();
    }

    /**
     * Updates a task. Fields passed as {@code null} are left unchanged.
     * If the priority or deadline changes, the task is removed from the heap and
     * re-inserted so the heap property is preserved. O(n) (heap search), otherwise O(1).
     */
    public Task updateTask(int id, String title, String description, Priority priority, LocalDate deadline) {
        Task task = requireActive(id);

        boolean orderChanges = (priority != null && priority != task.getPriority())
                || (deadline != null && !deadline.equals(task.getDeadline()));

        // Modifying an element in place inside the heap would break the heap property;
        // so remove it first, change it, then insert it again.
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
     * Deletes a task. Active tasks are removed from the hash map + heap; completed ones
     * from the history. Throws {@link IllegalArgumentException} if not found.
     */
    public Task deleteTask(int id) {
        Task task = activeTasks.remove(id);
        if (task != null) {
            queue.remove(id);
            return task;
        }
        task = history.removeById(id);
        if (task == null) {
            throw new IllegalArgumentException("Task not found: #" + id);
        }
        return task;
    }

    /** Marks a task as completed and moves it to the front of the history. */
    public Task completeTask(int id) {
        Task task = requireActive(id);
        activeTasks.remove(id);
        queue.remove(id);
        task.markCompleted();
        history.addFirst(task);
        return task;
    }

    /** Completes the highest-priority task (dequeue). Null if there are no tasks. O(log n) */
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

    /** Active tasks in creation (ID) order. */
    public Task[] listTasks() {
        Task[] tasks = activeTasks.values();
        MaxHeap.heapSort(tasks, TaskComparators.BY_ID);
        return tasks;
    }

    /** Active tasks: priority first, then deadline. O(n log n) */
    public Task[] getTasksSortedByPriority() {
        return queue.toSortedArray();
    }

    /** Active tasks: deadline first, then priority. O(n log n) */
    public Task[] getTasksSortedByDeadline() {
        return queue.toSortedArray(TaskComparators.BY_DEADLINE_THEN_PRIORITY);
    }

    /** Completed tasks, newest to oldest. */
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
                throw new IllegalArgumentException("Task #" + id + " is already completed");
            }
            throw new IllegalArgumentException("Active task not found: #" + id);
        }
        return task;
    }
}
