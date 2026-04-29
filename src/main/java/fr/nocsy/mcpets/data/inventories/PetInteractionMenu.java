package fr.nocsy.mcpets.data.inventories;

import fr.nocsy.mcpets.data.Items;
import fr.nocsy.mcpets.data.Pet;
import fr.nocsy.mcpets.data.config.GlobalConfig;
import fr.nocsy.mcpets.data.config.Language;
import fr.nocsy.mcpets.farming.PetTalentLore;
import lombok.Getter;
import org.bukkit.entity.Player;
import org.bukkit.inventory.Inventory;
import org.bukkit.inventory.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

public class PetInteractionMenu {

    @Getter
    private static final String title = Language.INVENTORY_PETS_MENU_INTERACTIONS.getMessage();

    @Getter
    private final Inventory inventory;

    public PetInteractionMenu(@NotNull final Pet pet, final UUID owner) {
        // If the taming is incomplete then there is no pet menu available
        if (pet.getTamingProgress() < 1) {
            inventory = null;
            return;
        }
        pet.setOwner(owner);
        inventory = new PetInventoryHolder(9, title, PetInventoryHolder.Type.PET_INTERACTION_MENU).getInventory();

        if (GlobalConfig.getInstance().isActivateBackMenuIcon())
            inventory.setItem(0, Items.PETMENU.getItem());
        if (pet.hasSkins())
            inventory.setItem(2, Items.SKINS.getItem());
        if (GlobalConfig.getInstance().isNameable())
            inventory.setItem(3, Items.RENAME.getItem());
        if (GlobalConfig.getInstance().isMountable() && pet.isMountable())
            inventory.setItem(5, Items.MOUNT.getItem());
        if (!pet.getSignals().isEmpty() && pet.isEnableSignalStickFromMenu())
            inventory.setItem(6, pet.getSignalStick());
        if (pet.getInventorySize() > 0)
            inventory.setItem(7, Items.INVENTORY.getItem());
        ItemStack info = pet.buildItem(Items.petInfo(pet), true, null, null, null, null, 0, null);
        inventory.setItem(4, PetTalentLore.applyStoredTalents(owner, pet, info));
    }

    public void open(final Player p) {
        if (inventory != null)
            p.openInventory(inventory);
    }
}
