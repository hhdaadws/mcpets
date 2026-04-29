package fr.nocsy.mcpets.farming;

import org.bukkit.Location;

class GraceFarmTarget {

    enum Type {
        HARVEST,
        PLANT,
        WATER
    }

    private final Type type;
    private final Location location;

    GraceFarmTarget(Type type, Location location) {
        this.type = type;
        this.location = location;
    }

    Type type() {
        return type;
    }

    Location location() {
        return location;
    }
}
