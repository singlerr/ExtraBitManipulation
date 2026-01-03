package com.phylogeny.extrabitmanipulation.api.jei.icon;

import net.minecraft.client.gui.GuiGraphics;

/**
 * CategoryIcon - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * JEI 카테고리 아이콘 인터페이스
 */
public interface CategoryIcon {

	void draw(GuiGraphics guiGraphics, int x, int y);

	int getWidth();

	int getHeight();
}