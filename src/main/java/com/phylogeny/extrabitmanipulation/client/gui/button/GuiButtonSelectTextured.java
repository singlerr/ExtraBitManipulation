package com.phylogeny.extrabitmanipulation.client.gui.button;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public class GuiButtonSelectTextured extends GuiButtonSelect
{
	private final Identifier texture;
	private float rightOffsetX;
	private boolean shiftRight;

	public GuiButtonSelectTextured(int buttonId, int x, int y, int width, int height, String text,
			String hoverText, int colorFirst, int colorSecond, Identifier texture)
	{
		super(buttonId, x, y, width, height, text, hoverText, colorFirst, colorSecond);
		this.texture = texture;
	}

	public void setRightOffsetX(float textureOffsetX, boolean shiftRight)
	{
		rightOffsetX = textureOffsetX;
		this.shiftRight = shiftRight;
	}

	@Override
	protected void extractCustomRect(GuiGraphicsExtractor graphics)
	{
		int offset = Math.round(rightOffsetX);
		int x = getX() + (shiftRight ? offset : 0);
		graphics.fill(x, getY(), getRight() + offset, getBottom(), selected ? colorFirst : colorSecond);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		super.extractContents(graphics, mouseX, mouseY, partialTick);
		int offset = Math.round(rightOffsetX);
		int x = getX() + (shiftRight ? offset : 0);
		int width = getWidth() + offset;
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, getY(), 0, 0,
				width, getHeight(), width, getHeight());
		if (isHoveredOrFocused())
			graphics.outline(x, getY(), width, getHeight(), 0xFFFFFFA0);
	}
}
