package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigProperty - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 일반 설정 속성 래퍼 클래스
 */
public class ConfigProperty {
	private final String name;
	private Object value;

	public ConfigProperty(String name, Object defaultValue) {
		this.name = name;
		this.value = defaultValue;
	}

	public String getName() {
		return name;
	}

	public Object getValue() {
		return value;
	}

	public void setValue(Object value) {
		this.value = value;
	}

	public int getInt() {
		if (value instanceof Number) {
			return ((Number) value).intValue();
		}
		return 0;
	}

	public double getDouble() {
		if (value instanceof Number) {
			return ((Number) value).doubleValue();
		}
		return 0.0;
	}

	public boolean getBoolean() {
		if (value instanceof Boolean) {
			return (Boolean) value;
		}
		return false;
	}

	public String getString() {
		return value != null ? value.toString() : "";
	}
}