package taskmanager;

import java.util.Objects;

/**
 * Minimal test framework that needs no external library (JUnit).
 * Run with: java -cp out:out-test taskmanager.TestRunner
 */
public final class TestRunner {
    private static int passed = 0;
    private static int failed = 0;

    @FunctionalInterface
    public interface TestBody {
        void run() throws Exception;
    }

    public static void main(String[] args) {
        MaxHeapTest.run();
        PriorityQueueTest.run();
        TaskHashMapTest.run();
        CompletedTaskListTest.run();
        TaskManagerTest.run();
        DateInputTest.run();
        ConsoleMenuTest.run();

        System.out.println();
        System.out.printf("Result: %d passed, %d failed%n", passed, failed);
        System.exit(failed == 0 ? 0 : 1);
    }

    public static void suite(String name) {
        System.out.println();
        System.out.println("== " + name + " ==");
    }

    public static void test(String name, TestBody body) {
        try {
            body.run();
            passed++;
            System.out.println("  PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("  FAIL  " + name + " -> " + t);
        }
    }

    // ---------------- assertions ----------------

    public static void assertEquals(Object expected, Object actual) {
        if (!Objects.equals(expected, actual)) {
            throw new AssertionError("expected <" + expected + "> but was <" + actual + ">");
        }
    }

    public static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    public static void assertNull(Object value) {
        if (value != null) {
            throw new AssertionError("expected null but was <" + value + ">");
        }
    }

    public static void assertSame(Object expected, Object actual) {
        if (expected != actual) {
            throw new AssertionError("expected the same object: <" + expected + "> vs <" + actual + ">");
        }
    }

    public static void assertThrows(Class<? extends Throwable> type, TestBody body) {
        try {
            body.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) {
                return;
            }
            throw new AssertionError("expected " + type.getSimpleName() + " but " + t + " was thrown");
        }
        throw new AssertionError("expected " + type.getSimpleName() + " but nothing was thrown");
    }
}
