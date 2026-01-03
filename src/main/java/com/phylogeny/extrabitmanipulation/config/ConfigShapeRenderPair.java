package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigShapeRenderPair - Fabric 1.20.4 (Forge Config API Port)
 * 
 * Shape 렌더링 색상 쌍 설정
 */
public class ConfigShapeRenderPair {
	private final int colorAdd;
	private final int colorRemove;

	public ConfigShapeRenderPair(int colorAdd, int colorRemove) {
		this.colorAdd = colorAdd;
		this.colorRemove = colorRemove;
	}

	/**
	 * 기본 설정에서 색상 쌍 가져오기
	 */
	public static ConfigShapeRenderPair getDefault() {
		return new ConfigShapeRenderPair(
				ConfigShapeRender.getPreviewColorAdd(),
				ConfigShapeRender.getPreviewColorRemove());
	}

	public int getColorAdd() {
		return colorAdd;
	}

	public int getColorRemove() {
		return colorRemove;
	}

	public float getColorAddRed() {
		return ((colorAdd >> 16) & 0xFF) / 255.0f;
	}

	public float getColorAddGreen() {
		return ((colorAdd >> 8) & 0xFF) / 255.0f;
	}

	public float getColorAddBlue() {
		return (colorAdd & 0xFF) / 255.0f;
	}

	public float getColorRemoveRed() {
		return ((colorRemove >> 16) & 0xFF) / 255.0f;
	}

	public float getColorRemoveGreen() {
		return ((colorRemove >> 8) & 0xFF) / 255.0f;
	}

	public float getColorRemoveBlue() {
		return (colorRemove & 0xFF) / 255.0f;
	}
}