package lpcFoliaPlugin.rule;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public abstract class AbstractRule implements Rule {
	public final String name;
	private final List<String> suggestedValues;
	private @Nullable String serverDefaultStringValue;

	public AbstractRule(String name, List<String> suggestedValues) {
		this.name = name;
		this.suggestedValues = suggestedValues;
	}

	@Override public @Nullable String getServerDefaultStringValue() { return serverDefaultStringValue; }
	@Override public String getName() { return name; }
	@Override public List<String> suggestedValues() { return suggestedValues; }

	@Override public boolean setServerDefaultValueFromString(String value) {
		if(setValueFromString(value)) {
			serverDefaultStringValue = value;
			return true;
		}
		else return false;
	}

	@Override public void removeServerDefaultValue() {
		serverDefaultStringValue = null;
		resetToPluginDefault();
	}
}
