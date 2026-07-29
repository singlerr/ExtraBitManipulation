package com.phylogeny.extrabitmanipulation.client.gui.button;

import net.minecraft.client.gui.GuiGraphicsExtractor;

public class GuiButtonSelect extends GuiButtonCustom
{
	protected final int colorFirst;
	protected final int colorSecond;

	public GuiButtonSelect(int buttonId, int x, int y, int width, int height, String text,
			String hoverText, int colorFirst, int colorSecond)
	{
		super(buttonId, x, y, width, height, text, hoverText);
		this.colorFirst = colorFirst;
		this.colorSecond = colorSecond;
	}

	@Override
	protected void extractCustomRect(GuiGraphicsExtractor graphics)
	{
		graphics.fill(getX(), getY(), getRight(), getBottom(), selected ? colorFirst : colorSecond);
	}
}
