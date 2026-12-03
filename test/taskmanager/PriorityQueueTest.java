package taskmanager;

import static taskmanager.TestRunner.*;

import java.time.LocalDate;

import taskmanager.ds.PriorityQueue;
import taskmanager.model.Priority;
import taskmanager.model.Task;
import taskmanager.model.TaskComparators;

final class PriorityQueueTest {
    private static final LocalDate D = LocalDate.of(2027, 1, 10);

    private static Task task(int id, Priority p, LocalDate deadline) {
        return new Task(id, "T" + id, "", p, deadline);
    }

    static void run() {
        suite("PriorityQueue");

        test("empty queue: peek/dequeue return null", () -> {
            PriorityQueue q = new PriorityQueue();
            assertNull(q.peek());
            assertNull(q.dequeue());
        });

        test("priority first, then earlier deadline, then smaller ID", () -> {
            PriorityQueue q = new PriorityQueue();
            q.enqueue(task(1, Priority.HIGH, D.plusDays(5)));
            q.enqueue(task(2, Priority.CRITICAL, D.plusDays(9)));
            q.enqueue(task(3, Priority.HIGH, D.plusDays(1)));
            q.enqueue(task(4, Priority.LOW, D));
            q.enqueue(task(5, Priority.HIGH, D.plusDays(1)));
            int[] expected = {2, 3, 5, 1, 4};
            for (int id : expected) {
                assertEquals(id, q.dequeue().getId());
            }
        });

        test("remove(id) and contains", () -> {
            PriorityQueue q = new PriorityQueue();
            q.enqueue(task(1, Priority.CRITICAL, D));
            q.enqueue(task(2, Priority.MEDIUM, D));
            assertEquals(1, q.remove(1).getId());
            assertTrue(!q.contains(1), "removed task must not be in the queue");
            assertEquals(2, q.peek().getId());
            assertNull(q.remove(99));
        });

        test("toSortedArray does not modify the queue and supports other orderings", () -> {
            PriorityQueue q = new PriorityQueue();
            q.enqueue(task(1, Priority.CRITICAL, D.plusDays(7)));
            q.enqueue(task(2, Priority.LOW, D.plusDays(1)));
            q.enqueue(task(3, Priority.MEDIUM, D.plusDays(3)));

            Task[] byPriority = q.toSortedArray();
            assertEquals(1, byPriority[0].getId());
            assertEquals(3, byPriority[1].getId());
            assertEquals(2, byPriority[2].getId());

            Task[] byDeadline = q.toSortedArray(TaskComparators.BY_DEADLINE_THEN_PRIORITY);
            assertEquals(2, byDeadline[0].getId());
            assertEquals(3, byDeadline[1].getId());
            assertEquals(1, byDeadline[2].getId());

            assertEquals(3, q.size());
            assertEquals(1, q.peek().getId());
        });
    }
}
