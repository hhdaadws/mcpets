package fr.nocsy.mcpets.farming;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.sql.PlayerData;

import java.util.Locale;
import java.util.Random;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class PetTalentService {

    private final ConcurrentHashMap<String, String> savedRecords;
    private final Random random;

    public PetTalentService(ConcurrentHashMap<String, String> savedRecords, Random random) {
        this.savedRecords = savedRecords;
        this.random = random;
    }

    public static PetTalentService forPlayer(UUID owner) {
        return new PetTalentService(PlayerData.get(owner).getMapOfRegisteredTalents(), new Random());
    }

    public PetTalentRecord ensureRolled(String petId, TalentChanceTable grace, TalentChanceTable pocket) {
        PetTalentRecord record = getRecord(petId);
        rollIfMissing(record, PetTalent.GRACE, grace);
        rollIfMissing(record, PetTalent.DIMENSION_POCKET, pocket);
        save(record);
        return record;
    }

    public PetTalentRecord getRecord(String petId) {
        String key = normalize(petId);
        String raw = savedRecords.get(key);
        if (raw == null) {
            return new PetTalentRecord(petId);
        }
        PetTalentRecord record = PetTalentRecord.deserialize(raw);
        if (record.petId().isBlank()) {
            return new PetTalentRecord(petId);
        }
        return record;
    }

    public void save(PetTalentRecord record) {
        savedRecords.put(normalize(record.petId()), record.serialize());
    }

    public PetTalentRecord setTalent(String petId, PetTalent talent, boolean granted) {
        PetTalentRecord record = getRecord(petId);
        record.markRolled(talent, granted);
        save(record);
        return record;
    }

    public static void rollForGrantedPermission(UUID owner, String permission) {
        if (owner == null || permission == null) {
            return;
        }
        try {
            for (Pet pet : Pet.getObjectPets()) {
                if (permission.equalsIgnoreCase(pet.getPermission())) {
                    PetTalentService service = forPlayer(owner);
                    service.ensureRolled(
                            pet.getId(),
                            GraceFarmConfig.getInstance().getGraceChanceTable(),
                            GraceFarmConfig.getInstance().getDimensionPocketChanceTable()
                    );
                    PlayerData.get(owner).save();
                    return;
                }
            }
        } catch (Exception ignored) {
            // Talent rolling must never break normal permission grants.
        }
    }

    private void rollIfMissing(PetTalentRecord record, PetTalent talent, TalentChanceTable table) {
        if (record.wasRolled(talent)) {
            return;
        }
        record.markRolled(talent, random.nextDouble() < table.chanceFor(record.petId()));
    }

    private static String normalize(String petId) {
        return petId == null ? "" : petId.toLowerCase(Locale.ROOT);
    }
}
