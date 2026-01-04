package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.ArmorItem;

public class GuiListEntryArmorItem extends GuiListEntryChiseledArmor<ArmorItem> {
	private boolean slotHovered;

	public GuiListEntryArmorItem(GuiListChiseledArmor<ArmorItem> listChiseledArmor, ArmorItem armorItem) {
		super(listChiseledArmor, armorItem);
	}

	@Override
	public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX,
			int mouseY, boolean isMouseOver, float partialTicks) {
		slotHovered = mouseX > left + 4 && mouseX < left + 23 && mouseY > top && mouseY < top + 19;
		int x = left + 5;
		int y = top + 1;

		Lighting.setupFor3DItems();
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

		// Draw slot background
		graphics.blit(GuiChiseledArmor.TEXTURE_GUI, x, y, 0, 230, 18, 18, 512, 512);
		graphics.drawString(minecraft.font, "" + (index + 1), x + 21, y + 5, -1);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		super.mouseClicked(mouseX, mouseY, button);
		int listLeft = listChiseledArmor.getLeft();
		int listTop = listChiseledArmor.getTop();
		int relativeX = (int) mouseX - listLeft;
		int relativeY = (int) mouseY - listTop;

		if (slotClicked(relativeX, relativeY)) {
			ItemStack stack = minecraft.player.containerMenu.getCarried();
			if (stack.isEmpty() && button == 2 && minecraft.player.getAbilities().instabuild) {
				ItemStack stack2 = entryObject.getStack().copy();
				if (!stack2.isEmpty()) {
					minecraft.player.containerMenu.setCarried(stack2);
					// Networking: Send cursor stack packet
					// ExtraBitManipulation.sendToServer(new CursorStackPayload(stack2));
				}
			} else if (!stack.isEmpty() || Screen.hasShiftDown()) {
				ItemStack stack2;
				if (stack.isEmpty()) {
					stack2 = ItemStack.EMPTY;
				} else {
					stack2 = stack.copy();
					stack2.setCount(1);
				}
				int slotIndex = listChiseledArmor.children().indexOf(this);
				listChiseledArmor.guiChiseledArmor.modifyArmorItemListData(slotIndex, stack2);
			}
		}
		return false;
	}

	private boolean slotClicked(int relativeX, int relativeY) {
		return relativeX > 4 && relativeX < 23 && relativeY > 0 && relativeY < 19;
	}

	public boolean isSlotHovered() {
		return slotHovered;
	}

	public ItemStack getStack() {
		return entryObject.getStack();
	}
}