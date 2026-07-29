package com.phylogeny.extrabitmanipulation.api.jei.icon;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.jei.CycleTimer;
import java.util.Arrays;
import java.util.List;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphicsExtractor;

public final class CategoryIconList implements IDrawable
{
	private final int width;
	private final int height;
	private final List<CategoryIcon> icons;
	private final CycleTimer cycleTimer = new CycleTimer((int) (Math.random() * 1000));

	public CategoryIconList(int width, int height, int textureWidth, int textureHeight,
			String imagePath, String... imageNames)
	{
		this.width = width;
		this.height = height;
		this.icons = Arrays.stream(imageNames)
				.map(name -> new CategoryIcon(width, height, textureWidth, textureHeight,
						ExtraBitManipulation.id(imagePath + name + ".png")))
				.toList();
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
		cycleTimer.onDraw();
		CategoryIcon icon = cycleTimer.getCycledItem(icons);
		if (icon != null)
			icon.draw(graphics, xOffset, yOffset);
	}
}
