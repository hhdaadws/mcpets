package fr.nocsy.mcpets.farming;

import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.Random;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PetTalentServiceTest {

    @Test
    void rollsEachTalentOnlyOncePerPet() {
        ConcurrentHashMap<String, String> saved = new ConcurrentHashMap<>();
        PetTalentService service = new PetTalentService(saved, new Random(7));
        TalentChanceTable alwaysGrant = new TalentChanceTable(1.0, Map.of());
        TalentChanceTable neverGrant = new TalentChanceTable(0.0, Map.of());

        PetTalentRecord first = service.ensureRolled("bee", alwaysGrant, neverGrant);
        PetTalentRecord second = service.ensureRolled("bee", neverGrant, neverGrant);

        assertTrue(first.hasTalent(PetTalent.GRACE));
        assertTrue(second.hasTalent(PetTalent.GRACE));
        assertFalse(second.hasTalent(PetTalent.DIMENSION_POCKET));
    }

    @Test
    void manualSetMarksTalentAsRolledAndPreventsFutureRandomOverride() {
        ConcurrentHashMap<String, String> saved = new ConcurrentHashMap<>();
        PetTalentService service = new PetTalentService(saved, new Random(7));
        TalentChanceTable alwaysGrant = new TalentChanceTable(1.0, Map.of());

        PetTalentRecord manual = service.setTalent("bee", PetTalent.GRACE, false);
        PetTalentRecord rerolled = service.ensureRolled("bee", alwaysGrant, alwaysGrant);

        assertTrue(manual.wasRolled(PetTalent.GRACE));
        assertFalse(manual.hasTalent(PetTalent.GRACE));
        assertTrue(rerolled.wasRolled(PetTalent.GRACE));
        assertFalse(rerolled.hasTalent(PetTalent.GRACE));
        assertTrue(rerolled.hasTalent(PetTalent.DIMENSION_POCKET));
    }
}
