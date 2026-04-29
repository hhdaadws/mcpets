package fr.nocsy.mcpets.farming.customcrops;

import org.bukkit.Location;

public class PotSnapshot {

    private final Location location;
    private final String potId;
    private final int water;
    private final int storage;

    public PotSnapshot(Location location, String potId, int water, int storage) {
        this.location = location;
        this.potId = potId;
        this.water = water;
        this.storage = storage;
    }

    public Location location() {
        return location;
    }

    public String potId() {
        return potId;
    }

    public int water() {
        return water;
    }

    public int storage() {
        return storage;
    }

    public boolean needsWater() {
        return storage > 0 && water <= 0;
    }
}
