package lpcSimpMCPlugin;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.jspecify.annotations.Nullable;

public class AnvilModifies implements Listener {
    @EventHandler public void onPrepareAnvil(PrepareAnvilEvent event) {
        removeAnvilPunishment(event.getResult());
    }
    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClicked(InventoryClickEvent event) {
        if (event.getInventory() instanceof AnvilInventory inventory) {
			removeAnvilPunishment(inventory.getFirstItem());
			removeAnvilPunishment(inventory.getSecondItem());
        }
    }

    private static void removeAnvilPunishment(@Nullable ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) return;
		//noinspection UnstableApiUsage
		itemStack.unsetData(DataComponentTypes.REPAIR_COST);
    }
}
