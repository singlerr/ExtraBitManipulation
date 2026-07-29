package com.phylogeny.extrabitmanipulation.client.gui;

import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool.BitCount;
import java.util.ArrayList;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.IBitBrush;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public final class GuiListBitMappingEntry extends ObjectSelectionList.Entry<GuiListBitMappingEntry>
{
	private final GuiBitMapping screen;
	private final BlockState state;
	private final ArrayList<BitCount> bitCountArray;
	private final boolean manuallyMapped;
	private final boolean interactive;

	public GuiListBitMappingEntry(GuiBitMapping screen, BlockState state,
			ArrayList<BitCount> bitCountArray, boolean manuallyMapped, boolean interactive)
	{
		this.screen = screen;
		this.state = state;
		this.bitCountArray = bitCountArray;
		this.manuallyMapped = manuallyMapped;
		this.interactive = interactive;
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY, boolean hovered, float partialTick)
	{
		int x = getContentX();
		int y = getContentY();
		graphics.blit(RenderPipelines.GUI_TEXTURED, GuiBitMapping.GUI_TEXTURE, x, y,
				0, 219, 66, 24, 256, 256);
		if (manuallyMapped)
			graphics.fill(x, y, x + 66, y + 22, 0x407F7FFF);

		ItemStack stateStack = screen.api().getItemStackForState(state);
		if (stateStack.isEmpty())
			graphics.text(screen.getFont(), Component.literal("?"), x + 6, y + 6, 0xFFFFFFFF, true);
		else
			graphics.item(stateStack, x + 1, y + 3);

		IBitBrush bit = getBit();
		ItemStack bitStack = bit == null ? ItemStack.EMPTY : bit.getItemStack(1);
		if (!bitStack.isEmpty())
			graphics.item(bitStack, x + 45, y + 3);
		else
			graphics.text(screen.getFont(), Component.literal(bit != null && bit.isAir() ? "∅" : "×"),
					x + 50, y + 6, bit != null && bit.isAir() ? 0xFFAAAAAA : 0xFFFF5555, true);

		BitCount shown = getBitCountObject();
		if (shown != null && (!interactive || shown.getCount() > 0))
		{
			String count = Integer.toString(shown.getCount());
			graphics.text(screen.getFont(), count, x + 65 - screen.getFont().width(count), y + 14,
					0xFFFFFFFF, true);
		}
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
		boolean stateSlot = isOverState(event.x(), event.y());
		boolean bitSlot = isOverBit(event.x(), event.y());
		ItemStack cursor = screen.getCarriedStack();

		if (event.button() == 2 && cursor.isEmpty() && screen.isCreative()
				&& (stateSlot || bitSlot))
		{
			ItemStack picked = stateSlot ? screen.api().getItemStackForState(state) : getBitStack();
			if (!picked.isEmpty())
			{
				picked = picked.copy();
				picked.setCount(picked.getMaxStackSize());
				screen.setCarriedStack(picked);
				return true;
			}
		}

		if (event.button() != 0 || !interactive || !bitSlot || bitCountArray.size() != 1)
			return false;

		IBitBrush bit = bitCountArray.getFirst().getBit();
		boolean changed = false;
		if (!cursor.isEmpty())
		{
			if (BitInventoryHelper.isBitStack(screen.api(), cursor))
			{
				try
				{
					bit = screen.api().createBrush(cursor);
					changed = true;
				}
				catch (InvalidBitItem ignored)
				{
				}
			}
			else if (cursor.getItem() instanceof BlockItem blockItem)
			{
				BlockState cursorState = cursor.getOrDefault(DataComponents.BLOCK_STATE,
						BlockItemStateProperties.EMPTY).apply(blockItem.getBlock().defaultBlockState());
				try
				{
					bit = screen.api().createBrushFromState(cursorState);
					changed = true;
				}
				catch (InvalidBitItem ignored)
				{
				}
			}
		}
		else if (event.hasControlDown())
		{
			bit = null;
			changed = true;
		}
		else if (event.hasShiftDown())
		{
			try
			{
				bit = screen.api().createBrushFromState(null);
				changed = true;
			}
			catch (InvalidBitItem ignored)
			{
			}
		}

		if (changed)
		{
			bitCountArray.getFirst().setBit(bit);
			screen.addPermanentMapping(state, bit);
		}
		return changed;
	}

	@Override
	public Component getNarration()
	{
		IBitBrush bit = getBit();
		String mapping = bit == null ? "unmapped" : bit.isAir() ? "air" : bit.getItemStack(1).getHoverName().getString();
		return Component.literal(state + ", " + mapping + (manuallyMapped ? ", manually mapped" : ""));
	}

	public boolean isOverState(double mouseX, double mouseY)
	{
		return inSlot(mouseX, mouseY, 0);
	}

	public boolean isOverBit(double mouseX, double mouseY)
	{
		return inSlot(mouseX, mouseY, 44);
	}

	private boolean inSlot(double mouseX, double mouseY, int offsetX)
	{
		return mouseX >= getContentX() + offsetX && mouseX < getContentX() + offsetX + 18
				&& mouseY >= getContentY() + 2 && mouseY < getContentY() + 21;
	}

	private BitCount getBitCountObject()
	{
		return bitCountArray.isEmpty() ? null
				: bitCountArray.get(BitMappingViewState.candidateIndex(System.currentTimeMillis(), bitCountArray.size()));
	}

	private IBitBrush getBit()
	{
		BitCount bitCount = getBitCountObject();
		return bitCount == null ? null : bitCount.getBit();
	}

	private ItemStack getBitStack()
	{
		IBitBrush bit = getBit();
		return bit == null ? ItemStack.EMPTY : bit.getItemStack(1);
	}

	public BlockState getState()
	{
		return state;
	}

	public ArrayList<BitCount> getBitCountArray()
	{
		return bitCountArray;
	}

	public boolean isManuallyMapped()
	{
		return manuallyMapped;
	}

	public boolean isInteractive()
	{
		return interactive;
	}
}
