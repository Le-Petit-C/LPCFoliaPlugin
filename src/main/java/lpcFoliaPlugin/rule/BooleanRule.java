package lpcFoliaPlugin.rule;

import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BooleanRule extends AbstractRule {
	private static final List<String> suggestedValues = List.of(Boolean.toString(true), Boolean.toString(false));
	private boolean value;
	private final boolean defaultValue;
	public @Nullable Runnable valueChangedCallback;

	public BooleanRule(String name, boolean defaultValue, @Nullable Runnable valueChangedCallback) {
		super(name, suggestedValues);
		value = this.defaultValue = defaultValue;
		this.valueChangedCallback = valueChangedCallback;
	}

	public BooleanRule(String name, boolean defaultValue) {
		this(name, defaultValue, null);
	}

	public boolean getValue() { return value; }
	public void setValue(boolean value) {
		if(value != this.value) {
			this.value = value;
			if(valueChangedCallback != null)
				valueChangedCallback.run();
		}
	}

	@Override public String getStringValue() { return Boolean.toString(value); }
	@Override public String getPluginDefaultStringValue() { return Boolean.toString(defaultValue); }

	@Override public boolean setValueFromString(String value) {
		boolean b = Boolean.parseBoolean(value);
		if (!Boolean.toString(b).equalsIgnoreCase(value)) return false;
		else {
			setValue(b);
			return true;
		}
	}

	@Override public void resetToPluginDefault() { setValue(defaultValue); }
}
