package lpcFoliaPlugin.utils.pluginConfig;

import org.bukkit.plugin.java.JavaPlugin;

public class PluginConfig {
	private final JavaPlugin plugin;
	private final String path;
	private final String def;
	public PluginConfig(JavaPlugin plugin, String path, String def) {
		this.plugin = plugin;
		this.path = path;
		this.def = def;
	}
	public String getConfigValue() { return plugin.getConfig().getString(path, def); }
	public void setAndSave(String value) {
		plugin.getConfig().set(path, value);
		plugin.saveConfig();
	}
}
