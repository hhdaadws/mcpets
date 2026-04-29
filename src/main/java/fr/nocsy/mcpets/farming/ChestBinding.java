package fr.nocsy.mcpets.farming;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.World;
import org.bukkit.block.Block;
import org.bukkit.block.Container;

import java.util.Optional;

public class ChestBinding {

    private final String worldName;
    private final int x;
    private final int y;
    private final int z;

    public ChestBinding(String worldName, int x, int y, int z) {
        this.worldName = worldName;
        this.x = x;
        this.y = y;
        this.z = z;
    }

    public static ChestBinding from(Location location) {
        return new ChestBinding(location.getWorld().getName(), location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    public static ChestBinding deserialize(String raw) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String[] parts = raw.split(",");
        if (parts.length != 4) {
            return null;
        }
        try {
            return new ChestBinding(parts[0], Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    public Optional<Container> getContainer() {
        World world = Bukkit.getWorld(worldName);
        if (world == null || !world.isChunkLoaded(x >> 4, z >> 4)) {
            return Optional.empty();
        }
        Block block = world.getBlockAt(x, y, z);
        if (block.getState() instanceof Container container) {
            return Optional.of(container);
        }
        return Optional.empty();
    }

    public Location toLocation() {
        World world = Bukkit.getWorld(worldName);
        if (world == null) {
            return null;
        }
        return new Location(world, x, y, z);
    }

    public String serialize() {
        return worldName + "," + x + "," + y + "," + z;
    }

    public String display() {
        return worldName + " " + x + " " + y + " " + z;
    }
}
