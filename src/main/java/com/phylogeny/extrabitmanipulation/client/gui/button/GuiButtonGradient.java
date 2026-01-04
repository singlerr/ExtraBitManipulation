package com.phylogeny.extrabitmanipulation.client.gui.button;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Gradient button class - Ported to Fabric 1.20.4 Mojang mappings
 */
public class GuiButtonGradient extends GuiButtonCustom {

	public GuiButtonGradient(int buttonId, int x, int y, int widthIn, int heightIn, String text, String hoverText) {
		super(buttonId, x, y, widthIn, heightIn, text, hoverText);
	}

	@Override
	protected void drawCustomRect(GuiGraphics guiGraphics) {
		// Gradient colors: active vs inactive state
		int colorTop = active ? 0xFFD7B4F7 : 0xFF505050;    // -2631721 : -11513776
		int colorBottom = active ? 0xFF817C81 : 0xFF505050;  // -8289919 : -11513776
		guiGraphics.fillGradient(getX(), getY(), getX() + width, getY() + height, colorTop, colorBottom);
	}

}