package taskmanager.model;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Model class representing a single task.
 * <p>
 * Note: when the priority or deadline changes, the task's position in the heap
 * must change too. Therefore changes should go through
 * {@code TaskManager.updateTask(...)} rather than calling the setters directly.
 */
public class Task {
    private static final DateTimeFormatter DATE_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final int id;
    private String title;
    private String description;
    private Priority priority;
    private LocalDate deadline;
    private final LocalDateTime createdAt;
    private LocalDateTime completedAt;

    public Task(int id, String title, String description, Priority priority, LocalDate deadline) {
        if (id <= 0) {
            throw new IllegalArgumentException("ID must be positive");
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
            throw new IllegalArgumentException("Title cannot be empty");
        }
        this.title = title.trim();
    }

    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    public void setPriority(Priority priority) {
        if (priority == null) {
            throw new IllegalArgumentException("Priority cannot be empty");
        }
        this.priority = priority;
    }

    public void setDeadline(LocalDate deadline) {
        if (deadline == null) {
            throw new IllegalArgumentException("Deadline cannot be empty");
        }
        this.deadline = deadline;
    }

    public void markCompleted() {
        if (isCompleted()) {
            throw new IllegalStateException("Task is already completed: #" + id);
        }
        this.completedAt = LocalDateTime.now();
    }

    /** Days left until the deadline (negative if overdue). */
    public long daysUntilDeadline() {
        return ChronoUnit.DAYS.between(LocalDate.now(), deadline);
    }

    /** Human-readable status such as "3 days left", "Due today", "2 days overdue". */
    public String deadlineStatus() {
        long days = daysUntilDeadline();
        if (days == 0) {
            return "Due today";
        }
        long abs = Math.abs(days);
        String unit = abs == 1 ? " day" : " days";
        return days > 0 ? abs + unit + " left" : abs + unit + " overdue";
    }

    public String formattedDeadline() {
        return deadline.format(DATE_FMT);
    }

    /** One-line summary for table views. */
    public String toRow() {
        String shortTitle = title.length() > 30 ? title.substring(0, 27) + "..." : title;
        return String.format("%-5d %-9s %-11s %-15s %s",
                id, priority.getLabel(), formattedDeadline(),
                isCompleted() ? "Completed" : deadlineStatus(), shortTitle);
    }

    public static String rowHeader() {
        return String.format("%-5s %-9s %-11s %-15s %s", "ID", "Priority", "Deadline", "Status", "Title");
    }

    /** Detailed multi-line view. */
    public String toDetailString() {
        StringBuilder sb = new StringBuilder();
        sb.append("Task #").append(id).append('\n');
        sb.append("  Title      : ").append(title).append('\n');
        sb.append("  Description: ").append(description.isEmpty() ? "-" : description).append('\n');
        sb.append("  Priority   : ").append(priority.getLabel()).append(" (").append(priority.getLevel()).append(")\n");
        sb.append("  Deadline   : ").append(formattedDeadline());
        if (!isCompleted()) {
            sb.append(" (").append(deadlineStatus()).append(')');
        }
        sb.append('\n');
        sb.append("  Created    : ").append(createdAt.format(DATETIME_FMT)).append('\n');
        sb.append("  Status     : ").append(isCompleted()
                ? "Completed (" + completedAt.format(DATETIME_FMT) + ")"
                : "Active");
        return sb.toString();
    }

    @Override
    public String toString() {
        return "Task{#" + id + ", " + priority + ", " + deadline + ", '" + title + "'}";
    }
}
