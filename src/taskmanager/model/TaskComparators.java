package taskmanager.model;

import java.util.Comparator;

/**
 * Heap'te kullanılan karşılaştırıcılar.
 * <p>
 * Kural: {@code compare(a, b) > 0} ise <b>a, b'den önce gelmelidir</b>
 * (yani max-heap'te köke daha yakındır).
 */
public final class TaskComparators {

    private TaskComparators() {
    }

    /** Önce yüksek öncelik, eşitse erken son tarih, eşitse küçük ID (önce oluşturulan). */
    public static final Comparator<Task> BY_PRIORITY_THEN_DEADLINE = (a, b) -> {
        int c = Integer.compare(a.getPriority().getLevel(), b.getPriority().getLevel());
        if (c != 0) {
            return c;
        }
        c = b.getDeadline().compareTo(a.getDeadline()); // erken tarih = daha büyük
        if (c != 0) {
            return c;
        }
        return Integer.compare(b.getId(), a.getId());   // küçük ID = daha büyük
    };

    /** Önce erken son tarih, eşitse yüksek öncelik, eşitse küçük ID. */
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

    /** Küçük ID önce (oluşturulma sırası). */
    public static final Comparator<Task> BY_ID = (a, b) -> Integer.compare(b.getId(), a.getId());
}
