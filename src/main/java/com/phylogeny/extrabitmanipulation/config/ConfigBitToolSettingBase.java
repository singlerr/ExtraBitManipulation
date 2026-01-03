package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigBitToolSettingBase - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 비트 도구 설정의 기본 클래스
 */
public abstract class ConfigBitToolSettingBase implements ConfigNamed {
	protected final String name;
	protected final String key;
	protected final String tooltipKey;

	public ConfigBitToolSettingBase(String name, String key, String tooltipKey) {
		this.name = name;
		this.key = key;
		this.tooltipKey = tooltipKey;
	}

	public ConfigBitToolSettingBase(String name, String key) {
		this(name, key, "tooltip.extrabitmanipulation." + key);
	}

	@Override
	public String getName() {
		return name;
	}

	@Override
	public String getKey() {
		return key;
	}

	public String getTooltipKey() {
		return tooltipKey;
	}

	/**
	 * NBT 키 가져오기
	 */
	public String getNbtKey() {
		return key;
	}
}