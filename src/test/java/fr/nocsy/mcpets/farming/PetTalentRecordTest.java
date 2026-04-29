package fr.nocsy.mcpets.farming;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetTalentRecordTest {

    @Test
    void serializesIndependentTalentRolls() {
        PetTalentRecord record = new PetTalentRecord("bee");
        record.markRolled(PetTalent.GRACE, true);
        record.markRolled(PetTalent.DIMENSION_POCKET, false);

        PetTalentRecord restored = PetTalentRecord.deserialize(record.serialize());

        assertTrue(restored.wasRolled(PetTalent.GRACE));
        assertTrue(restored.hasTalent(PetTalent.GRACE));
        assertTrue(restored.wasRolled(PetTalent.DIMENSION_POCKET));
        assertFalse(restored.hasTalent(PetTalent.DIMENSION_POCKET));
    }
}
