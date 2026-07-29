package com.phylogeny.extrabitmanipulation.client.gui.button;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class GuiButtonTab extends GuiButtonBase
{
	private ItemStack iconStack = ItemStack.EMPTY;
	private final float u;
	private final float v;
	private final boolean left;
	private final int uWidth;
	private final int vHeight;
	private final int uOriginTab;
	private final int vOriginTab;
	private final int textureSize;
	private final int offsetUp;
	private final Identifier texture;

	public GuiButtonTab(int buttonId, int x, int y, int width, int height, String hoverText, boolean left,
			int uOriginTab, int vOriginTab, int selectedOffset, int textureSize, Identifier texture)
	{
		this(buttonId, x, y, width, height, hoverText, left, ItemStack.EMPTY,
				0, 0, 0, 0, uOriginTab, vOriginTab, selectedOffset, textureSize, texture);
	}

	public GuiButtonTab(int buttonId, int x, int y, int width, int height, String hoverText, boolean left,
			ItemStack iconStack, int uOriginTab, int vOriginTab, int selectedOffset,
			int textureSize, Identifier texture)
	{
		this(buttonId, x, y, width, height, hoverText, left, iconStack,
				0, 0, 0, 0, uOriginTab, vOriginTab, selectedOffset, textureSize, texture);
	}

	public GuiButtonTab(int buttonId, int x, int y, int width, int height, String hoverText, boolean left,
			float u, float v, int uWidth, int vHeight, int uOriginTab, int vOriginTab,
			int selectedOffset, int textureSize, Identifier texture)
	{
		this(buttonId, x, y, width, height, hoverText, left, ItemStack.EMPTY,
				u, v, uWidth, vHeight, uOriginTab, vOriginTab, selectedOffset, textureSize, texture);
	}

	public GuiButtonTab(int buttonId, int x, int y, int width, int height, String hoverText, boolean left,
			ItemStack iconStack, float u, float v, int uWidth, int vHeight, int uOriginTab, int vOriginTab,
			int offsetUp, int textureSize, Identifier texture)
	{
		super(buttonId, x, y, width, height, "", hoverText);
		this.u = u;
		this.v = v;
		this.uWidth = uWidth;
		this.vHeight = vHeight;
		this.left = left;
		this.iconStack = iconStack;
		this.uOriginTab = uOriginTab;
		this.vOriginTab = vOriginTab;
		this.offsetUp = offsetUp;
		this.textureSize = textureSize;
		this.texture = texture;
		setSilent(true);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		super.extractContents(graphics, mouseX, mouseY, partialTick);
		int width = selected && active ? 29 : 24;
		int x = getX() + (selected && active ? left ? -2 : -3 : 0);
		int u = uOriginTab + (selected && active ? 25 : 0);
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, getY() - offsetUp, u, vOriginTab,
				width, 26 + offsetUp, textureSize, textureSize);
		if (uWidth > 0 && vHeight > 0)
			graphics.blit(RenderPipelines.GUI_TEXTURED, texture, getX() + 4 + selectedOffset(),
					getY() + 4, this.u, v, uWidth, vHeight, textureSize, textureSize);
		if (!iconStack.isEmpty())
			graphics.item(iconStack, getX() + 4 + selectedOffset(), getY() + 4);
		String text = getMessage().getString();
		if (!text.isEmpty())
			graphics.centeredText(Minecraft.getInstance().font, text, x + width / 2 - 1,
					getY() + 10, active ? 0xFF404040 : 0xFFC6C6C6);
	}

	private int selectedOffset()
	{
		return selected ? -2 : 0;
	}

	public ItemStack getIconStack()
	{
		return iconStack;
	}

	public void setIconStack(ItemStack iconStack)
	{
		this.iconStack = iconStack;
	}
}
