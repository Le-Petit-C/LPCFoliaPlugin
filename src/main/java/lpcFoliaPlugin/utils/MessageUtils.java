package lpcFoliaPlugin.utils;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.command.ConsoleCommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.Set;

public final class MessageUtils {
    public interface ComponentGenerator {
        Component generate(Localization localization, String locale, boolean isExecutor);
    }
    public static void broadcast(JavaPlugin plugin, @Nullable CommandSender executor, ComponentGenerator componentGenerator, Localization localization) {
        ConsoleCommandSender console = plugin.getServer().getConsoleSender();
        console.sendMessage(componentGenerator.generate(localization, localization.getConsoleLocaleKey(), executor == console));
        Set<OfflinePlayer> operators = plugin.getServer().getOperators();
        for(Player player : plugin.getServer().getOnlinePlayers()) {
            if(operators.contains(player))
                player.sendMessage(componentGenerator.generate(localization, player.locale().toLanguageTag(), executor == player));
        }
    }
    public static void broadcastEx(JavaPlugin plugin, @NotNull CommandSender executor, ComponentGenerator componentGenerator, Localization localization, NamedTextColor executorPrefixColor) {
        broadcast(plugin, executor, (loc, locale, isExecutor)->{
            Component main = componentGenerator.generate(loc, locale, isExecutor);
            if(!isExecutor) return Component.text("[" + executor.getName() + "]: ", executorPrefixColor).append(main);
            else return main;
        }, localization);
    }
}
