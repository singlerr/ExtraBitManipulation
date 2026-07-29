package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.phylogeny.extrabitmanipulation.armor.ArmorItem;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.GlOperation;
import java.util.List;
import org.jetbrains.annotations.Nullable;

public final class GuiListGlOperationItem extends GuiListGlOperation<ArmorItem>
{
	private final int partIndex;
	private int armorItemIndex;

	public GuiListGlOperationItem(GuiChiseledArmor screen, int height, int top, int bottom, int slotHeight,
			int offsetX, int listWidth, @Nullable DataChiseledArmorPiece armorPiece,
			int partIndex, int armorItemIndex)
	{
		super(screen, height, top, bottom, slotHeight, offsetX, listWidth, armorPiece);
		this.partIndex = partIndex;
		this.armorItemIndex = armorItemIndex;
	}

	public void refreshList(int armorItemIndex)
	{
		this.armorItemIndex = armorItemIndex;
		super.refreshList();
	}

	@Override
	public List<GlOperation> getGlOperations()
	{
		if (armorPiece == null)
			return emptyOperations();
		List<ArmorItem> items = armorPiece.getArmorItemsForPart(partIndex);
		return armorItemIndex >= 0 && armorItemIndex < items.size()
				? items.get(armorItemIndex).getGlOperations() : emptyOperations();
	}
}
