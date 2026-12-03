package taskmanager;

import java.awt.GraphicsEnvironment;
import java.time.LocalDate;
import java.util.Scanner;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import taskmanager.model.Priority;
import taskmanager.service.TaskManager;
import taskmanager.ui.ConsoleMenu;
import taskmanager.ui.gui.MainWindow;

/**
 * Entry point.
 * <pre>
 *   java -cp out taskmanager.Main                    # desktop GUI (Swing)
 *   java -cp out taskmanager.Main --demo             # GUI with sample tasks
 *   java -cp out taskmanager.Main --console [--demo] # console menu
 * </pre>
 * If no display is available (headless environment), the console menu is used.
 */
public class Main {

    public static void main(String[] args) {
        boolean demo = false;
        boolean console = false;
        for (String arg : args) {
            if (arg.equals("--demo")) {
                demo = true;
            } else if (arg.equals("--console")) {
                console = true;
            }
        }

        TaskManager manager = new TaskManager();
        if (demo) {
            seedDemoData(manager);
        }

        if (console || GraphicsEnvironment.isHeadless()) {
            new ConsoleMenu(manager, new Scanner(System.in)).run();
        } else {
            startGui(manager);
        }
    }

    private static void startGui(TaskManager manager) {
        System.setProperty("apple.laf.useScreenMenuBar", "true");   // macOS: menu in the top bar
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // fall back to the default look and feel
            }
            new MainWindow(manager).setVisible(true);
        });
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
