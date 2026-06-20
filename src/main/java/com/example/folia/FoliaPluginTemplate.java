package com.example.folia;

import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.concurrent.TimeUnit;

/**
 * A minimal Folia-compatible plugin template written in pure Java.
 * <p>
 * Key differences from a traditional Bukkit/Paper plugin:
 * <ul>
 *   <li>There is NO main thread. Each region ticks independently in parallel.</li>
 *   <li>Use {@code RegionScheduler}, {@code EntityScheduler},
 *       {@code GlobalRegionScheduler}, or {@code AsyncScheduler}
 *       instead of the old {@code BukkitScheduler}.</li>
 *   <li>plugin.yml MUST contain {@code folia-supported: true}.</li>
 *   <li>{@code Entity#teleport} is removed — use {@code teleportAsync} instead.</li>
 * </ul>
 */
public final class FoliaPluginTemplate extends JavaPlugin implements Listener {

    @Override
    public void onLoad() {
        getLogger().info("FoliaPluginTemplate has been loaded.");
    }

    @Override
    public void onEnable() {
        getLogger().info("FoliaPluginTemplate has been enabled.");

        // Register events
        getServer().getPluginManager().registerEvents(this, this);

        // Example: schedule a repeating task on the global region
        Bukkit.getGlobalRegionScheduler().runAtFixedRate(
                this,
                task -> getLogger().info("Global tick from FoliaPluginTemplate!"),
                1L,  // initial delay (ticks)
                20L  // period (ticks) — every second
        );

        // Example: run an async task
        Bukkit.getAsyncScheduler().runDelayed(
                this,
                task -> getLogger().info("Async task executed after 2 seconds."),
                2L,
                TimeUnit.SECONDS
        );
    }

    @Override
    public void onDisable() {
        getLogger().info("FoliaPluginTemplate has been disabled.");
    }

    /**
     * Demonstrates region-aware scheduling when a player joins.
     * The task runs on the region that owns the player entity.
     */
    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();

        // Schedule on the entity's owning region (safe for entity/world operations)
        player.getScheduler().runDelayed(
                this,
                task -> {
                    Location loc = player.getLocation();
                    player.sendMessage("§aWelcome! You are at " +
                            loc.getBlockX() + ", " +
                            loc.getBlockY() + ", " +
                            loc.getBlockZ());
                },
                null, // no callback on retire
                20L   // delay: 1 second (20 ticks)
        );

        // Schedule on the region that owns the player's location
        Bukkit.getRegionScheduler().run(
                this,
                player.getLocation(),
                task -> getLogger().info("Region-scheduled task for " + player.getName())
        );
    }
}
