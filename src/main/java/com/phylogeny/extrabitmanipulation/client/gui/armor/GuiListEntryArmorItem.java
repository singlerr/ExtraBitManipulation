package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.phylogeny.extrabitmanipulation.armor.ArmorItem;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.world.item.ItemStack;

public final class GuiListEntryArmorItem extends GuiListEntryChiseledArmor<ArmorItem>
{
	private boolean slotHovered;

	public GuiListEntryArmorItem(GuiListChiseledArmor<ArmorItem> list, ArmorItem armorItem)
	{
		super(list, armorItem);
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
			boolean hovered, float partialTick)
	{
		int x = getContentX();
		int y = getContentY();
		slotHovered = overSlot(mouseX, mouseY);
		graphics.blit(RenderPipelines.GUI_TEXTURED, GuiChiseledArmor.TEXTURE_GUI,
				x + 5, y + 1, 0, 230, 18, 18, 512, 512);
		ItemStack stack = getStack();
		if (!stack.isEmpty())
		{
			graphics.item(stack, x + 6, y + 2);
			graphics.itemDecorations(minecraft.font, stack, x + 6, y + 2);
		}
		int index = listChiseledArmor.children().indexOf(this);
		graphics.text(minecraft.font, Integer.toString(index + 1), x + 26, y + 6, 0xFFFFFFFF);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
		super.mouseClicked(event, doubleClick);
		if (!overSlot(event.x(), event.y()))
			return false;

		GuiChiseledArmor screen = listChiseledArmor.guiChiseledArmor;
		ItemStack carried = screen.getCarriedStack();
		if (carried.isEmpty() && event.button() == 2 && screen.isCreative())
		{
			ItemStack picked = entryObject.getStack().copy();
			if (!picked.isEmpty())
				screen.setCarriedStack(picked);
			return true;
		}
		if (!carried.isEmpty() || event.hasShiftDown())
		{
			ItemStack replacement = carried.isEmpty() ? ItemStack.EMPTY : carried.copyWithCount(1);
			screen.modifyArmorItemListData(listChiseledArmor.children().indexOf(this), replacement);
			return true;
		}
		return true;
	}

	private boolean overSlot(double mouseX, double mouseY)
	{
		int x = getContentX();
		int y = getContentY();
		return mouseX > x + 4 && mouseX < x + 23 && mouseY > y && mouseY < y + 19;
	}

	public boolean isSlotHovered()
	{
		return slotHovered;
	}

	public ItemStack getStack()
	{
		return entryObject.getStack();
	}
}
