package com.phylogeny.extrabitmanipulation.client.gui.armor;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.util.Mth;

import org.lwjgl.opengl.GL11;

import com.google.common.collect.Lists;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.client.GuiHelper;

public class GuiListChiseledArmor<E> extends ObjectSelectionList<GuiListEntryChiseledArmor<E>> {
	protected final GuiChiseledArmor guiChiseledArmor;
	protected final List<GuiListEntryChiseledArmor<E>> entries = Lists.<GuiListEntryChiseledArmor<E>>newArrayList();
	protected DataChiseledArmorPiece armorPiece;
	private int selectedIndex = 0;
	private boolean drawEntries;
	private int listLeft;
	private int listRight;
	private int listTop;
	private int listBottom;

	public GuiListChiseledArmor(GuiChiseledArmor guiChiseledArmor, int height, int top, int bottom, int slotHeight,
			int offsetX, int listWidth, DataChiseledArmorPiece armorPiece) {
		super(Minecraft.getInstance(), 150, height, top, slotHeight);
		this.guiChiseledArmor = guiChiseledArmor;
		drawEntries = true;
		this.listLeft = guiChiseledArmor.getGuiLeft() + offsetX;
		this.listRight = listLeft + listWidth;
		this.listTop = top;
		this.listBottom = bottom;
		this.armorPiece = armorPiece;
	}

	public void refreshList() {
		entries.clear();
		clearEntries();
	}

	protected void addListEntry(GuiListEntryChiseledArmor<E> entry) {
		entries.add(entry);
		addEntry(entry);
	}

	public void setDrawEntries(boolean drawEntries) {
		this.drawEntries = drawEntries;
	}

	public void tick() {
		for (int i = 0; i < getSize(); i++)
			entries.get(i).updateScreen(isSelectedItem(i));
	}

	public void keyTyped(int keyCode, int scanCode) {
		GuiListEntryChiseledArmor<E> selectedEntry = getSelectedListEntry();
		if (selectedEntry != null)
			selectedEntry.keyTyped(keyCode, scanCode);
	}

	@Override
	protected void renderList(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		if (!drawEntries)
			return;

		int top = this.listTop;
		int bottom = this.listBottom;
		int scrollBarX = getScrollbarPosition();
		int scrollBarRight = scrollBarX + 6;

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GuiHelper.glScissor(listLeft, top, getRowWidth() + 5, bottom - top);
		super.renderList(graphics, mouseX, mouseY, partialTicks);
		GuiHelper.glScissorDisable();

		// Custom scrollbar
		int maxScroll = this.getMaxScroll();
		if (maxScroll > 0) {
			int scrollBarHeight = (int) ((float) (bottom - top) * (bottom - top) / this.getMaxPosition());
			scrollBarHeight = Mth.clamp(scrollBarHeight, 32, bottom - top - 8);
			int scrollBarY = (int) this.getScrollAmount() * (bottom - top - scrollBarHeight) / maxScroll + top;
			if (scrollBarY < top)
				scrollBarY = top;

			// Draw scroll track (black)
			graphics.fill(scrollBarX, bottom + 1, scrollBarRight, top - 1, 0xFF000000);
			// Draw scroll thumb (gray)
			graphics.fill(scrollBarX + 1, scrollBarY + scrollBarHeight, scrollBarRight - 1, scrollBarY, 0xFF8B8B8B);
		}

		RenderSystem.disableBlend();
	}

	@Override
	protected void renderItem(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, int index, int top, int left, int width, int height) {
		if (this.isSelectedItem(index)) {
			// Draw selection box
			int color = 0xFF7878C8; // (255 << 24) + (120 << 16) + (120 << 8) + 200
			graphics.fill(left, top - 1, left + getRowWidth() - 8, top + itemHeight - 1, color);
		}
		super.renderItem(graphics, mouseX, mouseY, partialTick, index, top, left, width, height);
	}

	@Override
	protected boolean isSelectedItem(int index) {
		return index == selectedIndex;
	}

	public void selectListEntry(int index) {
		selectedIndex = index;
	}

	public int getSelectListEntryIndex() {
		return selectedIndex;
	}

	@Nullable
	public GuiListEntryChiseledArmor<E> getSelectedListEntry() {
		return selectedIndex >= 0 && selectedIndex < getSize() ? getListEntry(selectedIndex) : null;
	}

	public GuiListEntryChiseledArmor<E> getListEntry(int index) {
		if (index >= 0 && index < entries.size()) {
			return entries.get(index);
		}
		return null;
	}

	public int getSize() {
		return entries.size();
	}

	@Override
	protected int getScrollbarPosition() {
		return listRight - 8;
	}

	@Override
	public int getRowWidth() {
		return listRight - listLeft;
	}

	public GuiChiseledArmor getParentGui() {
		return guiChiseledArmor;
	}

	public int getTop() {
		return this.listTop;
	}

	public int getBottom() {
		return this.listBottom;
	}

	public int getLeft() {
		return this.listLeft;
	}

	public int getRight() {
		return this.listRight;
	}

	public int getItemHeightValue() {
		return this.itemHeight;
	}

	@Override
	protected int getMaxPosition() {
		return this.getItemCount() * this.itemHeight + this.headerHeight;
	}
}
