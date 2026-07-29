package com.phylogeny.extrabitmanipulation.client.gui;

import com.phylogeny.extrabitmanipulation.item.ItemModelingTool.BitCount;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import mod.chiselsandbits.api.IBitBrush;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.BlockState;

@Environment(EnvType.CLIENT)
public final class GuiListBitMapping extends ObjectSelectionList<GuiListBitMappingEntry>
{
	private final GuiBitMapping screen;
	private final boolean designMode;

	public GuiListBitMapping(GuiBitMapping screen, int width, int height, int x, int y, int itemHeight,
			boolean designMode)
	{
		super(Minecraft.getInstance(), width, height, y, itemHeight);
		this.screen = screen;
		this.designMode = designMode;
		setX(x);
		centerListVertically = false;
	}

	public void refreshList(Map<BlockState, IBitBrush> visibleMap,
			Map<BlockState, IBitBrush> permanentMap,
			Map<BlockState, ArrayList<BitCount>> stateToBitCountArray,
			String searchText, boolean stateMode)
	{
		double previousScroll = scrollAmount();
		String search = searchText.toLowerCase(Locale.ROOT);
		List<GuiListBitMappingEntry> entries = new ArrayList<>();
		if (!designMode && stateToBitCountArray != null)
		{
			for (Map.Entry<BlockState, ArrayList<BitCount>> entry : stateToBitCountArray.entrySet())
			{
				if (!matchesSearch(entry.getKey(), search, stateMode))
					continue;
				entries.add(new GuiListBitMappingEntry(screen, entry.getKey(), entry.getValue(),
						permanentMap.containsKey(entry.getKey()), false));
			}
		}
		else if (visibleMap != null)
		{
			for (Map.Entry<BlockState, IBitBrush> entry : visibleMap.entrySet())
			{
				if (!matchesSearch(entry.getKey(), search, stateMode))
					continue;
				int count = designMode && stateToBitCountArray.containsKey(entry.getKey())
						? stateToBitCountArray.get(entry.getKey()).getFirst().getCount() : 0;
				entries.add(new GuiListBitMappingEntry(screen, entry.getKey(),
						new ArrayList<>(List.of(new BitCount(entry.getValue(), count))),
						permanentMap.containsKey(entry.getKey()), true));
			}
		}
		replaceEntries(entries);
		setScrollAmount(Math.min(previousScroll, maxScrollAmount()));
	}

	private static boolean matchesSearch(BlockState state, String search, boolean stateMode)
	{
		if (search.isEmpty())
			return true;
		Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		String value = stateMode ? state.toString() : id == null ? "" : id.toString();
		return value.toLowerCase(Locale.ROOT).contains(search);
	}

	public int size()
	{
		return getItemCount();
	}

	public GuiListBitMappingEntry entryAt(double mouseX, double mouseY)
	{
		return getEntryAtPosition(mouseX, mouseY);
	}

	@Override
	protected boolean entriesCanBeSelected()
	{
		return false;
	}

	@Override
	public int getRowWidth()
	{
		return 66;
	}

	@Override
	protected int scrollBarX()
	{
		return getX() + 68;
	}

	@Override
	protected void extractListBackground(GuiGraphicsExtractor graphics)
	{
	}

	@Override
	protected void extractListSeparators(GuiGraphicsExtractor graphics)
	{
	}
}
