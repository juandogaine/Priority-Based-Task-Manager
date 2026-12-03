package taskmanager.model;

/**
 * Task priority levels. A higher {@code level} means a higher priority;
 * heap comparisons are based on this numeric value.
 */
public enum Priority {
    LOW(1, "Low"),
    MEDIUM(2, "Medium"),
    HIGH(3, "High"),
    CRITICAL(4, "Critical");

    private final int level;
    private final String label;

    Priority(int level, String label) {
        this.level = level;
        this.label = label;
    }

    public int getLevel() {
        return level;
    }

    public String getLabel() {
        return label;
    }

    /** Creates a Priority from a number between 1 and 4. */
    public static Priority fromLevel(int level) {
        for (Priority p : values()) {
            if (p.level == level) {
                return p;
            }
        }
        throw new IllegalArgumentException("Invalid priority level: " + level + " (must be 1-4)");
    }

    /**
     * Parses user input into a Priority. Accepted formats:
     * "1".."4" or "low/medium/high/critical" (case-insensitive).
     */
    public static Priority parse(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Priority cannot be empty");
        }
        switch (input.trim().toLowerCase()) {
            case "1": case "low":
                return LOW;
            case "2": case "medium":
                return MEDIUM;
            case "3": case "high":
                return HIGH;
            case "4": case "critical":
                return CRITICAL;
            default:
                throw new IllegalArgumentException("Invalid priority: " + input);
        }
    }

    @Override
    public String toString() {
        return label;
    }
}
