package com.phylogeny.extrabitmanipulation.api.jei.icon;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphics;

/**
 * CategoryIconBase - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * JEI 카테고리 아이콘 기본 클래스
 */
public abstract class CategoryIconBase implements IDrawable {

	protected final int width;
	protected final int height;

	public CategoryIconBase(int width, int height) {
		this.width = width;
		this.height = height;
	}

	@Override
	public int getWidth() {
		return width;
	}

	@Override
	public int getHeight() {
		return height;
	}

	@Override
	public abstract void draw(GuiGraphics guiGraphics, int xOffset, int yOffset);
}