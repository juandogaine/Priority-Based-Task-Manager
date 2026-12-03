package taskmanager.model;

import java.util.Comparator;

/**
 * Comparators used by the heap.
 * <p>
 * Convention: {@code compare(a, b) > 0} means <b>a should come before b</b>
 * (i.e. a is closer to the root of the max-heap).
 */
public final class TaskComparators {

    private TaskComparators() {
    }

    /** Higher priority first; if equal, earlier deadline; if equal, smaller ID (created first). */
    public static final Comparator<Task> BY_PRIORITY_THEN_DEADLINE = (a, b) -> {
        int c = Integer.compare(a.getPriority().getLevel(), b.getPriority().getLevel());
        if (c != 0) {
            return c;
        }
        c = b.getDeadline().compareTo(a.getDeadline()); // earlier date = greater
        if (c != 0) {
            return c;
        }
        return Integer.compare(b.getId(), a.getId());   // smaller ID = greater
    };

    /** Earlier deadline first; if equal, higher priority; if equal, smaller ID. */
    public static final Comparator<Task> BY_DEADLINE_THEN_PRIORITY = (a, b) -> {
        int c = b.getDeadline().compareTo(a.getDeadline());
        if (c != 0) {
            return c;
        }
        c = Integer.compare(a.getPriority().getLevel(), b.getPriority().getLevel());
        if (c != 0) {
            return c;
        }
        return Integer.compare(b.getId(), a.getId());
    };

    /** Smaller ID first (creation order). */
    public static final Comparator<Task> BY_ID = (a, b) -> Integer.compare(b.getId(), a.getId());
}
