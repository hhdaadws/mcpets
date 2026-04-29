package fr.nocsy.mcpets.farming;

import java.util.Locale;

public enum PetTalent {
    GRACE("grace", "恩赐"),
    DIMENSION_POCKET("dimension_pocket", "次元口袋");

    private final String key;
    private final String displayName;

    PetTalent(String key, String displayName) {
        this.key = key;
        this.displayName = displayName;
    }

    public String key() {
        return key;
    }

    public String displayName() {
        return displayName;
    }

    public static PetTalent fromKey(String raw) {
        if (raw == null) {
            return null;
        }
        String normalized = raw.toLowerCase(Locale.ROOT);
        for (PetTalent talent : values()) {
            if (talent.key.equals(normalized) || talent.name().equalsIgnoreCase(raw)) {
                return talent;
            }
        }
        return null;
    }
}
