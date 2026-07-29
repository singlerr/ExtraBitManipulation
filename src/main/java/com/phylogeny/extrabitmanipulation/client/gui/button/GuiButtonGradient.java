package com.phylogeny.extrabitmanipulation.client.gui.button;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class GuiButtonGradient extends GuiButtonCustom
{
	public GuiButtonGradient(int buttonId, int x, int y, int width, int height, String text, String hoverText)
	{
		super(buttonId, x, y, width, height, text, hoverText);
	}

	@Override
	protected void extractCustomRect(GuiGraphicsExtractor graphics)
	{
		int color = active ? 0xFFD7D7D7 : 0xFF505050;
		graphics.fillGradient(getX(), getY(), getRight(), getBottom(), color,
				active ? 0xFF818181 : 0xFF505050);
	}
}
