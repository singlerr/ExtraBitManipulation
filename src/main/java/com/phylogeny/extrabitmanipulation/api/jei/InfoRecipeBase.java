package com.phylogeny.extrabitmanipulation.api.jei;

import net.minecraft.client.gui.GuiGraphics;

/**
 * InfoRecipeBase - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * JEI 정보 레시피의 기본 클래스
 */
public abstract class InfoRecipeBase {

	protected final int width;
	protected final int height;

	public InfoRecipeBase(int width, int height) {
		this.width = width;
		this.height = height;
	}

	public int getWidth() {
		return width;
	}

	public int getHeight() {
		return height;
	}

	/**
	 * 레시피 정보를 그립니다.
	 */
	public abstract void draw(GuiGraphics guiGraphics);
}