package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.GlOperation;
import java.util.List;

public final class GuiListGlOperationGlobal extends GuiListGlOperation<DataChiseledArmorPiece>
{
	private final boolean pre;

	public GuiListGlOperationGlobal(GuiChiseledArmor screen, int height, int top, int bottom, int slotHeight,
			int offsetX, int listWidth, DataChiseledArmorPiece armorPiece, boolean pre)
	{
		super(screen, height, top, bottom, slotHeight, offsetX, listWidth, armorPiece);
		this.pre = pre;
	}

	@Override
	public List<GlOperation> getGlOperations()
	{
		return armorPiece == null ? emptyOperations() : armorPiece.getGlobalGlOperations(pre);
	}
}
