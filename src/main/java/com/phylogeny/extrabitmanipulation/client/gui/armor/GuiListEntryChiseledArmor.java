package com.phylogeny.extrabitmanipulation.client.gui.armor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.network.chat.Component;

public abstract class GuiListEntryChiseledArmor<E> extends ObjectSelectionList.Entry<GuiListEntryChiseledArmor<E>> {
	protected final Minecraft minecraft;
	protected final GuiListChiseledArmor<E> listChiseledArmor;
	protected E entryObject;

	public GuiListEntryChiseledArmor(GuiListChiseledArmor<E> listChiseledArmor, E entryObject) {
		this.listChiseledArmor = listChiseledArmor;
		minecraft = Minecraft.getInstance();
		this.entryObject = entryObject;
	}

	@SuppressWarnings("unused")
	public void updateScreen(boolean isSelected) {
	}

	@SuppressWarnings("unused")
	public void keyTyped(int keyCode, int scanCode) {
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int index = listChiseledArmor.children().indexOf(this);
		if (index >= 0) {
			listChiseledArmor.selectListEntry(index);
		}
		return false;
	}

	@Override
	public Component getNarration() {
		return Component.literal(entryObject != null ? entryObject.toString() : "Entry");
	}
}