package taskmanager.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import taskmanager.model.Priority;
import taskmanager.model.Task;
import taskmanager.service.TaskManager;

/**
 * Console interface driven by a numbered menu. Responsible only for input/output;
 * all business logic lives in {@link TaskManager}.
 */
public class ConsoleMenu {
    private static final DateTimeFormatter DOTTED_DATE = DateTimeFormatter.ofPattern("d.M.yyyy");
    private static final String LINE = "-".repeat(72);

    private final TaskManager manager;
    private final Scanner in;
    private boolean running = true;

    public ConsoleMenu(TaskManager manager, Scanner in) {
        this.manager = manager;
        this.in = in;
    }

    public void run() {
        System.out.println("=== Priority-Based Task Manager ===");
        while (running) {
            printMenu();
            String choice = prompt("Your choice");
            if (choice == null) {           // EOF (e.g. input file ended)
                break;
            }
            System.out.println();
            try {
                handle(choice.trim());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Error: " + e.getMessage());
            }
            System.out.println();
            if (running && !askToContinue()) {
                running = false;
            }
        }
        System.out.println("Goodbye!");
    }

    /**
     * Control panel shown after each operation: asks whether the user wants to
     * perform another operation. Returns true for "yes" (show the menu again),
     * false for "no"/"exit" or end of input.
     */
    private boolean askToContinue() {
        System.out.println(LINE);
        System.out.println("Would you like to perform another operation?");
        System.out.println("  y) Yes, show the menu");
        System.out.println("  n) No, exit");
        while (true) {
            String answer = prompt("Your choice (y/n)");
            if (answer == null) {           // EOF
                return false;
            }
            switch (answer.trim().toLowerCase()) {
                case "y": case "yes":
                    System.out.println();
                    return true;
                case "n": case "no": case "exit": case "0":
                    return false;
                default:
                    System.out.println("  Please enter 'y' or 'n'.");
            }
        }
    }

    private void printMenu() {
        System.out.println(LINE);
        System.out.printf("Active tasks: %d | Completed: %d%n", manager.activeCount(), manager.completedCount());
        System.out.println(LINE);
        System.out.println(" 1) Create a new task");
        System.out.println(" 2) List tasks");
        System.out.println(" 3) Show highest-priority task");
        System.out.println(" 4) Search task by ID");
        System.out.println(" 5) Update a task");
        System.out.println(" 6) Delete a task");
        System.out.println(" 7) Mark a task as completed");
        System.out.println(" 8) Complete highest-priority task");
        System.out.println(" 9) Completed task history");
        System.out.println("10) Sort by priority + deadline");
        System.out.println("11) Sort by deadline + priority");
        System.out.println(" 0) Exit");
    }

    private void handle(String choice) {
        switch (choice) {
            case "1": createTask(); break;
            case "2": printTable("Active tasks (by ID)", manager.listTasks()); break;
            case "3": showHighestPriority(); break;
            case "4": searchTask(); break;
            case "5": updateTask(); break;
            case "6": deleteTask(); break;
            case "7": completeTask(); break;
            case "8": completeHighestPriority(); break;
            case "9": printTable("Completed tasks (newest to oldest)", manager.getCompletedHistory()); break;
            case "10": printTable("By priority + deadline", manager.getTasksSortedByPriority()); break;
            case "11": printTable("By deadline + priority", manager.getTasksSortedByDeadline()); break;
            case "0": running = false; break;
            default: System.out.println("Invalid choice: " + choice);
        }
    }

    // ------------------------------------------------------------------
    // Menu actions
    // ------------------------------------------------------------------

    private void createTask() {
        String title = promptRequired("Title");
        String description = prompt("Description (optional)");
        Priority priority = readPriority("Priority [1=Low 2=Medium 3=High 4=Critical]", false);
        LocalDate deadline = readDate("Deadline (yyyy-MM-dd or dd.MM.yyyy)", false);
        Task task = manager.createTask(title, description, priority, deadline);
        System.out.println("Task created:");
        System.out.println(task.toDetailString());
    }

    private void showHighestPriority() {
        Task top = manager.peekHighestPriority();
        if (top == null) {
            System.out.println("No active tasks.");
        } else {
            System.out.println("Highest-priority task:");
            System.out.println(top.toDetailString());
        }
    }

    private void searchTask() {
        int id = readId();
        Task task = manager.findTask(id);
        System.out.println(task == null ? "Task not found: #" + id : task.toDetailString());
    }

    private void updateTask() {
        int id = readId();
        Task task = manager.findTask(id);
        if (task == null) {
            throw new IllegalArgumentException("Task not found: #" + id);
        }
        System.out.println(task.toDetailString());
        System.out.println("(Leave a field empty and press Enter to keep its current value)");
        String title = emptyToNull(prompt("New title"));
        String description = emptyToNull(prompt("New description"));
        Priority priority = readPriority("New priority [1-4]", true);
        LocalDate deadline = readDate("New deadline", true);
        Task updated = manager.updateTask(id, title, description, priority, deadline);
        System.out.println("Task updated:");
        System.out.println(updated.toDetailString());
    }

    private void deleteTask() {
        int id = readId();
        Task removed = manager.deleteTask(id);
        System.out.println("Deleted: #" + removed.getId() + " " + removed.getTitle());
    }

    private void completeTask() {
        int id = readId();
        Task done = manager.completeTask(id);
        System.out.println("Completed: #" + done.getId() + " " + done.getTitle());
    }

    private void completeHighestPriority() {
        Task done = manager.completeHighestPriority();
        System.out.println(done == null
                ? "No active tasks."
                : "Completed: #" + done.getId() + " " + done.getTitle() + " [" + done.getPriority() + "]");
    }

    private void printTable(String header, Task[] tasks) {
        System.out.println(header + " — " + tasks.length + (tasks.length == 1 ? " task" : " tasks"));
        if (tasks.length == 0) {
            System.out.println("(empty)");
            return;
        }
        System.out.println(Task.rowHeader());
        System.out.println(LINE);
        for (Task t : tasks) {
            System.out.println(t.toRow());
        }
    }

    // ------------------------------------------------------------------
    // Input helpers
    // ------------------------------------------------------------------

    /** Reads a line; returns null on EOF and stops the menu. */
    private String prompt(String label) {
        System.out.print(label + ": ");
        if (!in.hasNextLine()) {
            running = false;
            return null;
        }
        return in.nextLine();
    }

    private String promptRequired(String label) {
        while (true) {
            String s = prompt(label);
            if (s == null) {
                throw new IllegalStateException("Input ended");
            }
            if (!s.isBlank()) {
                return s.trim();
            }
            System.out.println("  This field cannot be empty.");
        }
    }

    private int readId() {
        while (true) {
            String s = promptRequired("Task ID");
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("  Please enter a valid number.");
            }
        }
    }

    /** If optional=true, empty input returns null ("keep current value" when updating). */
    private Priority readPriority(String label, boolean optional) {
        while (true) {
            String s = optional ? prompt(label) : promptRequired(label);
            if (s == null) {
                throw new IllegalStateException("Input ended");
            }
            if (optional && s.isBlank()) {
                return null;
            }
            try {
                return Priority.parse(s);
            } catch (IllegalArgumentException e) {
                System.out.println("  " + e.getMessage());
            }
        }
    }

    private LocalDate readDate(String label, boolean optional) {
        while (true) {
            String s = optional ? prompt(label) : promptRequired(label);
            if (s == null) {
                throw new IllegalStateException("Input ended");
            }
            if (optional && s.isBlank()) {
                return null;
            }
            try {
                LocalDate date = parseDate(s.trim());
                if (date.isBefore(LocalDate.now())) {
                    System.out.println("  Warning: the deadline is in the past.");
                }
                return date;
            } catch (DateTimeParseException e) {
                System.out.println("  Invalid date. Example: 2026-12-31 or 31.12.2026");
            }
        }
    }

    private static LocalDate parseDate(String s) {
        return s.contains(".") ? LocalDate.parse(s, DOTTED_DATE) : LocalDate.parse(s);
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
