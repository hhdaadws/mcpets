package fr.nocsy.mcpets.farming;

import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.PetDespawnReason;
import fr.nocsy.mcpets.data.livingpets.PetStats;
import fr.nocsy.mcpets.farming.customcrops.CropSnapshot;
import fr.nocsy.mcpets.farming.customcrops.CustomCropsFacade;
import fr.nocsy.mcpets.farming.customcrops.PotSnapshot;
import fr.nocsy.mcpets.farming.storage.StorageAdapter;
import fr.nocsy.mcpets.utils.PathFindingUtils;
import io.lumine.mythic.bukkit.BukkitAdapter;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

class GraceFarmSession extends BukkitRunnable {

    private final JavaPlugin plugin;
    private final UUID owner;
    private final String petId;
    private final Location center;
    private final GraceFarmPetControl petControl;
    private Pet pet;
    private boolean stopped;

    GraceFarmSession(JavaPlugin plugin, UUID owner, Pet pet, Location center) {
        this.plugin = plugin;
        this.owner = owner;
        this.pet = pet;
        this.petId = pet.getId();
        this.center = center;
        this.petControl = GraceFarmPetControl.forPet(pet, owner);
    }

    void start(long intervalTicks) {
        petControl.begin();
        runTaskTimer(plugin, 1L, intervalTicks);
    }

    @Override
    public void run() {
        if (stopped) {
            cancel();
            return;
        }
        Player player = Bukkit.getPlayer(owner);
        if (player == null || !player.isOnline()) {
            stop("主人离线，恩赐工作已停止。", false);
            return;
        }
        pet = Pet.getActivePetsForOwner(owner).stream()
                .filter(active -> active.getId().equalsIgnoreCase(petId))
                .findFirst()
                .orElse(null);
        if (pet == null || !pet.isStillHere()) {
            stop("宠物不在身边，恩赐工作已停止。", false);
            return;
        }
        if (!ownerStillHasPermission(player)) {
            return;
        }
        if (!GraceFarmManager.isCustomCropsAvailable()) {
            stop("CustomCrops 不可用，恩赐工作已停止。");
            return;
        }

        CustomCropsFacade facade = GraceFarmManager.customCropsFacade();
        PetTalentRecord record = GraceFarmManager.ensureTalents(player, pet);
        int petLevel = petLevel();
        Optional<StorageAdapter> storage = GraceFarmManager.resolveStorage(player, pet, record, petLevel);
        if (storage.isEmpty()) {
            stop("找不到可用仓库，恩赐工作已停止。");
            return;
        }

        Optional<GraceFarmTarget> target = selectTarget(facade, petLevel);
        if (target.isEmpty()) {
            holdAtCenter();
            return;
        }
        if (!moveCloseEnough(target.get().location())) {
            return;
        }
        perform(player, facade, storage.get(), target.get());
    }

    void cancelSilently() {
        finish(false);
    }

    void cancelAndRestore() {
        finish(true);
    }

    private void finish(boolean restoreAi) {
        stopped = true;
        petControl.finish(restoreAi && canRestoreAi());
        cancel();
    }

    private Optional<GraceFarmTarget> selectTarget(CustomCropsFacade facade, int petLevel) {
        World world = center.getWorld();
        if (world == null) {
            return Optional.empty();
        }
        int size = GraceFarmConfig.getInstance().getLevelSettings().scanSizeForPetLevel(petLevel);
        int radius = size / 2;
        int vertical = GraceFarmConfig.getInstance().getVerticalScanRadius();
        List<GraceFarmTarget> harvest = new ArrayList<>();
        List<GraceFarmTarget> plant = new ArrayList<>();
        List<GraceFarmTarget> water = new ArrayList<>();

        for (int x = center.getBlockX() - radius; x <= center.getBlockX() + radius; x++) {
            for (int z = center.getBlockZ() - radius; z <= center.getBlockZ() + radius; z++) {
                for (int y = center.getBlockY() - vertical; y <= center.getBlockY() + vertical; y++) {
                    Location location = new Location(world, x, y, z);
                    Optional<CropSnapshot> crop = facade.cropAt(location);
                    if (crop.isPresent() && GraceFarmConfig.getInstance().isHarvestable(crop.get().cropId(), crop.get().point(), crop.get().maxPoints())) {
                        harvest.add(new GraceFarmTarget(GraceFarmTarget.Type.HARVEST, location));
                        continue;
                    }
                    Optional<PotSnapshot> pot = facade.potAt(location);
                    if (pot.isPresent()) {
                        Location cropLocation = location.clone().add(0, 1, 0);
                        if (facade.cropAt(cropLocation).isEmpty() && cropLocation.getBlock().isPassable()) {
                            plant.add(new GraceFarmTarget(GraceFarmTarget.Type.PLANT, location));
                        }
                        if (pot.get().needsWater()) {
                            water.add(new GraceFarmTarget(GraceFarmTarget.Type.WATER, location));
                        }
                    }
                }
            }
        }
        Comparator<GraceFarmTarget> byDistance = Comparator.comparingDouble(target -> distanceToPet(target.location()));
        harvest.sort(byDistance);
        plant.sort(byDistance);
        water.sort(byDistance);
        if (!harvest.isEmpty()) {
            return Optional.of(harvest.getFirst());
        }
        if (!plant.isEmpty()) {
            return Optional.of(plant.getFirst());
        }
        if (!water.isEmpty()) {
            return Optional.of(water.getFirst());
        }
        return Optional.empty();
    }

    private boolean moveCloseEnough(Location target) {
        if (distanceToPet(target) <= GraceFarmConfig.getInstance().getActionDistance()) {
            return true;
        }
        PathFindingUtils.moveTo(pet.getActiveMob().getEntity(), BukkitAdapter.adapt(target.clone().add(0.5, 0, 0.5)));
        return false;
    }

    private void holdAtCenter() {
        Location station = center.clone().add(0.5, 0, 0.5);
        if (distanceToPet(station) > GraceFarmConfig.getInstance().getActionDistance()) {
            PathFindingUtils.moveTo(pet.getActiveMob().getEntity(), BukkitAdapter.adapt(station));
            return;
        }
        PathFindingUtils.forceStop(pet.getActiveMob().getEntity(), owner);
    }

    private void perform(Player player, CustomCropsFacade facade, StorageAdapter storage, GraceFarmTarget target) {
        switch (target.type()) {
            case HARVEST -> {
                boolean harvested = facade.harvest(player, target.location(), storage, this::overflow);
                if (harvested) {
                    facade.plant(player, target.location().clone().subtract(0, 1, 0), storage, GraceFarmConfig.getInstance().getSeedPriority());
                }
            }
            case PLANT -> facade.plant(player, target.location(), storage, GraceFarmConfig.getInstance().getSeedPriority());
            case WATER -> facade.water(player, target.location(), storage, GraceFarmConfig.getInstance().getWateringItemPriority());
        }
    }

    private void overflow(List<ItemStack> leftovers) {
        stop("仓库已满，恩赐工作已停止。");
    }

    private boolean ownerStillHasPermission(Player player) {
        String permission = pet.getPermission();
        if (pet.isCheckPermission() && (permission == null || !player.hasPermission(permission))) {
            pet.despawn(PetDespawnReason.DONT_HAVE_PERM);
            stop("宠物权限失效，恩赐工作已停止。", false);
            return false;
        }
        return true;
    }

    private double distanceToPet(Location target) {
        if (pet == null || !pet.isStillHere()) {
            return Double.MAX_VALUE;
        }
        return pet.getActiveMob().getEntity().getBukkitEntity().getLocation().distance(target);
    }

    private int petLevel() {
        PetStats stats = pet.getPetStats();
        if (stats == null) {
            return 1;
        }
        return Math.max(1, stats.getCurrentLevelIndex());
    }

    private void stop(String reason) {
        stop(reason, true);
    }

    private void stop(String reason, boolean restoreAi) {
        stopped = true;
        GraceFarmManager.stop(owner, petId, restoreAi);
        Player player = Bukkit.getPlayer(owner);
        if (player != null) {
            player.sendMessage("§6[MCPets] §e" + reason);
        }
    }

    private boolean canRestoreAi() {
        Player player = Bukkit.getPlayer(owner);
        return player != null && player.isOnline() && pet != null && pet.isStillHere();
    }
}
