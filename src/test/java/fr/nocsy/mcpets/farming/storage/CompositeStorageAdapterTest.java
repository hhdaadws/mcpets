package fr.nocsy.mcpets.farming.storage;

import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class CompositeStorageAdapterTest {

    @Test
    void addItemsUsesPrimaryBeforeSecondary() {
        FakeStorage primary = new FakeStorage("背包", 64);
        FakeStorage secondary = new FakeStorage("箱子", 64);
        CompositeStorageAdapter storage = new CompositeStorageAdapter(List.of(primary, secondary));

        List<ItemStack> leftovers = storage.addItems(List.of(new ItemStack(Material.WHEAT, 32)));

        assertTrue(leftovers.isEmpty());
        assertEquals(32, primary.addedAmount);
        assertEquals(0, secondary.addedAmount);
    }

    @Test
    void addItemsOverflowsIntoSecondary() {
        FakeStorage primary = new FakeStorage("背包", 10);
        FakeStorage secondary = new FakeStorage("箱子", 64);
        CompositeStorageAdapter storage = new CompositeStorageAdapter(List.of(primary, secondary));

        List<ItemStack> leftovers = storage.addItems(List.of(new ItemStack(Material.WHEAT, 32)));

        assertTrue(leftovers.isEmpty());
        assertEquals(10, primary.addedAmount);
        assertEquals(22, secondary.addedAmount);
    }

    @Test
    void addItemsReturnsLeftoversWhenAllDelegatesAreFull() {
        FakeStorage primary = new FakeStorage("背包", 10);
        FakeStorage secondary = new FakeStorage("箱子", 5);
        CompositeStorageAdapter storage = new CompositeStorageAdapter(List.of(primary, secondary));

        List<ItemStack> leftovers = storage.addItems(List.of(new ItemStack(Material.WHEAT, 32)));

        assertEquals(17, leftovers.stream().mapToInt(ItemStack::getAmount).sum());
        assertEquals(10, primary.addedAmount);
        assertEquals(5, secondary.addedAmount);
    }

    @Test
    void findFirstCustomItemSearchesPrimaryThenSecondary() {
        FakeStorage primary = new FakeStorage("背包", 0);
        FakeStorage secondary = new FakeStorage("箱子", 0);
        secondary.customSlot = new StorageSlot(null, 2, new ItemStack(Material.WHEAT_SEEDS));
        CompositeStorageAdapter storage = new CompositeStorageAdapter(List.of(primary, secondary));

        Optional<StorageSlot> found = storage.findFirstCustomItem(List.of("seed"), item -> "seed");

        assertTrue(found.isPresent());
        assertSame(secondary.customSlot, found.get());
    }

    @Test
    void removeAndUpdateAreDelegatedToOwningStorage() {
        FakeStorage primary = new FakeStorage("背包", 0);
        FakeStorage secondary = new FakeStorage("箱子", 0);
        StorageSlot secondarySlot = new StorageSlot(null, 4, new ItemStack(Material.WATER_BUCKET));
        secondary.ownedSlot = secondarySlot;
        CompositeStorageAdapter storage = new CompositeStorageAdapter(List.of(primary, secondary));

        assertTrue(storage.removeOne(secondarySlot));
        storage.update(secondarySlot, new ItemStack(Material.BUCKET));

        assertEquals(0, primary.removeCalls);
        assertEquals(1, secondary.removeCalls);
        assertEquals(0, primary.updateCalls);
        assertEquals(1, secondary.updateCalls);
    }

    private static class FakeStorage implements StorageAdapter {
        private final String description;
        private int capacity;
        private int addedAmount;
        private int removeCalls;
        private int updateCalls;
        private StorageSlot customSlot;
        private StorageSlot ownedSlot;

        private FakeStorage(String description, int capacity) {
            this.description = description;
            this.capacity = capacity;
        }

        @Override
        public Optional<StorageSlot> findFirstCustomItem(List<String> priority, Function<ItemStack, String> idResolver) {
            return Optional.ofNullable(customSlot);
        }

        @Override
        public Optional<StorageSlot> findFirstMatching(Predicate<ItemStack> matcher) {
            return Optional.ofNullable(customSlot);
        }

        @Override
        public boolean removeOne(StorageSlot slot) {
            removeCalls++;
            return owns(slot);
        }

        @Override
        public void update(StorageSlot slot, ItemStack itemStack) {
            updateCalls++;
        }

        @Override
        public List<ItemStack> addItems(Collection<ItemStack> items) {
            List<ItemStack> leftovers = new ArrayList<>();
            for (ItemStack item : items) {
                ItemStack remaining = item.clone();
                int accepted = Math.min(capacity, remaining.getAmount());
                capacity -= accepted;
                addedAmount += accepted;
                remaining.setAmount(remaining.getAmount() - accepted);
                if (remaining.getAmount() > 0) {
                    leftovers.add(remaining);
                }
            }
            return leftovers;
        }

        @Override
        public String describe() {
            return description;
        }

        @Override
        public boolean owns(StorageSlot slot) {
            return slot == ownedSlot;
        }
    }
}
