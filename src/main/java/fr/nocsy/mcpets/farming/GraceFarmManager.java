package fr.nocsy.mcpets.farming;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.inventories.PetInventory;
import fr.nocsy.mcpets.data.sql.PlayerData;
import fr.nocsy.mcpets.farming.storage.CompositeStorageAdapter;
import fr.nocsy.mcpets.farming.customcrops.CustomCropsFacade;
import fr.nocsy.mcpets.farming.customcrops.CustomCropsFacadeImpl;
import fr.nocsy.mcpets.farming.storage.InventoryStorageAdapter;
import fr.nocsy.mcpets.farming.storage.StorageAdapter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.block.Container;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class GraceFarmManager {

    private static final Map<String, GraceFarmSession> SESSIONS = new ConcurrentHashMap<>();
    private static CustomCropsFacade customCropsFacade;
    private static JavaPlugin plugin;

    public static void init(JavaPlugin javaPlugin) {
        plugin = javaPlugin;
        if (Bukkit.getPluginManager().isPluginEnabled("CustomCrops")) {
            customCropsFacade = new CustomCropsFacadeImpl();
            Bukkit.getPluginManager().registerEvents(new GraceFarmDropListener(), javaPlugin);
        }
    }

    public static void shutdown() {
        for (GraceFarmSession session : SESSIONS.values()) {
            session.cancelSilently();
        }
        SESSIONS.clear();
    }

    public static boolean isCustomCropsAvailable() {
        return customCropsFacade != null && customCropsFacade.isAvailable();
    }

    public static CustomCropsFacade customCropsFacade() {
        return customCropsFacade;
    }

    public static void start(Player owner, Pet pet, Location center) {
        stop(owner.getUniqueId(), pet.getId());
        GraceFarmSession session = new GraceFarmSession(plugin, owner.getUniqueId(), pet, center.getBlock().getLocation());
        SESSIONS.put(key(owner.getUniqueId(), pet.getId()), session);
        session.start(GraceFarmConfig.getInstance().getIntervalTicks());
    }

    public static boolean stop(UUID owner, String petId) {
        return stop(owner, petId, true);
    }

    static boolean stop(UUID owner, String petId, boolean restoreAi) {
        GraceFarmSession session = SESSIONS.remove(key(owner, petId));
        if (session == null) {
            return false;
        }
        if (restoreAi) {
            session.cancelAndRestore();
        } else {
            session.cancelSilently();
        }
        return true;
    }

    public static int stopAll(UUID owner) {
        int count = 0;
        for (String sessionKey : SESSIONS.keySet()) {
            if (sessionKey.startsWith(owner + ":")) {
                GraceFarmSession removed = SESSIONS.remove(sessionKey);
                if (removed != null) {
                    removed.cancelAndRestore();
                    count++;
                }
            }
        }
        return count;
    }

    public static boolean isRunning(UUID owner, String petId) {
        return SESSIONS.containsKey(key(owner, petId));
    }

    public static Optional<StorageAdapter> resolveStorage(Player owner, Pet pet, PetTalentRecord record, int petLevel) {
        int rows = GraceFarmConfig.getInstance().getLevelSettings().backpackRowsForPetLevel(petLevel);
        int slots = rows * 9;
        if (pet.getDefaultInventorySize() < slots) {
            pet.setDefaultInventorySize(slots);
        }
        PetInventory petInventory = PetInventory.get(pet);
        if (petInventory == null) {
            return Optional.empty();
        }
        List<StorageAdapter> storages = new ArrayList<>();
        storages.add(new InventoryStorageAdapter(
                petInventory.getInventory(),
                slots,
                "宠物背包 " + rows + "x9",
                () -> {
                    petInventory.setInventory(petInventory.getInventory());
                    PlayerData.get(owner.getUniqueId()).save();
                }
        ));

        if (record.hasTalent(PetTalent.DIMENSION_POCKET) && record.chestBinding() != null) {
            Optional<Container> container = record.chestBinding().getContainer();
            if (container.isPresent()) {
                storages.add(new InventoryStorageAdapter(
                        container.get().getInventory(),
                        container.get().getInventory().getSize(),
                        "箱子 " + record.chestBinding().display(),
                        () -> container.get().update(true)
                ));
            }
        }

        if (storages.size() == 1) {
            return Optional.of(storages.get(0));
        }
        return Optional.of(new CompositeStorageAdapter(storages));
    }

    public static PetTalentRecord ensureTalents(Player owner, Pet pet) {
        PetTalentService service = PetTalentService.forPlayer(owner.getUniqueId());
        PetTalentRecord record = service.ensureRolled(
                pet.getId(),
                GraceFarmConfig.getInstance().getGraceChanceTable(),
                GraceFarmConfig.getInstance().getDimensionPocketChanceTable()
        );
        PlayerData.get(owner.getUniqueId()).save();
        return record;
    }

    private static String key(UUID owner, String petId) {
        return owner + ":" + petId.toLowerCase();
    }
}
