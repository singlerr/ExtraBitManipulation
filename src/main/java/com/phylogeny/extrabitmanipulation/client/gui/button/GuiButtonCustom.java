package com.phylogeny.extrabitmanipulation.client.gui.button;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public abstract class GuiButtonCustom extends GuiButtonBase
{
	protected float textOffsetX;
	protected float textOffsetY;

	public GuiButtonCustom(int buttonId, int x, int y, int width, int height, String text, String hoverText)
	{
		super(buttonId, x, y, width, height, text, hoverText);
	}

	public void setTextOffsetX(float textOffsetX)
	{
		this.textOffsetX = textOffsetX;
	}

	public void setTextOffsetY(float textOffsetY)
	{
		this.textOffsetY = textOffsetY;
	}

	protected abstract void extractCustomRect(GuiGraphicsExtractor graphics);

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		super.extractContents(graphics, mouseX, mouseY, partialTick);
		extractCustomRect(graphics);
		int color = !active ? 0xFFA0A0A0 : isHoveredOrFocused() ? 0xFFFFFFA0 : 0xFFFFFFFF;
		graphics.centeredText(Minecraft.getInstance().font, getMessage(),
				getX() + getWidth() / 2 + Math.round(textOffsetX),
				getY() + (getHeight() - 8) / 2 + Math.round(textOffsetY), color);
	}
}
