package taskmanager;

import java.time.LocalDate;
import java.util.Scanner;

import taskmanager.model.Priority;
import taskmanager.service.TaskManager;
import taskmanager.ui.ConsoleMenu;

/**
 * Entry point.
 * <pre>
 *   java -cp out taskmanager.Main          # starts empty
 *   java -cp out taskmanager.Main --demo   # starts with sample tasks
 * </pre>
 */
public class Main {

    public static void main(String[] args) {
        TaskManager manager = new TaskManager();
        for (String arg : args) {
            if (arg.equals("--demo")) {
                seedDemoData(manager);
            }
        }
        new ConsoleMenu(manager, new Scanner(System.in)).run();
    }

    private static void seedDemoData(TaskManager m) {
        LocalDate today = LocalDate.now();
        m.createTask("Data Structures project report", "Add the Big-O table", Priority.HIGH, today.plusDays(5));
        m.createTask("Server is down - fix ASAP", "Check the production logs", Priority.CRITICAL, today.plusDays(1));
        m.createTask("Return library book", "Main library", Priority.LOW, today.plusDays(10));
        m.createTask("Algorithms homework", "Implement Dijkstra", Priority.HIGH, today.plusDays(2));
        m.createTask("Grocery shopping", "", Priority.MEDIUM, today.plusDays(1));
        m.createTask("Study for midterm", "Heaps and hash tables", Priority.CRITICAL, today.plusDays(3));
        m.createTask("Clean the room", "", Priority.LOW, today.plusDays(4));
    }
}
