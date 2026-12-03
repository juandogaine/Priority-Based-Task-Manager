package taskmanager;

import static taskmanager.TestRunner.*;

import java.time.LocalDate;

import taskmanager.ds.TaskHashMap;
import taskmanager.model.Priority;
import taskmanager.model.Task;

final class TaskHashMapTest {

    private static Task task(int id) {
        return new Task(id, "T" + id, "", Priority.MEDIUM, LocalDate.of(2027, 1, 1));
    }

    static void run() {
        suite("TaskHashMap");

        test("put / get / containsKey", () -> {
            TaskHashMap m = new TaskHashMap();
            Task t = task(7);
            assertNull(m.put(7, t));
            assertSame(t, m.get(7));
            assertTrue(m.containsKey(7), "key should be found");
            assertTrue(!m.containsKey(8), "missing key should not be found");
            assertNull(m.get(8));
            assertEquals(1, m.size());
        });

        test("put with an existing key updates the value, size unchanged", () -> {
            TaskHashMap m = new TaskHashMap();
            Task a = task(1);
            Task b = task(1);
            m.put(1, a);
            assertSame(a, m.put(1, b));
            assertSame(b, m.get(1));
            assertEquals(1, m.size());
        });

        test("remove: existing and missing key", () -> {
            TaskHashMap m = new TaskHashMap();
            m.put(1, task(1));
            m.put(2, task(2));
            assertEquals(1, m.remove(1).getId());
            assertNull(m.get(1));
            assertNull(m.remove(1));
            assertEquals(1, m.size());
        });

        test("colliding keys are kept correctly in a chain (capacity 1)", () -> {
            TaskHashMap m = new TaskHashMap(1);   // everything lands in the same bucket (until rehash)
            for (int i = 1; i <= 5; i++) {
                m.put(i, task(i));
            }
            m.remove(3);                           // remove from the middle of the chain
            for (int i = 1; i <= 5; i++) {
                if (i == 3) {
                    assertNull(m.get(i));
                } else {
                    assertEquals(i, m.get(i).getId());
                }
            }
        });

        test("rehash: all 10,000 elements remain accessible", () -> {
            TaskHashMap m = new TaskHashMap();
            int n = 10_000;
            for (int i = 1; i <= n; i++) {
                m.put(i, task(i));
            }
            assertEquals(n, m.size());
            assertTrue(m.capacity() >= n / 0.75, "capacity should grow according to the load factor");
            for (int i = 1; i <= n; i++) {
                assertEquals(i, m.get(i).getId());
            }
            assertTrue(m.longestChain() <= 8, "distribution should be good, longest chain: " + m.longestChain());
        });

        test("values() returns all values", () -> {
            TaskHashMap m = new TaskHashMap();
            for (int i = 1; i <= 20; i++) {
                m.put(i, task(i));
            }
            Task[] vals = m.values();
            assertEquals(20, vals.length);
            boolean[] seen = new boolean[21];
            for (Task t : vals) {
                seen[t.getId()] = true;
            }
            for (int i = 1; i <= 20; i++) {
                assertTrue(seen[i], "missing value: " + i);
            }
        });
    }
}
