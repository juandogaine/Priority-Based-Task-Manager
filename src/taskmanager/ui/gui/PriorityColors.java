package taskmanager.ui.gui;

import java.awt.Color;

import taskmanager.model.Priority;

/** Color palette shared by all GUI components. */
final class PriorityColors {
    static final Color OVERDUE = new Color(0xC62828);
    static final Color DUE_TODAY = new Color(0xEF6C00);
    static final Color MUTED = new Color(0x757575);
    static final Color STRIPE = new Color(0xF6F7F9);

    private PriorityColors() {
    }

    /** Main color of a priority level. */
    static Color of(Priority p) {
        switch (p) {
            case CRITICAL: return new Color(0xD32F2F);
            case HIGH:     return new Color(0x1976D2);
            case MEDIUM:   return new Color(0xC79100);
            default:       return new Color(0x388E3C);
        }
    }

    /** Light background tint of a priority color. */
    static Color tint(Priority p) {
        return blend(of(p), Color.WHITE, 0.85);
    }

    /** Mixes two colors; ratio = share of the second color (0..1). */
    static Color blend(Color a, Color b, double ratio) {
        double r = 1 - ratio;
        return new Color(
                (int) (a.getRed() * r + b.getRed() * ratio),
                (int) (a.getGreen() * r + b.getGreen() * ratio),
                (int) (a.getBlue() * r + b.getBlue() * ratio));
    }
}
