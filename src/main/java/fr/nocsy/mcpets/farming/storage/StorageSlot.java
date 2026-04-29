package fr.nocsy.mcpets.farming.storage;

import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

public class StorageSlot {

    private final Inventory inventory;
    private final int slot;
    private final ItemStack itemStack;

    public StorageSlot(Inventory inventory, int slot, ItemStack itemStack) {
        this.inventory = inventory;
        this.slot = slot;
        this.itemStack = itemStack;
    }

    public Inventory inventory() {
        return inventory;
    }

    public int slot() {
        return slot;
    }

    public ItemStack itemStack() {
        return itemStack;
    }
}
