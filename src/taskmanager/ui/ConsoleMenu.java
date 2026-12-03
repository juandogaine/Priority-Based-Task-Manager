package taskmanager.ui;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

import taskmanager.model.Priority;
import taskmanager.model.Task;
import taskmanager.service.TaskManager;

/**
 * Numaralı menü ile çalışan konsol arayüzü. Yalnızca girdi/çıktıdan sorumludur;
 * tüm iş mantığı {@link TaskManager}'dadır.
 */
public class ConsoleMenu {
    private static final DateTimeFormatter TR_DATE = DateTimeFormatter.ofPattern("d.M.yyyy");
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
            String choice = prompt("Seçiminiz");
            if (choice == null) {           // EOF (ör. girdi dosyası bitti)
                break;
            }
            System.out.println();
            try {
                handle(choice.trim());
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println("Hata: " + e.getMessage());
            }
            System.out.println();
        }
        System.out.println("Görüşmek üzere!");
    }

    private void printMenu() {
        System.out.println(LINE);
        System.out.printf("Aktif görev: %d | Tamamlanan: %d%n", manager.activeCount(), manager.completedCount());
        System.out.println(LINE);
        System.out.println(" 1) Yeni görev oluştur");
        System.out.println(" 2) Görevleri listele");
        System.out.println(" 3) En yüksek öncelikli görevi göster");
        System.out.println(" 4) ID ile görev ara");
        System.out.println(" 5) Görev güncelle");
        System.out.println(" 6) Görev sil");
        System.out.println(" 7) Görevi tamamlandı olarak işaretle");
        System.out.println(" 8) En öncelikli görevi tamamla");
        System.out.println(" 9) Tamamlanan görevlerin geçmişi");
        System.out.println("10) Öncelik + son tarihe göre sırala");
        System.out.println("11) Son tarih + önceliğe göre sırala");
        System.out.println(" 0) Çıkış");
    }

    private void handle(String choice) {
        switch (choice) {
            case "1": createTask(); break;
            case "2": printTable("Aktif görevler (ID sırası)", manager.listTasks()); break;
            case "3": showHighestPriority(); break;
            case "4": searchTask(); break;
            case "5": updateTask(); break;
            case "6": deleteTask(); break;
            case "7": completeTask(); break;
            case "8": completeHighestPriority(); break;
            case "9": printTable("Tamamlanan görevler (en yeniden en eskiye)", manager.getCompletedHistory()); break;
            case "10": printTable("Öncelik + son tarihe göre", manager.getTasksSortedByPriority()); break;
            case "11": printTable("Son tarih + önceliğe göre", manager.getTasksSortedByDeadline()); break;
            case "0": running = false; break;
            default: System.out.println("Geçersiz seçim: " + choice);
        }
    }

    // ------------------------------------------------------------------
    // Menü işlemleri
    // ------------------------------------------------------------------

    private void createTask() {
        String title = promptRequired("Başlık");
        String description = prompt("Açıklama (opsiyonel)");
        Priority priority = readPriority("Öncelik [1=Low 2=Medium 3=High 4=Critical]", false);
        LocalDate deadline = readDate("Son tarih (yyyy-MM-dd veya gg.aa.yyyy)", false);
        Task task = manager.createTask(title, description, priority, deadline);
        System.out.println("Görev oluşturuldu:");
        System.out.println(task.toDetailString());
    }

    private void showHighestPriority() {
        Task top = manager.peekHighestPriority();
        if (top == null) {
            System.out.println("Aktif görev yok.");
        } else {
            System.out.println("En yüksek öncelikli görev:");
            System.out.println(top.toDetailString());
        }
    }

    private void searchTask() {
        int id = readId();
        Task task = manager.findTask(id);
        System.out.println(task == null ? "Görev bulunamadı: #" + id : task.toDetailString());
    }

    private void updateTask() {
        int id = readId();
        Task task = manager.findTask(id);
        if (task == null) {
            throw new IllegalArgumentException("Görev bulunamadı: #" + id);
        }
        System.out.println(task.toDetailString());
        System.out.println("(Değiştirmek istemediğiniz alanı boş bırakıp Enter'a basın)");
        String title = emptyToNull(prompt("Yeni başlık"));
        String description = emptyToNull(prompt("Yeni açıklama"));
        Priority priority = readPriority("Yeni öncelik [1-4]", true);
        LocalDate deadline = readDate("Yeni son tarih", true);
        Task updated = manager.updateTask(id, title, description, priority, deadline);
        System.out.println("Görev güncellendi:");
        System.out.println(updated.toDetailString());
    }

    private void deleteTask() {
        int id = readId();
        Task removed = manager.deleteTask(id);
        System.out.println("Silindi: #" + removed.getId() + " " + removed.getTitle());
    }

    private void completeTask() {
        int id = readId();
        Task done = manager.completeTask(id);
        System.out.println("Tamamlandı: #" + done.getId() + " " + done.getTitle());
    }

    private void completeHighestPriority() {
        Task done = manager.completeHighestPriority();
        System.out.println(done == null
                ? "Aktif görev yok."
                : "Tamamlandı: #" + done.getId() + " " + done.getTitle() + " [" + done.getPriority() + "]");
    }

    private void printTable(String header, Task[] tasks) {
        System.out.println(header + " — " + tasks.length + " görev");
        if (tasks.length == 0) {
            System.out.println("(boş)");
            return;
        }
        System.out.println(Task.rowHeader());
        System.out.println(LINE);
        for (Task t : tasks) {
            System.out.println(t.toRow());
        }
    }

    // ------------------------------------------------------------------
    // Girdi yardımcıları
    // ------------------------------------------------------------------

    /** Satır okur; EOF'ta null döner ve menüyü sonlandırır. */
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
                throw new IllegalStateException("Girdi sona erdi");
            }
            if (!s.isBlank()) {
                return s.trim();
            }
            System.out.println("  Bu alan boş bırakılamaz.");
        }
    }

    private int readId() {
        while (true) {
            String s = promptRequired("Görev ID");
            try {
                return Integer.parseInt(s);
            } catch (NumberFormatException e) {
                System.out.println("  Geçerli bir sayı girin.");
            }
        }
    }

    /** optional=true ise boş giriş null döner (güncellemede "değiştirme"). */
    private Priority readPriority(String label, boolean optional) {
        while (true) {
            String s = optional ? prompt(label) : promptRequired(label);
            if (s == null) {
                throw new IllegalStateException("Girdi sona erdi");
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
                throw new IllegalStateException("Girdi sona erdi");
            }
            if (optional && s.isBlank()) {
                return null;
            }
            try {
                LocalDate date = parseDate(s.trim());
                if (date.isBefore(LocalDate.now())) {
                    System.out.println("  Uyarı: son tarih geçmişte.");
                }
                return date;
            } catch (DateTimeParseException e) {
                System.out.println("  Geçersiz tarih. Örnek: 2026-12-31 veya 31.12.2026");
            }
        }
    }

    private static LocalDate parseDate(String s) {
        return s.contains(".") ? LocalDate.parse(s, TR_DATE) : LocalDate.parse(s);
    }

    private static String emptyToNull(String s) {
        return (s == null || s.isBlank()) ? null : s;
    }
}
