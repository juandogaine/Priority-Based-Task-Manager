package taskmanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Tek bir görevi temsil eden model sınıfı.
 * <p>
 * Not: Öncelik veya son tarih değiştiğinde görevin heap içindeki konumu da
 * değişmelidir. Bu yüzden değişiklikler doğrudan setter ile değil,
 * {@code TaskManager.updateTask(...)} üzerinden yapılmalıdır.
 */
public class Task {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final int id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate deadline;
    private final LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Task(int id, String title, String description, Priority priority, LocalDate deadline) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID pozitif olmalı");
        }
        this.id = id;
        setTitle(title);
        setDescription(description);
        setPriority(priority);
        setDeadline(deadline);
        this.createdAt = LocalDateTime.now();
    }

    public int getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Priority getPriority() {
        return priority;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public boolean isCompleted() {
        return completedAt != null;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("Başlık boş olamaz");
        }
        this.title = title.trim();
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public void setPriority(Priority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Öncelik boş olamaz");
        }
        this.priority = priority;
    }

    public void setDeadline(LocalDate deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Son tarih boş olamaz");
        }
        this.deadline = deadline;
    }

    public void markCompleted() {
        if (isCompleted()) {
            throw new IllegalStateException("Görev zaten tamamlanmış: #" + id);
        }
        this.completedAt = LocalDateTime.now();
    }

    /** Bugüne göre kalan gün sayısı (negatifse gecikmiş). */
    public long daysUntilDeadline() {
        return ChronoUnit.DAYS.between(LocalDate.now(), deadline);
    }

    /** "3 gün kaldı", "Bugün", "2 gün gecikti" gibi okunabilir durum metni. */
    public String deadlineStatus() {
        long days = daysUntilDeadline();
        if (days > 0) {
            return days + " gün kaldı";
        } else if (days == 0) {
            return "Bugün";
        }
        return (-days) + " gün gecikti";
    }

    public String formattedDeadline() {
        return deadline.format(DATE_FMT);
    }

    /** Tablo görünümü için tek satırlık özet. */
    public String toRow() {
        String shortTitle = title.length() > 30 ? title.substring(0, 27) + "..." : title;
        return String.format("%-5d %-9s %-11s %-15s %s",
                id, priority.getLabel(), formattedDeadline(),
                isCompleted() ? "Tamamlandı" : deadlineStatus(), shortTitle);
    }

    public static String rowHeader() {
        return String.format("%-5s %-9s %-11s %-15s %s", "ID", "Öncelik", "Son Tarih", "Durum", "Başlık");
    }

    /** Ayrıntılı, çok satırlı görünüm. */
    public String toDetailString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Görev #").append(id).append('\n');
        sb.append("  Başlık     : ").append(title).append('\n');
        sb.append("  Açıklama   : ").append(description.isEmpty() ? "-" : description).append('\n');
        sb.append("  Öncelik    : ").append(priority.getLabel()).append(" (").append(priority.getLevel()).append(")\n");
        sb.append("  Son tarih  : ").append(formattedDeadline());
        if (!isCompleted()) {
            sb.append(" (").append(deadlineStatus()).append(')');
        }
        sb.append('\n');
        sb.append("  Oluşturuldu: ").append(createdAt.format(DATETIME_FMT)).append('\n');
        sb.append("  Durum      : ").append(isCompleted()
                ? "Tamamlandı (" + completedAt.format(DATETIME_FMT) + ")"
                : "Aktif");
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Task{#" + id + ", " + priority + ", " + deadline + ", '" + title + "'}";
    }
}
