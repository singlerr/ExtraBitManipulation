package com.phylogeny.extrabitmanipulation.client.gui;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import com.mojang.blaze3d.systems.RenderSystem;

import mod.chiselsandbits.api.IBitBrush;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;

import com.google.common.collect.Lists;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool.BitCount;

public class GuiListBitMapping extends ObjectSelectionList<GuiListBitMappingEntry> {
	private final GuiBitMapping guiBitMapping;
	private final List<GuiListBitMappingEntry> entries = Lists.<GuiListBitMappingEntry>newArrayList();
	private boolean designMode;
	private int listLeft;
	private int listRight;
	private int listTop;
	private int listBottom;

	public GuiListBitMapping(GuiBitMapping guiModelingTool, int width, int height, int top, int bottom, int slotHeight,
			boolean designMode) {
		super(Minecraft.getInstance(), width, height, top, slotHeight);
		this.guiBitMapping = guiModelingTool;
		this.listLeft = guiModelingTool.getGuiLeft() + 18;
		this.listRight = guiModelingTool.getGuiLeft() + 93;
		this.listTop = top;
		this.listBottom = bottom;
		this.designMode = designMode;
	}

	// Accessor methods for GuiBitMapping
	public int getTop() {
		return this.listTop;
	}

	public int getBottom() {
		return this.listBottom;
	}

	public int getLeft() {
		return this.listLeft;
	}

	@Override
	public int getWidth() {
		return this.width;
	}

	public int getItemHeight() {
		return this.itemHeight;
	}

	public int getScrollAmountInt() {
		return (int) super.getScrollAmount();
	}

	public int getSize() {
		return entries.size();
	}

	public GuiListBitMappingEntry getListEntry(int index) {
		if (index >= 0 && index < entries.size()) {
			return entries.get(index);
		}
		return null;
	}

	@Override
	public int getRowWidth() {
		return 66;
	}

	@Override
	protected int getScrollbarPosition() {
		return guiBitMapping.getGuiLeft() + 85;
	}

	public void refreshList(Map<BlockState, IBitBrush> stateToBitMap,
			Map<BlockState, IBitBrush> stateToBitMapPermanent,
			Map<BlockState, ArrayList<BitCount>> stateToBitCountArray, String searchText, boolean stateMode) {
		searchText = searchText.toLowerCase();
		entries.clear();
		clearEntries();

		if (!designMode && stateToBitCountArray != null) {
			for (Map.Entry<BlockState, ArrayList<BitCount>> entry : stateToBitCountArray.entrySet()) {
				BlockState state = entry.getKey();
				if (searchTextMismatch(searchText, stateMode, state))
					continue;

				GuiListBitMappingEntry listEntry = new GuiListBitMappingEntry(this, state, entry.getValue(),
						stateToBitMapPermanent.containsKey(state), false);
				entries.add(listEntry);
				addEntry(listEntry);
			}
		} else if (stateToBitMap != null) {
			for (Map.Entry<BlockState, IBitBrush> entry : stateToBitMap.entrySet()) {
				BlockState state = entry.getKey();
				if (searchTextMismatch(searchText, stateMode, state))
					continue;

				ArrayList<BitCount> bitCountArray = new ArrayList<BitCount>();
				bitCountArray.add(new BitCount(entry.getValue(),
						designMode ? stateToBitCountArray.get(state).get(0).getCount() : 0));
				GuiListBitMappingEntry listEntry = new GuiListBitMappingEntry(this, state, bitCountArray,
						stateToBitMapPermanent.containsKey(state), true);
				entries.add(listEntry);
				addEntry(listEntry);
			}
		}
	}

	private boolean searchTextMismatch(String text, boolean stateMode, BlockState state) {
		if (text.isEmpty())
			return false;
		String searchTarget = stateMode ? state.toString()
				: BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString();
		return searchTarget.toLowerCase().indexOf(text) < 0;
	}

	@Override
	protected void renderList(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.renderList(graphics, mouseX, mouseY, partialTick);
		// Draw custom scrollbar after rendering list
		renderCustomScrollbar(graphics);
		// Draw overlays
		drawOverlays(graphics);
	}

	protected void renderCustomScrollbar(GuiGraphics graphics) {
		int scrollBarX = getScrollbarPosition();
		int scrollBarRight = scrollBarX + 6;
		int maxScroll = this.getMaxScroll();
		int top = this.listTop;
		int bottom = this.listBottom;

		if (maxScroll > 0) {
			int scrollBarHeight = (int) ((float) (bottom - top) * (bottom - top)
					/ this.getMaxPosition());
			scrollBarHeight = Mth.clamp(scrollBarHeight, 32, bottom - top - 8);
			int scrollBarY = (int) this.getScrollAmount() * (bottom - top - scrollBarHeight) / maxScroll
					+ top;

			if (scrollBarY < top) {
				scrollBarY = top;
			}

			// Draw scroll track
			graphics.fill(scrollBarX, top - 1, scrollBarRight, bottom + 1, 0xFF000000);
			// Draw scroll thumb
			graphics.fill(scrollBarX + 1, scrollBarY, scrollBarRight - 1, scrollBarY + scrollBarHeight, 0xFF8B8B8B);
		}
	}

	protected void drawOverlays(GuiGraphics graphics) {
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		int left = guiBitMapping.getGuiLeft() - 24;
		int top = guiBitMapping.getGuiTop();
		graphics.blit(guiBitMapping.GUI_TEXTURE, left, top, 0, 0, 254, 21);
		int offsetY = 121;
		if (designMode) {
			graphics.blit(guiBitMapping.GUI_TEXTURE, left + 24, top + offsetY, 24, offsetY, 254 - 24, 219 - offsetY);
		} else {
			graphics.blit(guiBitMapping.GUI_TEXTURE, left, top + offsetY, 0, offsetY, 254, 219 - offsetY);
		}
	}

	@Override
	protected boolean isSelectedItem(int index) {
		return false;
	}

	public GuiBitMapping getGuiModelingTool() {
		return guiBitMapping;
	}

	// Mouse event forwarding
	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	protected int getMaxPosition() {
		return this.getItemCount() * this.itemHeight + this.headerHeight;
	}

}
