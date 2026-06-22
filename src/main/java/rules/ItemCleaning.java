package rules;

import com.destroystokyo.paper.event.server.ServerTickEndEvent;
import lpcFoliaPlugin.rule.BooleanRule;
import lpcFoliaPlugin.rule.RuleManager;
import org.bukkit.Bukkit;
import org.bukkit.Chunk;
import org.bukkit.World;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.HandlerList;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

/**
 * Makes item entities in non-entity-ticking (lazy) chunks still tick age,
 * so they naturally despawn after {@value #DESPAWN_AGE} ticks (5 minutes).
 * <p>
 * In Folia, chunks at {@link Chunk.LoadLevel#TICKING} or
 * {@link Chunk.LoadLevel#BORDER} do not tick entities, so items there
 * would never despawn. This rule fixes that by manually incrementing
 * their {@code ticksLived}.
 * <p>
 * <b>Threading strategy (Folia):</b>
 * <ol>
 * <li>{@link ServerTickEndEvent} fires per region on that region's own
 *     thread. Each region iterates all loaded chunks.</li>
 * <li>{@link Bukkit#isOwnedByCurrentRegion} filters chunks to only the
 *     current region — zero exceptions, no cross-region access.</li>
 * <li>The listener is <em>dynamically registered/unregistered</em> via
 *     {@link BooleanRule#valueChangedCallback} — zero overhead when the
 *     rule is disabled.</li>
 * </ol>
 */
public class ItemCleaning implements Listener {
	private final BooleanRule itemTicksAgeInLazyChunks;
	private static final int DESPAWN_AGE = 6000;
	private final JavaPlugin plugin;
	private boolean listenerRegistered;

	public ItemCleaning(RuleManager ruleManager, JavaPlugin plugin) {
		this.plugin = plugin;
		itemTicksAgeInLazyChunks = new BooleanRule("itemTicksAgeInLazyChunks", false, this::syncListenerState);
		ruleManager.registerRules(itemTicksAgeInLazyChunks);
	}

	private void syncListenerState() {
		boolean shouldRegister = itemTicksAgeInLazyChunks.getValue();
		if (shouldRegister && !listenerRegistered) {
			plugin.getServer().getPluginManager().registerEvents(this, plugin);
			listenerRegistered = true;
		} else if (!shouldRegister && listenerRegistered) {
			HandlerList.unregisterAll(this);
			listenerRegistered = false;
		}
	}

	@EventHandler public void onServerTickEnd(ServerTickEndEvent event) {
		for (World world : Bukkit.getWorlds()) {
			for (Chunk chunk : world.getLoadedChunks()) {
				if (!Bukkit.isOwnedByCurrentRegion(world, chunk.getX(), chunk.getZ())) continue;
				if (!chunk.isLoaded()) continue;
				if (chunk.getLoadLevel() == Chunk.LoadLevel.ENTITY_TICKING) continue;
				for (Entity entity : chunk.getEntities()) {
					if (!(entity instanceof Item item) || item.isDead()) continue;
					int newAge = item.getTicksLived() + 1;
					item.setTicksLived(newAge);
					if (newAge >= DESPAWN_AGE) item.remove();
				}
			}
		}
	}
}
