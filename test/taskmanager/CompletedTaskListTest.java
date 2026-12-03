package taskmanager;

import static taskmanager.TestRunner.*;

import java.time.LocalDate;

import taskmanager.ds.CompletedTaskList;
import taskmanager.model.Priority;
import taskmanager.model.Task;

final class CompletedTaskListTest {

    private static Task task(int id) {
        return new Task(id, "T" + id, "", Priority.LOW, LocalDate.of(2027, 1, 1));
    }

    private static void assertOrder(CompletedTaskList list, int... ids) {
        Task[] arr = list.toArray();
        assertEquals(ids.length, arr.length);
        for (int i = 0; i < ids.length; i++) {
            assertEquals(ids[i], arr[i].getId());
        }
    }

    static void run() {
        suite("CompletedTaskList");

        test("boş liste", () -> {
            CompletedTaskList l = new CompletedTaskList();
            assertTrue(l.isEmpty(), "boş olmalı");
            assertNull(l.getFirst());
            assertNull(l.getLast());
            assertNull(l.removeById(1));
        });

        test("addFirst en yeniyi başa koyar", () -> {
            CompletedTaskList l = new CompletedTaskList();
            l.addFirst(task(1));
            l.addFirst(task(2));
            l.addFirst(task(3));
            assertOrder(l, 3, 2, 1);
            assertEquals(1, l.getLast().getId());
        });

        test("addLast sona ekler", () -> {
            CompletedTaskList l = new CompletedTaskList();
            l.addLast(task(2));
            l.addFirst(task(1));
            l.addLast(task(3));
            assertOrder(l, 1, 2, 3);
        });

        test("removeById: baş, orta, son ve tail güncellenmesi", () -> {
            CompletedTaskList l = new CompletedTaskList();
            for (int i = 1; i <= 5; i++) {
                l.addLast(task(i));
            }
            assertEquals(1, l.removeById(1).getId());   // baş
            assertOrder(l, 2, 3, 4, 5);
            assertEquals(3, l.removeById(3).getId());   // orta
            assertOrder(l, 2, 4, 5);
            assertEquals(5, l.removeById(5).getId());   // son
            assertOrder(l, 2, 4);
            assertEquals(4, l.getLast().getId());
            l.addLast(task(6));                          // tail doğruysa sona eklenir
            assertOrder(l, 2, 4, 6);
        });

        test("tek elemanı silince head ve tail null olur", () -> {
            CompletedTaskList l = new CompletedTaskList();
            l.addFirst(task(1));
            l.removeById(1);
            assertTrue(l.isEmpty(), "boş olmalı");
            assertNull(l.getFirst());
            assertNull(l.getLast());
            l.addLast(task(2));
            assertOrder(l, 2);
        });

        test("findById", () -> {
            CompletedTaskList l = new CompletedTaskList();
            l.addFirst(task(10));
            l.addFirst(task(20));
            assertEquals(10, l.findById(10).getId());
            assertNull(l.findById(30));
        });
    }
}
