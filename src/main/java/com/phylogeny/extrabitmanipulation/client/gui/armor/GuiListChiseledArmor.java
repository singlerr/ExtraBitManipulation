package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import org.jetbrains.annotations.Nullable;

public class GuiListChiseledArmor<E> extends ObjectSelectionList<GuiListEntryChiseledArmor<E>>
{
	protected final GuiChiseledArmor guiChiseledArmor;
	protected final List<GuiListEntryChiseledArmor<E>> entries = new ArrayList<>();
	protected final DataChiseledArmorPiece armorPiece;
	private int selectedIndex;
	private boolean drawEntries = true;

	public GuiListChiseledArmor(GuiChiseledArmor guiChiseledArmor, int height,
			int top, int bottom, int slotHeight, int offsetX, int listWidth,
			@Nullable DataChiseledArmorPiece armorPiece)
	{
		super(Minecraft.getInstance(), listWidth, bottom - top, top, slotHeight);
		this.guiChiseledArmor = guiChiseledArmor;
		this.armorPiece = armorPiece;
		setX(guiChiseledArmor.getGuiLeft() + offsetX);
		centerListVertically = false;
	}

	public void refreshList()
	{
		entries.clear();
		clearEntries();
	}

	protected void addListEntry(GuiListEntryChiseledArmor<E> entry)
	{
		entries.add(entry);
		addEntry(entry);
	}

	public void setDrawEntries(boolean drawEntries)
	{
		this.drawEntries = drawEntries;
	}

	@Override
	public boolean keyPressed(KeyEvent event)
	{
		GuiListEntryChiseledArmor<E> selected = getSelectedListEntry();
		return selected != null && selected.keyPressed(event) || super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event)
	{
		GuiListEntryChiseledArmor<E> selected = getSelectedListEntry();
		return selected != null && selected.charTyped(event) || super.charTyped(event);
	}

	@Override
	protected void extractListItems(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		if (drawEntries)
			super.extractListItems(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	protected void extractSelection(GuiGraphicsExtractor graphics, GuiListEntryChiseledArmor<E> entry, int y)
	{
		graphics.fill(getRowLeft(), y - 1, getRowRight() - 8, y + entry.getHeight() - 1, 0xFF7878C8);
	}

	public void selectListEntry(int index)
	{
		selectedIndex = index;
		int resolved = resolvedSelectedIndex();
		setSelected(resolved < 0 ? null : entries.get(resolved));
	}

	private int resolvedSelectedIndex()
	{
		return ArmorGuiListState.resolvedSelection(selectedIndex, entries.size());
	}

	public int getSelectListEntryIndex()
	{
		return selectedIndex;
	}

	@Nullable
	public GuiListEntryChiseledArmor<E> getSelectedListEntry()
	{
		int index = resolvedSelectedIndex();
		return index < 0 ? null : entries.get(index);
	}

	@Nullable
	public GuiListEntryChiseledArmor<E> getListEntry(int index)
	{
		return index >= 0 && index < entries.size() ? entries.get(index) : null;
	}

	public int size()
	{
		return entries.size();
	}

	@Override
	public int getRowWidth()
	{
		return getWidth();
	}

	@Override
	protected int scrollBarX()
	{
		return getRight() - 8;
	}

	@Override
	protected void extractListBackground(GuiGraphicsExtractor graphics)
	{
		// The enclosing armor GUI texture supplies this list's background.
	}

	@Override
	protected void extractListSeparators(GuiGraphicsExtractor graphics)
	{
		// The enclosing armor GUI texture supplies the list borders and separators.
	}

	public GuiChiseledArmor getParentGui()
	{
		return guiChiseledArmor;
	}

	public boolean contains(double mouseX, double mouseY)
	{
		return mouseX >= getX() && mouseX < getRight() && mouseY >= getY() && mouseY < getBottom();
	}
}
