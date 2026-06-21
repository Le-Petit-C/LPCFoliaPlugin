package lpcSimpMCPlugin;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.inventory.InventoryOpenEvent;
import org.bukkit.event.inventory.PrepareAnvilEvent;
import org.bukkit.inventory.AnvilInventory;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.view.AnvilView;
import org.jspecify.annotations.Nullable;

public class AnvilModifies implements Listener {

    public AnvilModifies() {}

    // ---- Remove cost limit on anvil open ----
    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryOpen(InventoryOpenEvent event) {
		//noinspection UnstableApiUsage
        if (event.getView() instanceof AnvilView view) {
			//noinspection UnstableApiUsage
            view.setMaximumRepairCost(Integer.MAX_VALUE);
        }
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onPrepareAnvil(PrepareAnvilEvent event) {
        // Strip repair_cost from the result
		stripRepairCost(event.getResult());
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryClick(InventoryClickEvent event) {
        if (event.getInventory() instanceof AnvilInventory inv)
            sanitizeInputSlots(inv);
    }

    @EventHandler(priority = EventPriority.LOWEST)
    public void onInventoryDrag(InventoryDragEvent event) {
        if (event.getInventory() instanceof AnvilInventory inv)
            sanitizeInputSlots(inv);
    }

    // ---- Utility ----

    private static void sanitizeInputSlots(AnvilInventory inv) {
		stripRepairCost(inv.getFirstItem());
		stripRepairCost(inv.getSecondItem());
    }

    private static void stripRepairCost(@Nullable ItemStack itemStack) {
        if (itemStack == null || itemStack.isEmpty()) return;
        //noinspection UnstableApiUsage
        itemStack.unsetData(DataComponentTypes.REPAIR_COST);
    }
}
