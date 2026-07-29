package com.phylogeny.extrabitmanipulation.api.jei.icon;

import com.phylogeny.extrabitmanipulation.api.jei.CycleTimer;
import java.util.List;
import mezz.jei.api.gui.drawable.IDrawable;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class CategoryIconStackList implements IDrawable
{
	private final int width;
	private final int height;
	private final List<ItemStack> stacks;
	private final CycleTimer cycleTimer = new CycleTimer((int) (Math.random() * 1000));

	public CategoryIconStackList(int width, int height, List<ItemStack> stacks)
	{
		this.width = width;
		this.height = height;
		this.stacks = List.copyOf(stacks);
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
		ItemStack stack = cycleTimer.getCycledItem(stacks);
		if (stack != null)
			graphics.item(stack, xOffset, yOffset);
	}
}
