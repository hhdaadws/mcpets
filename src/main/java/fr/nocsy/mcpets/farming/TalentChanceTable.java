package fr.nocsy.mcpets.farming;

import java.util.Collections;
import java.util.Locale;
import java.util.Map;

public class TalentChanceTable {

    private final double defaultChance;
    private final Map<String, Double> petOverrides;

    public TalentChanceTable(double defaultChance, Map<String, Double> petOverrides) {
        this.defaultChance = clamp(defaultChance);
        this.petOverrides = petOverrides == null ? Collections.emptyMap() : petOverrides;
    }

    public double chanceFor(String petId) {
        if (petId == null) {
            return defaultChance;
        }
        Double override = petOverrides.get(petId.toLowerCase(Locale.ROOT));
        return override == null ? defaultChance : clamp(override);
    }

    private static double clamp(double value) {
        if (value < 0) {
            return 0;
        }
        if (value > 1) {
            return 1;
        }
        return value;
    }
}
