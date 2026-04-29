package fr.nocsy.mcpets.farming;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetTalentLoreTest {

    @Test
    void noSavedTalentProducesNoLore() {
        PetTalentRecord record = new PetTalentRecord("cubee-yeti");

        List<String> lore = PetTalentLore.linesFor(record);

        assertTrue(lore.isEmpty());
    }

    @Test
    void graceAddsFarmTalentDescription() {
        PetTalentRecord record = new PetTalentRecord("cubee-yeti");
        record.markRolled(PetTalent.GRACE, true);

        List<String> lore = PetTalentLore.linesFor(record);

        assertTrue(lore.stream().anyMatch(line -> line.contains("农场天赋")));
        assertTrue(lore.stream().anyMatch(line -> line.contains("恩赐")));
        assertTrue(lore.stream().anyMatch(line -> line.contains("种植") && line.contains("收获") && line.contains("浇水")));
    }

    @Test
    void dimensionPocketShowsBoundChestCoordinates() {
        PetTalentRecord record = new PetTalentRecord("cubee-crescent_guard");
        record.markRolled(PetTalent.DIMENSION_POCKET, true);
        record.chestBinding(new ChestBinding("world", -23, 112, 45));

        List<String> lore = PetTalentLore.linesFor(record);

        assertTrue(lore.stream().anyMatch(line -> line.contains("次元口袋")));
        assertTrue(lore.stream().anyMatch(line -> line.contains("world -23 112 45")));
    }

    @Test
    void deniedOrUnrolledTalentIsNotShown() {
        PetTalentRecord record = new PetTalentRecord("cubee-yeti");
        record.markRolled(PetTalent.GRACE, false);

        List<String> lore = PetTalentLore.linesFor(record);

        assertFalse(lore.stream().anyMatch(line -> line.contains("恩赐")));
    }
}
