package lpcFoliaPlugin.utils;

import com.google.common.collect.ImmutableMap;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.TextComponent;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.InputStreamReader;
import java.util.Locale;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/**
 * Per-locale YAML-based localization, backed by a {@link ConcurrentHashMap}.
 * Files are loaded lazily on first request for a given locale,
 * disk-first (plugins/&lt;plugin&gt;/lang/), then jar fallback.
 * <p>
 * Usage:
 * <pre>{@code
 *   Localization loc = new Localization(plugin, "lang");
 *   String msg = loc.get(player, "anvil.too-expensive");
 * }</pre>
 */
public final class Localization {
    private static final String fallbackLocaleKey = "en_us";

    private final JavaPlugin plugin;
    private final String resourceDir;
    private final YamlConfiguration fallback;
    private final Supplier<String> consoleLocaleKey;

    private volatile ImmutableMap<String, YamlConfiguration> cache;

    /**
     * @param plugin      your plugin instance
     * @param resourceDir subdirectory under resources/ holding the lang files (e.g. "lang")
     */
    public Localization(JavaPlugin plugin, String resourceDir, Supplier<String> consoleLocaleKey) {
        this.plugin = plugin;
        this.resourceDir = resourceDir;
        this.fallback = loadBuiltin(fallbackLocaleKey);
        this.consoleLocaleKey = consoleLocaleKey;
        reload();
    }

    // ---- Public API ----

    /** Get a translated string for a raw locale string (e.g. "zh_cn"). */
    public String get(String locale, String key) {
        String normalizedLocale = normalizeLocale(locale);
        String normalizedKey = normalizeKey(key);
        YamlConfiguration lang;
        if(cache.get(normalizedLocale) instanceof YamlConfiguration _lang)
            lang = _lang;
        else {
            synchronized (this) {
                if(cache.get(normalizedLocale) instanceof YamlConfiguration _lang)
                    lang = _lang;
                else {
                    // 语言选项应该不会太多吧？不多的话直接重建map感觉就行。
                    ImmutableMap.Builder<String, YamlConfiguration> builder = ImmutableMap.builder();
                    builder.putAll(cache);
                    builder.put(normalizedLocale, lang = loadBuiltin(normalizedLocale));
                    cache = builder.build();
                }
            }
        }
        String value = lang.getString(normalizedKey);
        if (value != null) return value;
        // Fallback to English
        String fb = fallback.getString(normalizedKey);
        return fb != null ? fb : normalizedKey;
    }

    public String get(Locale locale, String key) { return get(locale.toLanguageTag(), key); }

    public String get(Player player, String key) { return get(player.locale(), key); }

    public String getConsole(String key) { return get(getConsoleLocaleKey(), key); }

    public String get(CommandSender sender, String key) {
        if(sender instanceof Player player) return get(player, key);
        else return getConsole(key);
    }

    public TextComponent getComponent(String locale, String key) { return Component.text(get(locale, key)); }
    public TextComponent getComponent(Player player, String key) { return Component.text(get(player, key)); }
    public TextComponent getComponent(CommandSender sender, String key) { return Component.text(get(sender, key)); }

    /** Get with format arguments (Java {@code String.format} syntax). */
    public String format(String locale, String key, Object... args) { return String.format(get(locale, key), args); }
    public String format(Player player, String key, Object... args) { return String.format(get(player, key), args); }
    public String formatConsole(String key, Object... args) { return String.format(getConsole(key), args); }

    public String format(CommandSender sender, String key, Object... args) {
        if(sender instanceof Player player) return format(player, key, args);
        else return formatConsole(key, args);
    }

    public TextComponent formatComponent(String locale, String key, Object... args) { return Component.text(format(locale, key, args)); }
    public TextComponent formatComponent(Player player, String key, Object... args) { return Component.text(format(player, key, args)); }
    public TextComponent formatComponent(CommandSender sender, String key, Object... args) { return Component.text(format(sender, key, args)); }

    public String getConsoleLocaleKey() { return consoleLocaleKey.get(); }

    /** Clear the cache so the next {@code get()} re-reads from resources. */
    public void reload() { cache = ImmutableMap.of(fallbackLocaleKey, fallback); }

    // ---- Internal ----

    /** Normalize locale: "zh_CN" → "zh_cn", "zh-CN" → "zh_cn". */
    static String normalizeLocale(String locale) {
        return locale.replace('-', '_').toLowerCase(Locale.ROOT);
    }

    /** camelCase / PascalCase → kebab-case: "disablePhantomSpawns" → "disable-phantom-spawns". */
    static String normalizeKey(String key) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (Character.isUpperCase(c)) {
                if (i > 0) sb.append('-');
                sb.append(Character.toLowerCase(c));
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }

    /**
     * Read the locale file from resources.
     * Returns an empty config if not found (will fall back to English).
     */
    private YamlConfiguration loadBuiltin(String locale) {
        var stream = plugin.getResource(resourceDir + "/" + locale + ".yml");
        if (stream != null) return YamlConfiguration.loadConfiguration(new InputStreamReader(stream));
        // 复用已有对象.jpg
        else return fallback == null ? new YamlConfiguration() : fallback;
    }
}
