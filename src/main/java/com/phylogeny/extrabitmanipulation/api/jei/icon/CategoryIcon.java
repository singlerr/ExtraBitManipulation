package com.phylogeny.extrabitmanipulation.api.jei.icon;

import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;

public final class CategoryIcon implements IDrawable
{
	private final int width;
	private final int height;
	private final int textureWidth;
	private final int textureHeight;
	private final Identifier image;

	public CategoryIcon(int width, int height, int textureWidth, int textureHeight, Identifier image)
	{
		this.width = width;
		this.height = height;
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
		this.image = image;
	}

	@Override
	public int getWidth()
	{
		return width;
	}

	@Override
	public int getHeight()
	{
		return height;
	}

	@Override
	public void draw(GuiGraphicsExtractor graphics, int xOffset, int yOffset)
	{
		graphics.blit(RenderPipelines.GUI_TEXTURED, image, xOffset, yOffset, 0.0F, 0.0F,
				width, height, textureWidth, textureHeight, textureWidth, textureHeight);
	}
}
