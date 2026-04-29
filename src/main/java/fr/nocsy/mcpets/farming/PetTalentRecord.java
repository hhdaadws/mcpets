package fr.nocsy.mcpets.farming;

import java.util.EnumMap;
import java.util.Map;

public class PetTalentRecord {

    private final String petId;
    private final EnumMap<PetTalent, Boolean> talents = new EnumMap<>(PetTalent.class);
    private ChestBinding chestBinding;

    public PetTalentRecord(String petId) {
        this.petId = petId;
    }

    public String petId() {
        return petId;
    }

    public void markRolled(PetTalent talent, boolean granted) {
        talents.put(talent, granted);
    }

    public boolean wasRolled(PetTalent talent) {
        return talents.containsKey(talent);
    }

    public boolean hasTalent(PetTalent talent) {
        return Boolean.TRUE.equals(talents.get(talent));
    }

    public ChestBinding chestBinding() {
        return chestBinding;
    }

    public void chestBinding(ChestBinding chestBinding) {
        this.chestBinding = chestBinding;
    }

    public String serialize() {
        StringBuilder builder = new StringBuilder(petId).append("|");
        boolean first = true;
        for (Map.Entry<PetTalent, Boolean> entry : talents.entrySet()) {
            if (!first) {
                builder.append(",");
            }
            builder.append(entry.getKey().key()).append("=").append(entry.getValue() ? "1" : "0");
            first = false;
        }
        if (chestBinding != null) {
            builder.append("|chest=").append(chestBinding.serialize());
        }
        return builder.toString();
    }

    public static PetTalentRecord deserialize(String raw) {
        if (raw == null || raw.isBlank()) {
            return new PetTalentRecord("");
        }
        String[] parts = raw.split("\\|", -1);
        PetTalentRecord record = new PetTalentRecord(parts[0]);
        if (parts.length > 1 && !parts[1].isBlank()) {
            for (String assignment : parts[1].split(",")) {
                String[] pair = assignment.split("=", 2);
                if (pair.length != 2) {
                    continue;
                }
                PetTalent talent = PetTalent.fromKey(pair[0]);
                if (talent != null) {
                    record.markRolled(talent, "1".equals(pair[1]) || Boolean.parseBoolean(pair[1]));
                }
            }
        }
        if (parts.length > 2 && parts[2].startsWith("chest=")) {
            record.chestBinding(ChestBinding.deserialize(parts[2].substring("chest=".length())));
        }
        return record;
    }
}
