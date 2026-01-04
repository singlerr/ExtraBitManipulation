package com.phylogeny.extrabitmanipulation.client.gui.button;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Selectable button class - Ported to Fabric 1.20.4 Mojang mappings
 */
public class GuiButtonSelect extends GuiButtonCustom {
	protected int colorFirst, colorSecond;

	public GuiButtonSelect(int buttonId, int x, int y, int width, int height, String text, String hoverText,
			int colorFirst, int colorSecond) {
		super(buttonId, x, y, width, height, text, hoverText);
		this.colorFirst = colorFirst;
		this.colorSecond = colorSecond;
	}

	@Override
	protected void drawCustomRect(GuiGraphics guiGraphics) {
		// Fill with selected or unselected color
		guiGraphics.fill(getX(), getY(), getX() + width, getY() + height, selected ? colorFirst : colorSecond);
	}

}