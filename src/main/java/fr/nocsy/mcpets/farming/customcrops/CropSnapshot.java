package fr.nocsy.mcpets.farming.customcrops;

import org.bukkit.Location;

public class CropSnapshot {

    private final Location location;
    private final String cropId;
    private final int point;
    private final int maxPoints;

    public CropSnapshot(Location location, String cropId, int point, int maxPoints) {
        this.location = location;
        this.cropId = cropId;
        this.point = point;
        this.maxPoints = maxPoints;
    }

    public Location location() {
        return location;
    }

    public String cropId() {
        return cropId;
    }

    public int point() {
        return point;
    }

    public int maxPoints() {
        return maxPoints;
    }
}
