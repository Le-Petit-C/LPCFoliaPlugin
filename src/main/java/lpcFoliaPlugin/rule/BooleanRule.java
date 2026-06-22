package lpcFoliaPlugin.rule;

import java.util.List;

public class BooleanRule extends AbstractRule {
	private static final List<String> suggestedValues = List.of(Boolean.toString(true), Boolean.toString(false));
	private boolean value;
	private final boolean defaultValue;

	public BooleanRule(String name, boolean defaultValue) {
		super(name, suggestedValues);
		value = this.defaultValue = defaultValue;
	}

	public boolean getValue() { return value; }

	@Override public String getStringValue() { return Boolean.toString(value); }

	@Override public String getPluginDefaultStringValue() { return Boolean.toString(defaultValue); }

	@Override public boolean setValueFromString(String value) {
		boolean b = Boolean.parseBoolean(value);
		if (!Boolean.toString(b).equalsIgnoreCase(value)) return false;
		else {
			this.value = b;
			return true;
		}
	}

	@Override public void resetToPluginDefault() { value = defaultValue; }
}
