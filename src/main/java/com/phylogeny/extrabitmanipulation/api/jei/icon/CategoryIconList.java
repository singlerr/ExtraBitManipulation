package com.phylogeny.extrabitmanipulation.api.jei.icon;

import java.util.List;
import net.minecraft.client.gui.GuiGraphics;

/**
 * CategoryIconList - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * 여러 CategoryIcon을 담는 리스트 아이콘
 */
public class CategoryIconList extends CategoryIconBase {

	private final List<CategoryIcon> icons;

	public CategoryIconList(List<CategoryIcon> icons, int width, int height) {
		super(width, height);
		this.icons = icons;
	}

	@Override
	public void draw(GuiGraphics guiGraphics, int xOffset, int yOffset) {
		if (icons != null && !icons.isEmpty()) {
			int index = (int) ((System.currentTimeMillis() / 1000) % icons.size());
			icons.get(index).draw(guiGraphics, xOffset, yOffset);
		}
	}
}