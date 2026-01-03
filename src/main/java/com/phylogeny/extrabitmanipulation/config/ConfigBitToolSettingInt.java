package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigBitToolSettingInt - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Integer 타입 비트 도구 설정
 */
public class ConfigBitToolSettingInt extends ConfigBitToolSettingBase {
	private final int defaultValue;
	private final int minValue;
	private final int maxValue;

	public ConfigBitToolSettingInt(String name, String key, int defaultValue, int minValue, int maxValue) {
		super(name, key);
		this.defaultValue = defaultValue;
		this.minValue = minValue;
		this.maxValue = maxValue;
	}

	public ConfigBitToolSettingInt(String name, String key, String tooltipKey, int defaultValue, int minValue,
			int maxValue) {
		super(name, key, tooltipKey);
		this.defaultValue = defaultValue;
		this.minValue = minValue;
		this.maxValue = maxValue;
	}

	public int getDefaultValue() {
		return defaultValue;
	}

	public int getMinValue() {
		return minValue;
	}

	public int getMaxValue() {
		return maxValue;
	}

	/**
	 * 값을 범위 내로 클램프
	 */
	public int clamp(int value) {
		return Math.max(minValue, Math.min(maxValue, value));
	}

	/**
	 * NBT 태그에서 값 읽기
	 */
	public int readFromNbt(net.minecraft.nbt.CompoundTag tag) {
		if (tag.contains(getNbtKey())) {
			return clamp(tag.getInt(getNbtKey()));
		}
		return defaultValue;
	}

	/**
	 * NBT 태그에 값 쓰기
	 */
	public void writeToNbt(net.minecraft.nbt.CompoundTag tag, int value) {
		tag.putInt(getNbtKey(), clamp(value));
	}
}