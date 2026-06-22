package lpcFoliaPlugin.rule;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public interface Rule {
	String getName();
	String getStringValue();
	@Nullable String getServerDefaultStringValue();
	String getPluginDefaultStringValue();
	boolean setValueFromString(String value);
	boolean setServerDefaultValueFromString(String value);
	void removeServerDefaultValue();
	List<String> suggestedValues();
	default void resetToPluginDefault() {
		setValueFromString(getPluginDefaultStringValue());
	}
}
