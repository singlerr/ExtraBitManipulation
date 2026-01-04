package com.phylogeny.extrabitmanipulation.client.gui.armor;

import java.util.List;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;

import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.GlOperation;

public abstract class GuiListGlOperation<L> extends GuiListChiseledArmor<GlOperation> {
	private static final String[] glComponents = new String[] { ChatFormatting.BOLD + "x", ChatFormatting.BOLD + "y",
			ChatFormatting.BOLD + "z", "\u03B1" };

	public GuiListGlOperation(GuiChiseledArmor guiChiseledArmor, int height, int top, int bottom, int slotHeight,
			int offsetX, int listWidth, DataChiseledArmorPiece armorPiece) {
		super(guiChiseledArmor, height, top, bottom, slotHeight, offsetX, listWidth, armorPiece);
		// Header padding handled differently in Fabric
	}

	public abstract List<GlOperation> getGlOperations();

	public List<GlOperation> addGlOperation(int index, GlOperation glOperation) {
		List<GlOperation> glOperations = getGlOperations();
		glOperations.add(index, glOperation);
		return glOperations;
	}

	public List<GlOperation> removeGlOperation(int index) {
		List<GlOperation> glOperations = getGlOperations();
		glOperations.remove(index);
		return glOperations;
	}

	public List<GlOperation> moveGlOperation(int index, GlOperation glOperation, boolean moveUp) {
		List<GlOperation> glOperations = getGlOperations();
		glOperations.remove(index);
		index += (moveUp ? -1 : 1);
		glOperations.add(index, glOperation);
		return glOperations;
	}

	@Override
	public void refreshList() {
		super.refreshList();
		for (int i = 0; i < getGlOperations().size(); i++)
			addListEntry(new GuiListEntryGlOperation(this, getGlOperations().get(i), i));

		tick();
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		for (GuiListEntryChiseledArmor<GlOperation> entry : entries)
			((GuiListEntryGlOperation) entry).formatDataFields((int) mouseX, (int) mouseY);

		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	protected void renderHeader(GuiGraphics graphics, int x, int y) {
		for (int i = 0; i < glComponents.length; i++)
			graphics.drawString(guiChiseledArmor.getMinecraft().font, glComponents[i],
					(int) (x + 37 + i * (i == 3 ? 42.5 : 45)), getTop() + 1, -1);
	}
}