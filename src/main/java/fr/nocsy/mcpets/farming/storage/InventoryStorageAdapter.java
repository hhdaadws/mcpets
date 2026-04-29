package fr.nocsy.mcpets.farming.storage;

import org.bukkit.Material;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

public class InventoryStorageAdapter implements StorageAdapter {

    private final Inventory inventory;
    private final int maxSlots;
    private final String description;
    private final Runnable onChange;

    public InventoryStorageAdapter(Inventory inventory, int maxSlots, String description, Runnable onChange) {
        this.inventory = inventory;
        this.maxSlots = Math.min(inventory.getSize(), Math.max(0, maxSlots));
        this.description = description;
        this.onChange = onChange == null ? () -> {} : onChange;
    }

    @Override
    public Optional<StorageSlot> findFirstCustomItem(List<String> priority, Function<ItemStack, String> idResolver) {
        if (priority != null && !priority.isEmpty()) {
            for (String wanted : priority) {
                Optional<StorageSlot> found = findFirstMatching(item -> wanted.equalsIgnoreCase(idResolver.apply(item)));
                if (found.isPresent()) {
                    return found;
                }
            }
            return Optional.empty();
        }
        return findFirstMatching(item -> {
            String id = idResolver.apply(item);
            return id != null && !id.isBlank();
        });
    }

    @Override
    public Optional<StorageSlot> findFirstMatching(Predicate<ItemStack> matcher) {
        for (int slot = 0; slot < maxSlots; slot++) {
            ItemStack item = inventory.getItem(slot);
            if (isEmpty(item)) {
                continue;
            }
            if (matcher.test(item)) {
                return Optional.of(new StorageSlot(inventory, slot, item));
            }
        }
        return Optional.empty();
    }

    @Override
    public boolean removeOne(StorageSlot slot) {
        ItemStack item = slot.itemStack();
        if (isEmpty(item)) {
            return false;
        }
        if (item.getAmount() <= 1) {
            slot.inventory().setItem(slot.slot(), null);
        } else {
            item.setAmount(item.getAmount() - 1);
            slot.inventory().setItem(slot.slot(), item);
        }
        onChange.run();
        return true;
    }

    @Override
    public void update(StorageSlot slot, ItemStack itemStack) {
        if (isEmpty(itemStack)) {
            slot.inventory().setItem(slot.slot(), null);
        } else {
            slot.inventory().setItem(slot.slot(), itemStack);
        }
        onChange.run();
    }

    @Override
    public List<ItemStack> addItems(Collection<ItemStack> items) {
        List<ItemStack> leftovers = new ArrayList<>();
        for (ItemStack input : items) {
            if (isEmpty(input)) {
                continue;
            }
            ItemStack remaining = input.clone();
            mergeIntoExisting(remaining);
            if (remaining.getAmount() > 0) {
                fillEmptySlots(remaining);
            }
            if (remaining.getAmount() > 0) {
                leftovers.add(remaining);
            }
        }
        if (leftovers.size() != items.size()) {
            onChange.run();
        }
        return leftovers;
    }

    @Override
    public String describe() {
        return description;
    }

    @Override
    public boolean owns(StorageSlot slot) {
        return slot != null && slot.inventory() == inventory;
    }

    private void mergeIntoExisting(ItemStack remaining) {
        List<Integer> slots = occupiedSlots();
        for (int slot : slots) {
            if (remaining.getAmount() <= 0) {
                return;
            }
            ItemStack current = inventory.getItem(slot);
            if (isEmpty(current) || !current.isSimilar(remaining)) {
                continue;
            }
            int movable = Math.min(remaining.getAmount(), current.getMaxStackSize() - current.getAmount());
            if (movable <= 0) {
                continue;
            }
            current.setAmount(current.getAmount() + movable);
            remaining.setAmount(remaining.getAmount() - movable);
            inventory.setItem(slot, current);
        }
    }

    private void fillEmptySlots(ItemStack remaining) {
        for (int slot = 0; slot < maxSlots; slot++) {
            if (remaining.getAmount() <= 0) {
                return;
            }
            ItemStack current = inventory.getItem(slot);
            if (!isEmpty(current)) {
                continue;
            }
            ItemStack placed = remaining.clone();
            placed.setAmount(Math.min(remaining.getAmount(), placed.getMaxStackSize()));
            inventory.setItem(slot, placed);
            remaining.setAmount(remaining.getAmount() - placed.getAmount());
        }
    }

    private List<Integer> occupiedSlots() {
        List<Integer> slots = new ArrayList<>();
        for (int slot = 0; slot < maxSlots; slot++) {
            if (!isEmpty(inventory.getItem(slot))) {
                slots.add(slot);
            }
        }
        slots.sort(Comparator.naturalOrder());
        return slots;
    }

    private static boolean isEmpty(ItemStack item) {
        return item == null || item.getType() == Material.AIR || item.getAmount() <= 0;
    }
}
