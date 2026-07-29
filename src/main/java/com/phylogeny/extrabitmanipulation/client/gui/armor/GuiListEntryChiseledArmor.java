package com.phylogeny.extrabitmanipulation.client.gui.armor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public abstract class GuiListEntryChiseledArmor<E>
		extends ObjectSelectionList.Entry<GuiListEntryChiseledArmor<E>>
{
	protected final Minecraft minecraft = Minecraft.getInstance();
	protected final GuiListChiseledArmor<E> listChiseledArmor;
	protected final E entryObject;

	protected GuiListEntryChiseledArmor(GuiListChiseledArmor<E> listChiseledArmor, E entryObject)
	{
		this.listChiseledArmor = listChiseledArmor;
		this.entryObject = entryObject;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
		int index = listChiseledArmor.children().indexOf(this);
		if (index >= 0)
			listChiseledArmor.selectListEntry(index);
		return index >= 0;
	}

	@Override
	public Component getNarration()
	{
		return Component.literal(entryObject == null ? "Entry" : entryObject.toString());
	}
}
