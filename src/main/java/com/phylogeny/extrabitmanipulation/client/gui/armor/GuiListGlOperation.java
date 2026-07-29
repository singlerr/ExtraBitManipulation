package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.GlOperation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.input.MouseButtonEvent;
import org.jetbrains.annotations.Nullable;

public abstract class GuiListGlOperation<L> extends GuiListChiseledArmor<GlOperation>
{
	private final List<GlOperation> emptyOperations = new ArrayList<>();

	protected GuiListGlOperation(GuiChiseledArmor screen, int height, int top, int bottom, int slotHeight,
			int offsetX, int listWidth, @Nullable DataChiseledArmorPiece armorPiece)
	{
		super(screen, height, top, bottom, slotHeight, offsetX, listWidth, armorPiece);
	}

	public abstract List<GlOperation> getGlOperations();

	protected List<GlOperation> emptyOperations()
	{
		return emptyOperations;
	}

	public void tickEntries()
	{
		int selected = getSelectListEntryIndex();
		for (int index = 0; index < entries.size(); index++)
			((GuiListEntryGlOperation) entries.get(index)).tick(index == selected);
	}

	public List<GlOperation> addGlOperation(int index, GlOperation operation)
	{
		List<GlOperation> operations = getGlOperations();
		operations.add(Math.max(0, Math.min(index, operations.size())), operation);
		return operations;
	}

	public List<GlOperation> removeGlOperation(int index)
	{
		List<GlOperation> operations = getGlOperations();
		if (index >= 0 && index < operations.size())
			operations.remove(index);
		return operations;
	}

	public List<GlOperation> moveGlOperation(int index, boolean moveUp)
	{
		List<GlOperation> operations = getGlOperations();
		int destination = ArmorGuiListState.movedIndex(index, operations.size(), moveUp);
		if (index >= 0 && index < operations.size() && destination != index)
			operations.add(destination, operations.remove(index));
		return operations;
	}

	@Override
	public void refreshList()
	{
		super.refreshList();
		List<GlOperation> operations = getGlOperations();
		for (int index = 0; index < operations.size(); index++)
			addListEntry(new GuiListEntryGlOperation(this, operations.get(index)));
		selectListEntry(getSelectListEntryIndex());
		tickEntries();
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
		for (GuiListEntryChiseledArmor<GlOperation> entry : entries)
			((GuiListEntryGlOperation) entry).formatDataFields(event.x(), event.y());
		return super.mouseClicked(event, doubleClick);
	}
}
