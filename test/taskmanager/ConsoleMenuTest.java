package taskmanager;

import static taskmanager.TestRunner.*;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.Scanner;

import taskmanager.model.Priority;
import taskmanager.model.Task;
import taskmanager.service.TaskManager;
import taskmanager.ui.ConsoleMenu;

final class ConsoleMenuTest {
    private static final LocalDate D = LocalDate.of(2027, 3, 1);

    static void run() {
        suite("ConsoleMenu (scripted input)");

        test("updating a completed task fails before any field is asked", () -> {
            TaskManager m = new TaskManager();
            Task t = m.createTask("Done already", "", Priority.HIGH, D);
            m.completeTask(t.getId());

            // menu 5 (update) -> task ID -> "n" (do not continue)
            String out = runMenu(m, "5\n" + t.getId() + "\nn\n");

            assertTrue(out.contains("Error: Task #" + t.getId() + " is already completed"),
                    "expected the 'already completed' error, output was:\n" + out);
            assertTrue(!out.contains("New title"), "title should not be asked, output was:\n" + out);
            assertTrue(!out.contains("New priority"), "priority should not be asked, output was:\n" + out);
        });

        test("updating an active task still asks for the fields", () -> {
            TaskManager m = new TaskManager();
            Task t = m.createTask("Old", "", Priority.LOW, D);

            // ID -> new title -> keep description -> priority 4 -> keep deadline -> "n"
            String out = runMenu(m, "5\n" + t.getId() + "\nNew\n\n4\n\nn\n");

            assertTrue(out.contains("New title"), "title should be asked");
            assertTrue(out.contains("Task updated:"), "update should succeed, output was:\n" + out);
            assertEquals("New", t.getTitle());
            assertEquals(Priority.CRITICAL, t.getPriority());
        });
    }

    /** Runs the menu with the given input and returns everything it printed. */
    private static String runMenu(TaskManager manager, String input) {
        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            new ConsoleMenu(manager, new Scanner(input)).run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString(StandardCharsets.UTF_8);
    }
}
