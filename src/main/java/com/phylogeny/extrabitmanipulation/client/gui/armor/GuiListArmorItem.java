package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.phylogeny.extrabitmanipulation.armor.ArmorItem;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;

public final class GuiListArmorItem extends GuiListChiseledArmor<ArmorItem>
{
	private final int partIndex;

	public GuiListArmorItem(GuiChiseledArmor screen, int height, int top, int bottom, int slotHeight,
			int offsetX, int listWidth, DataChiseledArmorPiece armorPiece, int partIndex)
	{
		super(screen, height, top, bottom, slotHeight, offsetX, listWidth, armorPiece);
		this.partIndex = partIndex;
	}

	@Override
	public void refreshList()
	{
		super.refreshList();
		for (ArmorItem armorItem : armorPiece.getArmorItemsForPart(partIndex))
			addListEntry(new GuiListEntryArmorItem(this, armorItem));
		selectListEntry(getSelectListEntryIndex());
	}
}
