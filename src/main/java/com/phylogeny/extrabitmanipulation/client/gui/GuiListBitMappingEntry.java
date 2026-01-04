package com.phylogeny.extrabitmanipulation.client.gui;

import java.util.ArrayList;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import org.lwjgl.opengl.GL11;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.client.render.RenderState;
import com.phylogeny.extrabitmanipulation.helper.BitIOHelper;
import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool.BitCount;

public class GuiListBitMappingEntry extends ObjectSelectionList.Entry<GuiListBitMappingEntry> {
	private final Minecraft minecraft;
	private final GuiBitMapping bitMappingScreen;
	private final GuiListBitMapping parentList;
	private BlockState state;
	private ArrayList<BitCount> bitCountArray;
	private boolean isManuallyMapped, isInteractive;
	private int frameCounter;

	public GuiListBitMappingEntry(GuiListBitMapping listBitMapping, BlockState state, ArrayList<BitCount> bitCountArray,
			boolean isManuallyMapped, boolean isInteractive) {
		this.parentList = listBitMapping;
		bitMappingScreen = listBitMapping.getGuiModelingTool();
		minecraft = Minecraft.getInstance();
		this.state = state;
		this.bitCountArray = bitCountArray;
		this.isManuallyMapped = isManuallyMapped;
		this.isInteractive = isInteractive;
	}

	public boolean isInteractive() {
		return isInteractive;
	}

	public BlockState getState() {
		return state;
	}

	private BitCount getBitCountObject() {
		if (bitCountArray.isEmpty())
			return null;

		return bitCountArray.get(frameCounter % (bitCountArray.size() * 120) / 120);
	}

	public ArrayList<BitCount> getBitCountArray() {
		return bitCountArray;
	}

	private IBitBrush getBit() {
		BitCount bitCount = getBitCountObject();
		if (bitCount == null)
			return null;

		return bitCount.getBit();
	}

	public ItemStack getBitStack() {
		IBitBrush bit = getBit();
		return bit == null ? ItemStack.EMPTY : bit.getItemStack(1);
	}

	public boolean isAir() {
		IBitBrush bit = getBit();
		return bit != null && bit.isAir();
	}

	public AABB getSlotBox() {
		int listTop = parentList.getTop();
		int listLeft = parentList.getLeft();
		int itemHeight = parentList.getItemHeight();
		int scrollAmount = parentList.getScrollAmountInt();
		// 슬롯 박스 위치 계산: 리스트 내 상대 위치 기반
		int index = parentList.children().indexOf(this);
		int entryTop = listTop + index * itemHeight - scrollAmount;
		return new AABB(listLeft - 39, entryTop, 0, listLeft - 20, entryTop + 18, 0);
	}

	public AABB getBitSlotBox() {
		int listTop = parentList.getTop();
		int listLeft = parentList.getLeft();
		int itemHeight = parentList.getItemHeight();
		int scrollAmount = parentList.getScrollAmountInt();
		// 비트 슬롯 박스 위치 계산
		int index = parentList.children().indexOf(this);
		int entryTop = listTop + index * itemHeight - scrollAmount;
		return new AABB(listLeft, entryTop, 0, listLeft + 18, entryTop + 18, 0);
	}

	@Override
	public void render(GuiGraphics graphics, int index, int top, int left, int width, int height, int mouseX,
			int mouseY, boolean isMouseOver, float partialTicks) {
		frameCounter++;
		int x = left - 43;
		int y = top - 1;
		int guiTop = bitMappingScreen.getGuiTop();

		if (y > guiTop && y < guiTop + 125) {
			if (isManuallyMapped) {
				graphics.fill(x, y - 1, x + width, y + height + 1, 0x7DD66F7F);
				RenderSystem.enableBlend();
			}
			RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
			graphics.blit(bitMappingScreen.GUI_TEXTURE, x, y, 0, 219, width, height);

			Lighting.setupFor3DItems();
			if (!getBitStack().isEmpty()) {
				graphics.renderItem(getBitStack(), x + 44, y + 2);
			} else if (getBit() == null) {
				drawCross(graphics, x, y);
			}
			RenderState.renderStateIntoGUI(graphics, state, x, y);
			Lighting.setupForFlatItems();
		}
	}

	private void drawCross(GuiGraphics graphics, int x, int y) {
		int x2 = x + 44;
		int y2 = y + 2;
		int x3 = x2 + 16;
		int y3 = y2 + 16;

		// Draw X lines for "no mapping"
		graphics.fill(x2, y2, x2 + 1, y2 + 1, 0xFFFF0000);
		graphics.fill(x3 - 1, y3 - 1, x3, y3, 0xFFFF0000);
		// Simplified cross rendering with fill - for proper line rendering use
		// Tesselator
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		x2 -= 1;
		y2 -= 1;
		graphics.blit(bitMappingScreen.GUI_TEXTURE, x2, y2, 43, 220, 18, 1);
		graphics.blit(bitMappingScreen.GUI_TEXTURE, x2, y2 + 17, 43, 237, 18, 1);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		ItemStack cursorStack = minecraft.player.containerMenu.getCarried();
		int listLeft = parentList.getLeft();
		int listTop = parentList.getTop();
		int relativeX = (int) mouseX - listLeft;
		int relativeY = (int) mouseY - listTop;

		boolean inSlotVerticalRange = relativeY >= 0 && relativeY < 18;
		boolean stateSlotClicked = relativeX > -39 && relativeX < -20 && inSlotVerticalRange;
		boolean bitSlotClicked = relativeX >= 0 && relativeX < 18 && inSlotVerticalRange;

		if (cursorStack.isEmpty() && button == 2 && minecraft.player.getAbilities().instabuild
				&& (stateSlotClicked || bitSlotClicked)) {
			ItemStack stack = ItemStack.EMPTY;
			if (stateSlotClicked) {
				Item item = state.getBlock().asItem();
				if (item != Items.AIR && item instanceof BlockItem) {
					stack = new ItemStack(item, item.getMaxStackSize());
				}
			}
			if (bitSlotClicked && !getBitStack().isEmpty()) {
				stack = getBitStack().copy();
				stack.setCount(stack.getMaxStackSize());
			}
			if (!stack.isEmpty()) {
				minecraft.player.containerMenu.setCarried(stack);
				// Networking: Send cursor stack packet
				// ExtraBitManipulation.sendToServer(new CursorStackPayload(stack));
			}
		}

		if (!isInteractive || !bitSlotClicked || bitCountArray.size() != 1)
			return false;

		IBitBrush bit = bitCountArray.get(0).getBit();
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		boolean changed = false;

		if (!cursorStack.isEmpty()) {
			if (BitInventoryHelper.isBitStack(api, cursorStack)) {
				try {
					bit = api.createBrush(cursorStack);
					changed = true;
				} catch (InvalidBitItem e) {
				}
			} else if (!cursorStack.isEmpty()) {
				Block block = Block.byItem(cursorStack.getItem());
				if (block != Blocks.AIR) {
					try {
						bit = api.createBrushFromState(block.defaultBlockState());
						changed = true;
					} catch (InvalidBitItem e) {
					}
				}
			}
		} else if (Screen.hasControlDown()) {
			bit = null;
			changed = true;
		} else if (Screen.hasShiftDown()) {
			try {
				bit = api.createBrushFromState(null);
				changed = true;
			} catch (InvalidBitItem e) {
			}
		}

		if (changed) {
			bitCountArray.get(0).setBit(bit);
			bitMappingScreen.addPermanentMapping(state, bit);
		}
		return changed;
	}

	@Override
	public net.minecraft.network.chat.Component getNarration() {
		return net.minecraft.network.chat.Component.literal(state.toString());
	}
}