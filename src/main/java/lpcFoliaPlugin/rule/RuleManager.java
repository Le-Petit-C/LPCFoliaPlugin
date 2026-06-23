package lpcFoliaPlugin.rule;

import lpcFoliaPlugin.utils.Localization;
import lpcFoliaPlugin.utils.MessageUtils;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.event.ClickEvent;
import net.kyori.adventure.text.event.HoverEvent;
import net.kyori.adventure.text.format.NamedTextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.apache.commons.lang3.StringUtils;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.io.IOException;
import java.util.*;
import java.util.function.Function;

/**
 * Carpet-style rules — one config for the whole server instance.
 * Backed by a single {@code rules.yml} file under the plugin data folder.
 */
public final class RuleManager {
    private final HashMap<String, Rule> rules = new HashMap<>();
    public void registerRules(Rule... rules) {
        for (Rule rule : rules)
            this.rules.put(rule.getName(), rule);
    }

    private final JavaPlugin plugin;
    private final Localization localization;
    private final File file;

    public RuleManager(JavaPlugin plugin, Localization localization) {
        this.plugin = plugin;
        this.localization = localization;
        this.file = new File(plugin.getDataFolder(), "rules.yml");
    }

    private void sendFormattedMessage(Function<Component, Component> componentWrapper, CommandSender sender, String key, Object... args) {
        sender.sendMessage(componentWrapper.apply(localization.formatComponent(sender, key, args)));
    }

    private void sendFormattedMessage(NamedTextColor color, CommandSender sender, String key, Object... args) {
        sendFormattedMessage(component->component.color(color), sender, key, args);
    }

    private void sendMessage(CommandSender sender, String key) {
        sender.sendMessage(localization.get(sender, key));
    }

    private void sendMismatchMessage(CommandSender sender, String mismatchedKey) {
        sendFormattedMessage(NamedTextColor.DARK_RED, sender, "rule-manager.rule-mismatch", mismatchedKey);
    }

    private Component generateRuleValueComponent(Rule rule, CommandSender sender, String value) {
        if(rule.getStringValue().equals(value))
            return Component.text(value, NamedTextColor.YELLOW, TextDecoration.UNDERLINED);
        else {
            return Component.text(value, NamedTextColor.GREEN)
                .clickEvent(ClickEvent.suggestCommand(String.format("/lpc rule %s %s", rule.getName(), value)))
                .hoverEvent(HoverEvent.showText(
                    localization.formatComponent(sender, "rule-manager.hover-switch-to", value)
                        .color(NamedTextColor.GRAY)));
        }
    }

    public void handleRule(CommandSender sender, String[] subArgs) {
        if(subArgs.length == 0) {
            sendMessage(sender, "rule-manager.command-usage");
            return;
        }

        switch(subArgs[0]) {
            case "setDefault" -> {
                if (subArgs.length == 3) {
                    Rule rule = this.rules.get(subArgs[1]);
                    if(rule != null) {
                        if(rule.setServerDefaultValueFromString(subArgs[2])) {
                            MessageUtils.broadcastEx(plugin, sender, (localization, locale, _)->
                                    localization.formatComponent(locale, "rule-manager.default-set", rule.getName(), rule.getStringValue())
                                        .color(NamedTextColor.GRAY),
                                localization, NamedTextColor.GRAY);
                            save();
                        }
                        else sendFormattedMessage(NamedTextColor.DARK_RED, sender, "rule-manager.default-set-failed", rule.getName(), rule.getStringValue());
                    }
                    else sendMismatchMessage(sender, subArgs[1]);
                }
                else sendMessage(sender, "rule-manager.command-usage-set-default");
            }
            case "removeDefault" -> {
                if (subArgs.length == 2) {
                    Rule rule = this.rules.get(subArgs[1]);
                    if(rule != null) {
                        rule.removeServerDefaultValue();
                        MessageUtils.broadcastEx(plugin, sender, (localization, locale, _) ->
                            localization.formatComponent(locale, "rule-manager.default-remove", rule.getName())
                                .color(NamedTextColor.GRAY),
                            localization, NamedTextColor.GRAY);
                        save();
                    }
                    else sendMismatchMessage(sender, subArgs[1]);
                }
                else sendMessage(sender, "rule-manager.command-usage-remove-default");
            }
            default -> {
                Rule rule = this.rules.get(subArgs[0]);
                if (rule != null) {
                    if(subArgs.length == 1) {
                        sender.sendMessage(Component.text(rule.getName(), NamedTextColor.WHITE, TextDecoration.BOLD));
                        sendMessage(sender, "rule." + rule.getName());
                        sendFormattedMessage(NamedTextColor.WHITE, sender, "rule-manager.rule-current-value", rule.getStringValue());
                        String ruleServerDefaultValue = rule.getServerDefaultStringValue();
                        if(ruleServerDefaultValue != null) {
                            sender.sendMessage(
                                localization.getComponent(sender, "rule-manager.rule-server-default-value").color(NamedTextColor.WHITE)
                                    .append(generateRuleValueComponent(rule, sender, ruleServerDefaultValue))
                            );
                        }
                        sender.sendMessage(
                            localization.getComponent(sender, "rule-manager.rule-plugin-default-value").color(NamedTextColor.WHITE)
                                .append(generateRuleValueComponent(rule, sender, rule.getPluginDefaultStringValue()))
                        );
                        Component valuesComponent = localization.getComponent(sender, "rule-manager.rule-suggested-values").color(NamedTextColor.WHITE);
                        valuesComponent = valuesComponent.append(Component.text("[ ", NamedTextColor.AQUA));
                        boolean isFirst = true;
                        for(String suggestedValue : rule.suggestedValues()) {
                            if(isFirst) isFirst = false;
                            else valuesComponent = valuesComponent.append(Component.text(" , ", NamedTextColor.AQUA));
                            valuesComponent = valuesComponent.append(generateRuleValueComponent(rule, sender, suggestedValue));
                        }
                        valuesComponent = valuesComponent.append(Component.text(" ]", NamedTextColor.AQUA));
                        sender.sendMessage(valuesComponent);
                    }
                    else if(subArgs.length == 2) {
                        if (rule.setValueFromString(subArgs[1])) {
                            MessageUtils.broadcastEx(plugin, sender, (localization, locale, isExecutor)->{
                                Component body = localization.formatComponent(locale, "rule-manager.value-set", rule.getName(), rule.getStringValue());
                                if(isExecutor) return body.appendSpace().append(
                                    localization.getComponent(sender, "rule-manager.change-permanently").color(NamedTextColor.AQUA)
                                    .clickEvent(ClickEvent.suggestCommand(String.format("/lpc rule setDefault %s %s", rule.getName(), rule.getStringValue())))
                                    .hoverEvent(HoverEvent.showText(localization.getComponent(sender, "rule-manager.change-permanently-hover")))
                                );
                                else return body.color(NamedTextColor.GRAY);
                                },
                                localization, NamedTextColor.GRAY);
                        }
                        else sendFormattedMessage(NamedTextColor.DARK_RED, sender, "rule-manager.value-set-failed", rule.getName(), rule.getStringValue());
                    }
                    else sendMessage(sender, "rule-manager.command-usage");
                }
                else sendMismatchMessage(sender, subArgs[0]);
            }
        }
    }

    public List<String> tabCompleteSuggest(String[] subArgs) {
        if(subArgs.length == 1 || (subArgs.length == 2 && ("setDefault".equalsIgnoreCase(subArgs[0]) || "removeDefault".equalsIgnoreCase(subArgs[0])))) {
            boolean isRemoveDefault = "removeDefault".equalsIgnoreCase(subArgs[0]);
            String ruleNameToComplete = subArgs[subArgs.length - 1];
            ArrayList<String> suggestedValues = new ArrayList<>();
            for(Map.Entry<String, Rule> entry : rules.entrySet()) {
                if((!isRemoveDefault || entry.getValue().getServerDefaultStringValue() != null)
                    && StringUtils.containsIgnoreCase(entry.getKey(), ruleNameToComplete))
                    suggestedValues.add(entry.getKey());
            }
            if(subArgs.length == 1 && StringUtils.containsIgnoreCase("setDefault", ruleNameToComplete))
                suggestedValues.add("setDefault");
            if(subArgs.length == 1 && StringUtils.containsIgnoreCase("removeDefault", ruleNameToComplete))
                suggestedValues.add("removeDefault");
            suggestedValues.sort(String::compareTo);
            return suggestedValues;
        }
        else if(subArgs.length == 2 || (subArgs.length == 3 && "setDefault".equalsIgnoreCase(subArgs[0]))) {
            Rule rule = rules.get(subArgs[subArgs.length - 2]);
            if(rule != null) return rule.suggestedValues().stream().filter(s -> StringUtils.containsIgnoreCase(s, subArgs[subArgs.length - 1])).toList();
        }
        return List.of();
    }

    // ---- lifecycle ----

    public void reload() {
        YamlConfiguration yamlRules = YamlConfiguration.loadConfiguration(file);
        for(String key : rules.keySet()) {
            Rule rule = rules.get(key);
            if(rule != null) rule.setServerDefaultValueFromString(yamlRules.getString(key));
            else plugin.getLogger().warning(localization.formatConsole("rule-manager.load-mismatch", key));
        }
    }

    // ---- internal ----

    private void save() {
        try {
            YamlConfiguration yamlRules = YamlConfiguration.loadConfiguration(file);
            for(Rule rule : rules.values())
                yamlRules.set(rule.getName(), rule.getServerDefaultStringValue());
            yamlRules.save(file);
        } catch (IOException e) {
            MessageUtils.broadcast(plugin, null,
                (localization, locale, _)->
                    localization.formatComponent(locale, "rule-manager.fail-save", e.getMessage()).color(NamedTextColor.DARK_RED),
                localization);
        }
    }
}
