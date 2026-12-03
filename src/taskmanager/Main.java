package taskmanager;

import java.time.LocalDate;
import java.util.Scanner;

import taskmanager.model.Priority;
import taskmanager.service.TaskManager;
import taskmanager.ui.ConsoleMenu;

/**
 * Giriş noktası.
 * <pre>
 *   java -cp out taskmanager.Main          # boş başlar
 *   java -cp out taskmanager.Main --demo   # örnek görevlerle başlar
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
        m.createTask("Veri Yapıları proje raporu", "Big-O tablosunu ekle", Priority.HIGH, today.plusDays(5));
        m.createTask("Sunucu çöktü - acil düzelt", "Production log'larını incele", Priority.CRITICAL, today.plusDays(1));
        m.createTask("Kitap iade et", "Kütüphane", Priority.LOW, today.plusDays(10));
        m.createTask("Algoritma ödevi", "Dijkstra implementasyonu", Priority.HIGH, today.plusDays(2));
        m.createTask("Market alışverişi", "", Priority.MEDIUM, today.plusDays(1));
        m.createTask("Vize çalışması", "Heap ve Hash Table konuları", Priority.CRITICAL, today.plusDays(3));
        m.createTask("Odayı topla", "", Priority.LOW, today.plusDays(4));
    }
}
