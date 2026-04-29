package fr.nocsy.mcpets.farming;

import java.util.Map;
import java.util.TreeMap;

public class GraceLevelSettings {

    private final TreeMap<Integer, Integer> scanSizes;
    private final TreeMap<Integer, Integer> backpackRows;

    public GraceLevelSettings(Map<Integer, Integer> scanSizes, Map<Integer, Integer> backpackRows) {
        this.scanSizes = new TreeMap<>(scanSizes);
        this.backpackRows = new TreeMap<>(backpackRows);
    }

    public int scanSizeForPetLevel(int petLevel) {
        return normalizeOdd(valueForLevel(scanSizes, petLevel, 5));
    }

    public int backpackRowsForPetLevel(int petLevel) {
        int rows = valueForLevel(backpackRows, petLevel, 1);
        return Math.max(1, Math.min(6, rows));
    }

    private static int valueForLevel(TreeMap<Integer, Integer> table, int petLevel, int fallback) {
        if (table.isEmpty()) {
            return fallback;
        }
        Map.Entry<Integer, Integer> entry = table.floorEntry(Math.max(1, petLevel));
        if (entry == null) {
            return table.firstEntry().getValue();
        }
        return entry.getValue();
    }

    private static int normalizeOdd(int value) {
        int normalized = Math.max(1, value);
        if (normalized % 2 == 0) {
            normalized++;
        }
        return normalized;
    }
}
