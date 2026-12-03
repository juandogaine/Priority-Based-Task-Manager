package taskmanager.model;

/**
 * Görev öncelik seviyeleri. {@code level} değeri büyüdükçe öncelik artar;
 * heap karşılaştırmaları bu sayısal değer üzerinden yapılır.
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

    /** 1-4 arası sayıdan Priority üretir. */
    public static Priority fromLevel(int level) {
        for (Priority p : values()) {
            if (p.level == level) {
                return p;
            }
        }
        throw new IllegalArgumentException("Geçersiz öncelik seviyesi: " + level + " (1-4 olmalı)");
    }

    /**
     * Kullanıcı girdisinden Priority üretir. Kabul edilen biçimler:
     * "1".."4", "low/medium/high/critical" veya Türkçe "düşük/orta/yüksek/kritik".
     */
    public static Priority parse(String input) {
        if (input == null || input.isBlank()) {
            throw new IllegalArgumentException("Öncelik boş olamaz");
        }
        String s = input.trim().toLowerCase();
        switch (s) {
            case "1": case "low": case "düşük": case "dusuk":
                return LOW;
            case "2": case "medium": case "orta":
                return MEDIUM;
            case "3": case "high": case "yüksek": case "yuksek":
                return HIGH;
            case "4": case "critical": case "kritik":
                return CRITICAL;
            default:
                throw new IllegalArgumentException("Geçersiz öncelik: " + input);
        }
    }

    @Override
    public String toString() {
        return label;
    }
}
