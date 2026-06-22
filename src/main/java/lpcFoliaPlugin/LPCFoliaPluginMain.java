package lpcFoliaPlugin;

import lpcFoliaPlugin.rule.RuleManager;
import lpcFoliaPlugin.utils.Localization;
import lpcFoliaPlugin.utils.pluginConfig.PluginConfig;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.command.*;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.jspecify.annotations.NonNull;
import rules.AnvilModifies;
import rules.ItemCleaning;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

public final class LPCFoliaPluginMain extends JavaPlugin implements CommandExecutor, TabCompleter {

    public static final String PluginId = "LPCFoliaPlugin";

    private final PluginConfig consoleLocale = new PluginConfig(this, "console-locale", "zh_cn");
    private final Localization localization = new Localization(this, "lang", consoleLocale::getConfigValue);
    private final RuleManager ruleManager = new RuleManager(this, localization);
    private final AnvilModifies anvilModifies = new AnvilModifies(ruleManager);
    private final ItemCleaning itemCleaning = new ItemCleaning(ruleManager, this);

    @Override public void onLoad() {
        getLogger().info(PluginId + " has been loaded.");
    }

    @Override
    public void onEnable() {
        saveDefaultConfig();
        PluginCommand command = getCommand("lpc");
        if(command != null) command.setTabCompleter(this);

        reload();

        getLogger().info(localization.get("zh_cn", "plugin.enabled"));

        // Register events
        getServer().getPluginManager().registerEvents(anvilModifies, this);
    }

    @Override public void onDisable() {
        getLogger().info(localization.get("en_us", "plugin.disabled"));
    }

    @Override public boolean onCommand(@NonNull CommandSender sender, @NonNull Command command,
                                       @NonNull String label, String @NonNull [] args) {
        if (!sender.hasPermission("lpc.command")) {
            sender.sendMessage(localization.getComponent(sender, "plugin.no-permission").color(NamedTextColor.DARK_RED));
            return true;
        }
        if (args.length == 0) {
            sender.sendMessage(Component.text(PluginId + " v" + getPluginMeta().getVersion()).color(NamedTextColor.YELLOW));
            return false;
        }

        switch(args[0]) {
            case "reload" -> {
                if(args.length == 1) {
                    reload();
                    sender.sendMessage(localization.getComponent(sender, "plugin.reloaded").color(NamedTextColor.GREEN));
                }
                else sender.sendMessage(localization.getComponent(sender, "plugin.reload-usage").color(NamedTextColor.DARK_RED));
            }
            case "lang" -> {
                if(args.length == 1) {
                    sender.sendMessage(localization.formatComponent(sender, "plugin.lang-value", consoleLocale.getConfigValue()).color(NamedTextColor.YELLOW));
                    sender.sendMessage(localization.getComponent(sender, "plugin.lang-usage").color(NamedTextColor.YELLOW));
                }
                else if(args.length == 2) {
                    consoleLocale.setAndSave(args[1]);
                    Component message = localization.formatComponent(sender, "plugin.lang-set", args[1]).color(NamedTextColor.GREEN);
                    if(sender instanceof Player player) message = message.append(localization.getComponent(player, "plugin.lang-set-player").color(NamedTextColor.GRAY));
                    sender.sendMessage(message);
                }
                else sender.sendMessage(localization.getComponent(sender, "plugin.lang-usage").color(NamedTextColor.DARK_RED));
            }
            case "rule" -> ruleManager.handleRule(sender, Arrays.copyOfRange(args, 1, args.length));
            default -> sender.sendMessage(localization.formatComponent(sender, "plugin.unknown-subcommand", args[0]).color(NamedTextColor.DARK_RED));
        }
        return true;
    }

    @Override public @NonNull List<String> onTabComplete(@NonNull CommandSender sender, @NonNull Command command, @NonNull String label, String @NonNull [] args) {
        if (args.length == 1) {
            return Stream.of("reload", "lang", "rule")
                    .filter(s -> StringUtils.containsIgnoreCase(s, args[0]))
                    .toList();
        }
        else if (args.length >= 2 && "rule".equalsIgnoreCase(args[0]))
            return ruleManager.tabCompleteSuggest(Arrays.copyOfRange(args, 1, args.length));
        else return List.of();
    }

    private void reload() {
        reloadConfig();
        localization.reload();
        ruleManager.reload();
    }
}
