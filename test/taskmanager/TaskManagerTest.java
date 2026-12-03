package taskmanager;

import static taskmanager.TestRunner.*;

import java.time.LocalDate;

import taskmanager.model.Priority;
import taskmanager.model.Task;
import taskmanager.service.TaskManager;

final class TaskManagerTest {
    private static final LocalDate D = LocalDate.of(2027, 3, 1);

    static void run() {
        suite("TaskManager (end-to-end)");

        test("createTask assigns increasing IDs, findTask finds them", () -> {
            TaskManager m = new TaskManager();
            Task a = m.createTask("A", "desc", Priority.LOW, D);
            Task b = m.createTask("B", null, Priority.HIGH, D);
            assertEquals(1, a.getId());
            assertEquals(2, b.getId());
            assertSame(b, m.findTask(2));
            assertEquals("", b.getDescription());
            assertNull(m.findTask(99));
            assertEquals(2, m.activeCount());
        });

        test("invalid input is rejected", () -> {
            TaskManager m = new TaskManager();
            assertThrows(IllegalArgumentException.class, () -> m.createTask("  ", "", Priority.LOW, D));
            assertThrows(IllegalArgumentException.class, () -> m.createTask("X", "", null, D));
            assertThrows(IllegalArgumentException.class, () -> m.createTask("X", "", Priority.LOW, null));
            assertEquals(0, m.activeCount());
        });

        test("peekHighestPriority considers priority and deadline", () -> {
            TaskManager m = new TaskManager();
            assertNull(m.peekHighestPriority());
            m.createTask("low", "", Priority.LOW, D);
            m.createTask("critical-late", "", Priority.CRITICAL, D.plusDays(10));
            Task urgent = m.createTask("critical-early", "", Priority.CRITICAL, D.plusDays(1));
            assertSame(urgent, m.peekHighestPriority());
        });

        test("updating priority changes the heap order", () -> {
            TaskManager m = new TaskManager();
            Task a = m.createTask("A", "", Priority.HIGH, D);
            Task b = m.createTask("B", "", Priority.LOW, D);
            assertSame(a, m.peekHighestPriority());
            m.updateTask(b.getId(), null, null, Priority.CRITICAL, null);
            assertSame(b, m.peekHighestPriority());
            m.updateTask(b.getId(), "B2", "new", Priority.LOW, D.plusDays(3));
            assertSame(a, m.peekHighestPriority());
            assertEquals("B2", b.getTitle());
            assertEquals("new", b.getDescription());
            assertEquals(D.plusDays(3), b.getDeadline());
        });

        test("updating deadline changes the order for equal priorities", () -> {
            TaskManager m = new TaskManager();
            Task a = m.createTask("A", "", Priority.MEDIUM, D);
            Task b = m.createTask("B", "", Priority.MEDIUM, D.plusDays(5));
            assertSame(a, m.peekHighestPriority());
            m.updateTask(b.getId(), null, null, null, D.minusDays(1));
            assertSame(b, m.peekHighestPriority());
        });

        test("completeTask: removed from active tasks, added to the front of history", () -> {
            TaskManager m = new TaskManager();
            Task a = m.createTask("A", "", Priority.CRITICAL, D);
            Task b = m.createTask("B", "", Priority.LOW, D);
            m.completeTask(a.getId());
            assertTrue(a.isCompleted(), "should be completed");
            assertEquals(1, m.activeCount());
            assertSame(b, m.peekHighestPriority());
            m.completeTask(b.getId());
            Task[] history = m.getCompletedHistory();
            assertEquals(2, history.length);
            assertSame(b, history[0]);   // newest first
            assertSame(a, history[1]);
            assertSame(a, m.findTask(a.getId()));   // history is searchable too
            assertNull(m.peekHighestPriority());
        });

        test("completed task cannot be completed/updated again", () -> {
            TaskManager m = new TaskManager();
            Task a = m.createTask("A", "", Priority.LOW, D);
            m.completeTask(a.getId());
            assertThrows(IllegalArgumentException.class, () -> m.completeTask(a.getId()));
            assertThrows(IllegalArgumentException.class, () -> m.updateTask(a.getId(), "x", null, null, null));
        });

        test("completeHighestPriority completes the top task", () -> {
            TaskManager m = new TaskManager();
            m.createTask("A", "", Priority.MEDIUM, D);
            Task c = m.createTask("C", "", Priority.CRITICAL, D);
            assertSame(c, m.completeHighestPriority());
            assertTrue(c.isCompleted(), "should be marked as completed");
            assertEquals(1, m.activeCount());
            assertEquals(1, m.completedCount());
        });

        test("deleteTask: active task, completed task, missing ID", () -> {
            TaskManager m = new TaskManager();
            Task a = m.createTask("A", "", Priority.CRITICAL, D);
            Task b = m.createTask("B", "", Priority.LOW, D);
            m.deleteTask(a.getId());
            assertNull(m.findTask(a.getId()));
            assertSame(b, m.peekHighestPriority());
            m.completeTask(b.getId());
            m.deleteTask(b.getId());
            assertEquals(0, m.completedCount());
            assertThrows(IllegalArgumentException.class, () -> m.deleteTask(42));
        });

        test("listing and sorting", () -> {
            TaskManager m = new TaskManager();
            m.createTask("1", "", Priority.LOW, D.plusDays(1));
            m.createTask("2", "", Priority.CRITICAL, D.plusDays(9));
            m.createTask("3", "", Priority.HIGH, D.plusDays(3));
            m.createTask("4", "", Priority.HIGH, D.plusDays(2));

            Task[] byId = m.listTasks();
            for (int i = 0; i < byId.length; i++) {
                assertEquals(i + 1, byId[i].getId());
            }

            Task[] byPriority = m.getTasksSortedByPriority();
            int[] expectedP = {2, 4, 3, 1};
            for (int i = 0; i < expectedP.length; i++) {
                assertEquals(expectedP[i], byPriority[i].getId());
            }

            Task[] byDeadline = m.getTasksSortedByDeadline();
            int[] expectedD = {1, 4, 3, 2};
            for (int i = 0; i < expectedD.length; i++) {
                assertEquals(expectedD[i], byDeadline[i].getId());
            }
            assertEquals(4, m.activeCount());   // sorting does not consume the queue
        });
    }
}
