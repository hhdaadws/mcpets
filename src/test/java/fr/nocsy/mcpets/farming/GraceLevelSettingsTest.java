package fr.nocsy.mcpets.farming;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class GraceLevelSettingsTest {

    @Test
    void usesHighestConfiguredLevelNotGreaterThanPetLevel() {
        GraceLevelSettings settings = new GraceLevelSettings(
                Map.of(1, 5, 3, 9, 5, 13),
                Map.of(1, 1, 4, 3)
        );

        assertEquals(5, settings.scanSizeForPetLevel(1));
        assertEquals(5, settings.scanSizeForPetLevel(2));
        assertEquals(9, settings.scanSizeForPetLevel(4));
        assertEquals(13, settings.scanSizeForPetLevel(8));
        assertEquals(1, settings.backpackRowsForPetLevel(1));
        assertEquals(1, settings.backpackRowsForPetLevel(3));
        assertEquals(3, settings.backpackRowsForPetLevel(4));
    }

    @Test
    void normalizesScanSizeToPositiveOddSquare() {
        GraceLevelSettings settings = new GraceLevelSettings(
                Map.of(1, 0, 2, 6),
                Map.of(1, 0, 3, 9)
        );

        assertEquals(1, settings.scanSizeForPetLevel(1));
        assertEquals(7, settings.scanSizeForPetLevel(2));
        assertEquals(1, settings.backpackRowsForPetLevel(1));
        assertEquals(6, settings.backpackRowsForPetLevel(3));
    }
}
