package fr.nocsy.mcpets.farming;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.sql.PlayerData;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class PetTalentLore {

    private PetTalentLore() {
    }

    public static ItemStack applyStoredTalents(UUID owner, Pet pet, ItemStack item) {
        if (owner == null || pet == null || item == null) {
            return item;
        }
        List<String> extraLore = linesForStored(owner, pet.getId());
        if (extraLore.isEmpty()) {
            return item;
        }
        ItemMeta meta = item.getItemMeta();
        if (meta == null) {
            return item;
        }
        List<String> lore = meta.getLore() == null ? new ArrayList<>() : new ArrayList<>(meta.getLore());
        lore.addAll(extraLore);
        meta.setLore(lore);
        item.setItemMeta(meta);
        return item;
    }

    public static List<String> linesForStored(UUID owner, String petId) {
        if (owner == null || petId == null || petId.isBlank()) {
            return List.of();
        }
        ConcurrentHashMap<String, String> records = PlayerData.get(owner).getMapOfRegisteredTalents();
        String raw = findRawRecord(records, petId);
        if (raw == null || raw.isBlank()) {
            return List.of();
        }
        return linesFor(PetTalentRecord.deserialize(raw));
    }

    public static List<String> linesFor(PetTalentRecord record) {
        if (record == null) {
            return List.of();
        }
        List<String> lines = new ArrayList<>();
        if (record.hasTalent(PetTalent.GRACE)) {
            addHeader(lines);
            lines.add("§e恩赐 §7可驻守农田，自动种植、收获、浇水");
        }
        if (record.hasTalent(PetTalent.DIMENSION_POCKET)) {
            addHeader(lines);
            String binding = record.chestBinding() == null ? "§c未绑定仓库" : "§f" + record.chestBinding().display();
            lines.add("§b次元口袋 §7仓库： " + binding);
        }
        return lines;
    }

    private static void addHeader(List<String> lines) {
        if (lines.isEmpty()) {
            lines.add(" ");
            lines.add("§6农场天赋");
        }
    }

    private static String findRawRecord(Map<String, String> records, String petId) {
        if (records == null || records.isEmpty()) {
            return null;
        }
        String normalized = petId.toLowerCase(Locale.ROOT);
        String raw = records.get(normalized);
        if (raw != null) {
            return raw;
        }
        for (Map.Entry<String, String> entry : records.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(petId)) {
                return entry.getValue();
            }
        }
        return null;
    }
}
