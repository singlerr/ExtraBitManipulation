package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigBitToolSettingBoolean - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Boolean 타입 비트 도구 설정
 */
public class ConfigBitToolSettingBoolean extends ConfigBitToolSettingBase {
	private final boolean defaultValue;

	public ConfigBitToolSettingBoolean(String name, String key, boolean defaultValue) {
		super(name, key);
		this.defaultValue = defaultValue;
	}

	public ConfigBitToolSettingBoolean(String name, String key, String tooltipKey, boolean defaultValue) {
		super(name, key, tooltipKey);
		this.defaultValue = defaultValue;
	}

	public boolean getDefaultValue() {
		return defaultValue;
	}

	/**
	 * NBT 태그에서 값 읽기
	 */
	public boolean readFromNbt(net.minecraft.nbt.CompoundTag tag) {
		if (tag.contains(getNbtKey())) {
			return tag.getBoolean(getNbtKey());
		}
		return defaultValue;
	}

	/**
	 * NBT 태그에 값 쓰기
	 */
	public void writeToNbt(net.minecraft.nbt.CompoundTag tag, boolean value) {
		tag.putBoolean(getNbtKey(), value);
	}
}