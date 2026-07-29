package com.phylogeny.extrabitmanipulation.client.gui;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.config.ConfigHandlerExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.helper.BitIOHelper;
import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool.BitCount;
import com.phylogeny.extrabitmanipulation.mixin.client.ItemStackRenderStateAccessor;
import com.phylogeny.extrabitmanipulation.packet.PacketAddBitMapping;
import com.phylogeny.extrabitmanipulation.packet.PacketBitMappingsPerTool;
import com.phylogeny.extrabitmanipulation.packet.PacketClearStackBitMappings;
import com.phylogeny.extrabitmanipulation.packet.PacketCursorStack;
import com.phylogeny.extrabitmanipulation.packet.PacketOverwriteStackBitMappings;
import com.phylogeny.extrabitmanipulation.packet.PacketSetDesign;
import com.phylogeny.extrabitmanipulation.packet.PacketSetTabAndStateBlockButton;
import com.phylogeny.extrabitmanipulation.reference.ChiselsAndBitsReferences;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.APIExceptions.SpaceOccupied;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.ItemType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix3x2f;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public final class GuiBitMapping extends AbstractContainerScreen<ContainerHeldItem>
{
	public static final Identifier GUI_TEXTURE =
			ExtraBitManipulation.id("textures/guis/modeling_tool.png");
	private static final String[] TAB_NAMES =
			{"Current Model", "All Saved Mappings", "All Minecraft Blocks", "Model Result"};
	private static final String[] TAB_LABELS = {"M", "S", "B", "R"};
	private static final int PREVIEW_X = 128;
	private static final int PREVIEW_Y = 21;
	private static final int PREVIEW_WIDTH = 107;
	private static final int PREVIEW_HEIGHT = 100;

	private final IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
	private final boolean designMode;
	private final Button[] tabButtons = new Button[4];

	private GuiListBitMapping bitMappingList;
	private EditBox searchField;
	private Button statesButton;
	private Button blocksButton;
	private Button settingsButton;
	private Button perToolButton;
	private Button configToStackButton;
	private Button stackToConfigButton;
	private Button resetConfigButton;
	private Button clearStackButton;

	private ItemStack previewStack = ItemStack.EMPTY;
	private ItemStack previewResultStack = ItemStack.EMPTY;
	private BlockState[][][] stateArray;
	private Map<BlockState, Integer> stateMap;
	private Map<BlockState, ArrayList<BitCount>> stateToBitCountArray;
	private Map<BlockState, IBitBrush> stateToBitMapPermanent;
	private Map<BlockState, IBitBrush> stateToBitMapManual;
	private Map<BlockState, IBitBrush> blockToBitMapPermanent;
	private Map<BlockState, IBitBrush> blockToBitMapManual;
	private Map<BlockState, IBitBrush> blockToBitMapAllBlocks;

	private int selectedTab;
	private boolean preferredStateMode;
	private boolean stateMode;
	private boolean showSettings;
	private boolean bitMapPerTool;
	private String searchText = "";

	private float previewScale = 3.8F;
	private float previewRotationX = 30.0F;
	private float previewRotationY = 225.0F;
	private float previewTranslationX;
	private float previewTranslationY;
	private boolean previewDragging;
	private int previewDragButton;
	private double previewDragStartX;
	private double previewDragStartY;
	private float previewDragTranslationX;
	private float previewDragTranslationY;

	public GuiBitMapping(ContainerHeldItem menu, Inventory inventory, Component title)
	{
		super(menu, inventory, title, 254, 219);
		designMode = ItemStackHelper.isDesignStack(menu.getHeldStack());
	}

	@Override
	protected void init()
	{
		super.init();
		leftPos -= 12;

		searchField = new EditBox(font, leftPos + 44, topPos + 6, 65, 14, Component.literal("Search mappings"));
		searchField.setBordered(false);
		searchField.setMaxLength(128);
		searchField.setHint(Component.literal("search").withStyle(ChatFormatting.DARK_GRAY));
		searchField.setValue(searchText);
		searchField.setResponder(value ->
		{
			searchText = value;
			if (bitMappingList != null)
				refreshList();
		});
		addRenderableWidget(searchField);

		if (designMode)
		{
			stateToBitMapPermanent = new LinkedHashMap<>();
			blockToBitMapPermanent = new LinkedHashMap<>();
			initDesignMode();
			addRenderableWidget(Button.builder(Component.literal("Save Changes"), ignored -> saveDesign())
					.bounds(leftPos + 152, topPos + 4, 78, 16)
					.tooltip(Tooltip.create(Component.literal("Write the preview back to the held design")))
					.build());
		}
		else
		{
			initModelingMode();
			addModelingButtons();
		}

		bitMappingList = new GuiListBitMapping(this, 76, 100, leftPos + 42, topPos + 21, 24, designMode);
		addRenderableWidget(bitMappingList);
		constructManualMaps();
		refreshList();
		updateButtons();
	}

	private void initModelingMode()
	{
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(getHeldStack());
		selectedTab = BitMappingViewState.clampTab(nbt.getIntOr(NBTKeys.TAB_SETTING, 0));
		preferredStateMode = nbt.getBooleanOr(NBTKeys.BUTTON_STATE_BLOCK_SETTING, false);
		stateMode = BitMappingViewState.stateMode(selectedTab, preferredStateMode);
		bitMapPerTool = nbt.getBooleanOr(NBTKeys.BIT_MAPS_PER_TOOL, false);
		stateMap = new HashMap<>();
		stateArray = new BlockState[16][16][16];
		BitIOHelper.readStatesFromNBT(nbt, stateMap, stateArray);
		loadPermanentMaps();
	}

	private void addModelingButtons()
	{
		for (int tab = 0; tab < tabButtons.length; tab++)
		{
			int index = tab;
			tabButtons[tab] = addRenderableWidget(Button.builder(Component.literal(TAB_LABELS[tab]),
					ignored -> selectTab(index))
					.bounds(leftPos, topPos + 21 + tab * 25, 24, 24)
					.tooltip(Tooltip.create(Component.literal(TAB_NAMES[tab])))
					.build());
		}

		statesButton = addRenderableWidget(Button.builder(Component.literal("States"), ignored -> selectStateMode(true))
				.bounds(leftPos + 42, topPos + 122, 38, 15)
				.tooltip(Tooltip.create(Component.literal("Map bits to individual block states")))
				.build());
		blocksButton = addRenderableWidget(Button.builder(Component.literal("Blocks"), ignored -> selectStateMode(false))
				.bounds(leftPos + 80, topPos + 122, 38, 15)
				.tooltip(Tooltip.create(Component.literal("Map bits to every state of a block")))
				.build());

		settingsButton = addRenderableWidget(Button.builder(Component.literal("⚙"), ignored ->
		{
			showSettings = !showSettings;
			updateButtons();
		}).bounds(leftPos + 235, topPos + 4, 16, 16)
				.tooltip(Tooltip.create(Component.literal("Bit mapping settings")))
				.build());

		perToolButton = addRenderableWidget(Button.builder(Component.empty(), ignored -> togglePerTool())
				.bounds(leftPos + 143, topPos + 25, 16, 16)
				.tooltip(Tooltip.create(Component.literal("Save and read mappings from this Modeling Tool")))
				.build());
		configToStackButton = addSettingsButton("Config → Stack", 44,
				"Overwrite this tool's mappings with the client config", this::copyConfigToStack);
		stackToConfigButton = addSettingsButton("Stack → Config", 63,
				"Overwrite the client config with this tool's mappings", this::copyStackToConfig);
		resetConfigButton = addSettingsButton("Reset Config Maps", 82,
				"Restore the default client mapping configuration", this::resetConfigMaps);
		clearStackButton = addSettingsButton("Clear Stack Data", 101,
				"Delete all mapping data saved on this tool", this::clearStackMaps);
	}

	private Button addSettingsButton(String label, int y, String tooltip, Runnable action)
	{
		return addRenderableWidget(Button.builder(Component.literal(label), ignored -> action.run())
				.bounds(leftPos + 130, topPos + y, 102, 15)
				.tooltip(Tooltip.create(Component.literal(tooltip)))
				.build());
	}

	private void loadPermanentMaps()
	{
		if (bitMapPerTool)
		{
			stateToBitMapPermanent = sortedMap(BitIOHelper.readStateToBitMapFromNBT(
					api, getHeldStack(), NBTKeys.STATE_TO_BIT_MAP_PERMANENT));
			blockToBitMapPermanent = sortedMap(BitIOHelper.readStateToBitMapFromNBT(
					api, getHeldStack(), NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT));
		}
		else
		{
			stateToBitMapPermanent = sortedMap(Configs.modelStateToBitMap);
			blockToBitMapPermanent = sortedMap(Configs.modelBlockToBitMap);
		}
	}

	private void constructManualMaps()
	{
		stateToBitMapManual = new LinkedHashMap<>();
		blockToBitMapManual = new LinkedHashMap<>();
		blockToBitMapAllBlocks = new LinkedHashMap<>();

		if (!designMode && selectedTab == 2)
		{
			for (Block block : BuiltInRegistries.BLOCK)
			{
				Identifier id = BuiltInRegistries.BLOCK.getKey(block);
				BlockState state = block.defaultBlockState();
				if (id == null || state.isAir())
					continue;
				if (id.getNamespace().equals(ChiselsAndBitsReferences.MOD_ID)
						&& api.getItemType(api.getItemStackForState(state)) == ItemType.CHISELED_BLOCK)
					continue;
				addBitToManualMap(state, blockToBitMapPermanent, blockToBitMapAllBlocks);
			}
			blockToBitMapAllBlocks = sortedMap(blockToBitMapAllBlocks);
		}

		for (BlockState state : stateMap.keySet())
		{
			addBitToManualMap(state, stateToBitMapPermanent, stateToBitMapManual);
			if (!designMode)
				addBitToManualMap(state.getBlock().defaultBlockState(), blockToBitMapPermanent, blockToBitMapManual);
		}
		stateToBitMapManual = sortedMap(stateToBitMapManual);
		blockToBitMapManual = sortedMap(blockToBitMapManual);
	}

	private void addBitToManualMap(BlockState state, Map<BlockState, IBitBrush> permanent,
			Map<BlockState, IBitBrush> manual)
	{
		IBitBrush bit = permanent.get(state);
		if (!permanent.containsKey(state))
		{
			try
			{
				bit = api.createBrushFromState(state);
			}
			catch (InvalidBitItem ignored)
			{
				bit = null;
			}
		}
		manual.put(state, bit);
	}

	void addPermanentMapping(BlockState state, IBitBrush bit)
	{
		Map<BlockState, IBitBrush> permanent = getBitMapPermanent();
		if (bit == null)
		{
			permanent.remove(state);
			constructManualMaps();
		}
		else
		{
			permanent.put(state, bit);
			Map<BlockState, IBitBrush> manual = getBitMapManual();
			if (manual.containsKey(state))
				manual.put(state, bit);
		}

		if (designMode)
		{
			refreshList();
			return;
		}

		String key = stateMode ? NBTKeys.STATE_TO_BIT_MAP_PERMANENT : NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT;
		if (bitMapPerTool)
		{
			BitIOHelper.writeStateToBitMapToNBT(getHeldStack(), key, permanent, Configs.saveStatesById);
			PacketRegistration.sendToServer(new PacketAddBitMapping(key, state, bit, Configs.saveStatesById));
		}
		else
		{
			Map<BlockState, IBitBrush> configMap = stateMode ? Configs.modelStateToBitMap : Configs.modelBlockToBitMap;
			if (bit == null)
				configMap.remove(state);
			else
				configMap.put(state, bit);

			String[] entries = BitIOHelper.getEntryStringsFromModelBitMap(configMap);
			if (stateMode)
				Configs.modelStateToBitMapEntryStrings = entries;
			else
				Configs.modelBlockToBitMapEntryStrings = entries;
			BitToolSettingsHelper.setBitMapProperty(stateMode, entries);
		}
		refreshList();
	}

	private void refreshList()
	{
		constructStateToBitCountArray();
		Map<BlockState, IBitBrush> permanent = getBitMapPermanent();
		Map<BlockState, IBitBrush> visibleMap = designMode || selectedTab == 0 || selectedTab == 2
				? getBitMapManual()
				: selectedTab == 3 ? null : permanent;
		bitMappingList.refreshList(visibleMap, permanent,
				isResultsTabSelected() ? stateToBitCountArray : null, searchText, designMode || stateMode);
		setPreviewStack();
		updateButtons();
	}

	private void constructStateToBitCountArray()
	{
		stateToBitCountArray = new LinkedHashMap<>();
		if (designMode)
		{
			for (Map.Entry<BlockState, Integer> entry : stateMap.entrySet())
			{
				try
				{
					stateToBitCountArray.put(entry.getKey(),
							new ArrayList<>(List.of(new BitCount(api.createBrushFromState(entry.getKey()), entry.getValue()))));
				}
				catch (InvalidBitItem ignored)
				{
				}
			}
			return;
		}

		if (!(getHeldStack().getItem() instanceof ItemModelingTool modelingTool))
		{
			previewResultStack = ItemStack.EMPTY;
			return;
		}

		Map<IBitBrush, Integer> bitMap = new HashMap<>();
		if (!modelingTool.mapBitsToStates(api, Configs.replacementBitsUnchiselable,
				Configs.replacementBitsInsufficient, BitInventoryHelper.getInventoryBitCounts(api, minecraft.player),
				stateMap, stateToBitCountArray, stateToBitMapPermanent, blockToBitMapPermanent,
				bitMap, minecraft.player.getAbilities().instabuild).isEmpty())
		{
			previewResultStack = ItemStack.EMPTY;
			return;
		}

		stateToBitCountArray = sortedMap(stateToBitCountArray);
		Map<BlockState, ArrayList<BitCount>> copy = new HashMap<>();
		for (Map.Entry<BlockState, ArrayList<BitCount>> entry : stateToBitCountArray.entrySet())
		{
			ArrayList<BitCount> counts = new ArrayList<>(entry.getValue().size());
			for (BitCount bitCount : entry.getValue())
				counts.add(new BitCount(bitCount.getBit(), bitCount.getCount()));
			copy.put(entry.getKey(), counts);
		}

		IBitAccess access = api.createBitItem(ItemStack.EMPTY);
		previewResultStack = access != null
				&& modelingTool.createModel(null, null, getHeldStack(), stateArray, copy, access)
				? access.getBitsAsItem(null, ItemType.CHISELED_BLOCK, false)
				: ItemStack.EMPTY;
	}

	private void setPreviewStack()
	{
		IBitAccess access = api.createBitItem(ItemStack.EMPTY);
		if (access == null)
		{
			previewStack = ItemStack.EMPTY;
			return;
		}

		IBitBrush fallback = null;
		try
		{
			fallback = api.createBrushFromState(Configs.replacementBitsUnchiselable
					.getDefaultReplacementBit().getDefaultState());
		}
		catch (InvalidBitItem ignored)
		{
		}

		for (int x = 0; x < 16; x++)
		{
			for (int y = 0; y < 16; y++)
			{
				for (int z = 0; z < 16; z++)
				{
					BlockState state = stateArray[x][y][z];
					IBitBrush bit = null;
					if (designMode)
					{
						bit = stateToBitMapManual.get(state);
					}
					else if (state != null && !state.isAir())
					{
						BlockState defaultState = state.getBlock().defaultBlockState();
						boolean savedState = stateToBitMapPermanent.containsKey(state);
						boolean savedBlock = blockToBitMapPermanent.containsKey(defaultState);
						if (stateToBitMapManual.containsKey(state) || savedBlock)
							bit = savedBlock && !savedState
									? blockToBitMapPermanent.get(defaultState)
									: stateToBitMapManual.get(state);
						if (bit == null && (stateToBitMapManual.containsKey(state) || savedBlock))
							bit = fallback;
					}
					try
					{
						access.setBitAt(x, y, z, bit);
					}
					catch (SpaceOccupied ignored)
					{
					}
				}
			}
		}
		previewStack = access.getBitsAsItem(null, ItemType.CHISELED_BLOCK, false);
	}

	private void initDesignMode()
	{
		stateMap = new HashMap<>();
		stateArray = new BlockState[16][16][16];
		IBitAccess design = api.createBitItem(getHeldStack());
		if (design == null)
			design = api.createBitItem(ItemStack.EMPTY);

		for (int x = 0; x < 16; x++)
		{
			for (int y = 0; y < 16; y++)
			{
				for (int z = 0; z < 16; z++)
				{
					IBitBrush bit = design.getBitAt(x, y, z);
					BlockState state = bit.getState();
					stateArray[x][y][z] = state;
					if (!bit.isAir() && state != null)
						stateMap.merge(state, 1, Integer::sum);
				}
			}
		}
	}

	private void saveDesign()
	{
		BitInventoryHelper.setHeldDesignStack(minecraft.player, previewStack);
		PacketRegistration.sendToServer(new PacketSetDesign(previewStack));
		stateToBitMapPermanent.clear();
		initDesignMode();
		constructManualMaps();
		refreshList();
	}

	private void selectTab(int tab)
	{
		if (tab == selectedTab)
			return;
		boolean allBlocksChanged = selectedTab == 2 || tab == 2;
		selectedTab = tab;
		stateMode = BitMappingViewState.stateMode(selectedTab, preferredStateMode);
		if (allBlocksChanged)
			constructManualMaps();
		refreshList();
		PacketRegistration.sendToServer(new PacketSetTabAndStateBlockButton(selectedTab, preferredStateMode));
	}

	private void selectStateMode(boolean states)
	{
		if (states == stateMode || states && selectedTab == 2 || !states && selectedTab == 3)
			return;
		preferredStateMode = states;
		stateMode = states;
		constructManualMaps();
		refreshList();
		PacketRegistration.sendToServer(new PacketSetTabAndStateBlockButton(selectedTab, preferredStateMode));
	}

	private void togglePerTool()
	{
		bitMapPerTool = !bitMapPerTool;
		ItemStackHelper.updateNBT(getHeldStack(), nbt -> nbt.putBoolean(NBTKeys.BIT_MAPS_PER_TOOL, bitMapPerTool));
		PacketRegistration.sendToServer(new PacketBitMappingsPerTool(bitMapPerTool));
		loadPermanentMaps();
		constructManualMaps();
		refreshList();
	}

	private void copyConfigToStack()
	{
		overwriteStackMap(Configs.modelStateToBitMap, NBTKeys.STATE_TO_BIT_MAP_PERMANENT);
		overwriteStackMap(Configs.modelBlockToBitMap, NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT);
		if (bitMapPerTool)
		{
			loadPermanentMaps();
			constructManualMaps();
			refreshList();
		}
		else
			updateButtons();
	}

	private void overwriteStackMap(Map<BlockState, IBitBrush> map, String key)
	{
		BitIOHelper.writeStateToBitMapToNBT(getHeldStack(), key, map, Configs.saveStatesById);
		PacketRegistration.sendToServer(new PacketOverwriteStackBitMappings(map, key, Configs.saveStatesById));
	}

	private void copyStackToConfig()
	{
		Configs.modelStateToBitMapEntryStrings = copyStackMapToConfig(true, NBTKeys.STATE_TO_BIT_MAP_PERMANENT);
		Configs.modelBlockToBitMapEntryStrings = copyStackMapToConfig(false, NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT);
		Configs.initModelingBitMaps();
		if (!bitMapPerTool)
		{
			loadPermanentMaps();
			constructManualMaps();
			refreshList();
		}
		else
			updateButtons();
	}

	private String[] copyStackMapToConfig(boolean states, String key)
	{
		String[] entries = BitIOHelper.getEntryStringsFromModelBitMap(
				BitIOHelper.readStateToBitMapFromNBT(api, getHeldStack(), key));
		BitToolSettingsHelper.setBitMapProperty(states, entries);
		return entries;
	}

	private void resetConfigMaps()
	{
		Configs.modelStateToBitMapEntryStrings = ConfigHandlerExtraBitManipulation.STATE_TO_BIT_MAP_DEFAULT_VALUES.clone();
		Configs.modelBlockToBitMapEntryStrings = ConfigHandlerExtraBitManipulation.BLOCK_TO_BIT_MAP_DEFAULT_VALUES.clone();
		BitToolSettingsHelper.setBitMapProperty(true, Configs.modelStateToBitMapEntryStrings);
		BitToolSettingsHelper.setBitMapProperty(false, Configs.modelBlockToBitMapEntryStrings);
		Configs.initModelingBitMaps();
		if (!bitMapPerTool)
		{
			loadPermanentMaps();
			constructManualMaps();
			refreshList();
		}
		else
			updateButtons();
	}

	private void clearStackMaps()
	{
		BitIOHelper.clearAllBitMapsFromNbt(getHeldStack());
		PacketRegistration.sendToServer(new PacketClearStackBitMappings());
		if (bitMapPerTool)
		{
			loadPermanentMaps();
			constructManualMaps();
			refreshList();
		}
		else
			updateButtons();
	}

	private void updateButtons()
	{
		if (designMode || settingsButton == null)
			return;

		for (int tab = 0; tab < tabButtons.length; tab++)
		{
			tabButtons[tab].active = tab != selectedTab;
			tabButtons[tab].setMessage(Component.literal(tab == selectedTab ? "[" + TAB_LABELS[tab] + "]" : TAB_LABELS[tab]));
		}
		statesButton.active = selectedTab != 2 && !stateMode;
		blocksButton.active = selectedTab != 3 && stateMode;
		statesButton.setMessage(Component.literal(stateMode ? "[States]" : "States"));
		blocksButton.setMessage(Component.literal(stateMode ? "Blocks" : "[Blocks]"));
		settingsButton.setMessage(Component.literal(showSettings ? "←" : "⚙"));

		perToolButton.visible = configToStackButton.visible = stackToConfigButton.visible
				= resetConfigButton.visible = clearStackButton.visible = showSettings;
		perToolButton.setMessage(Component.literal(bitMapPerTool ? "☑" : "☐"));
		if (!showSettings)
			return;

		Map<BlockState, IBitBrush> stackStates = sortedMap(BitIOHelper.readStateToBitMapFromNBT(
				api, getHeldStack(), NBTKeys.STATE_TO_BIT_MAP_PERMANENT));
		Map<BlockState, IBitBrush> stackBlocks = sortedMap(BitIOHelper.readStateToBitMapFromNBT(
				api, getHeldStack(), NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT));
		boolean differs = !sameMap(Configs.modelStateToBitMap, stackStates)
				|| !sameMap(Configs.modelBlockToBitMap, stackBlocks);
		configToStackButton.active = differs;
		stackToConfigButton.active = differs;
		resetConfigButton.active = !sameMap(Configs.modelStateToBitMap,
				BitIOHelper.getModelBitMapFromEntryStrings(ConfigHandlerExtraBitManipulation.STATE_TO_BIT_MAP_DEFAULT_VALUES))
				|| !sameMap(Configs.modelBlockToBitMap,
				BitIOHelper.getModelBitMapFromEntryStrings(ConfigHandlerExtraBitManipulation.BLOCK_TO_BIT_MAP_DEFAULT_VALUES));
		clearStackButton.active = BitIOHelper.hasBitMapsInNbt(getHeldStack());
	}

	private boolean sameMap(Map<BlockState, IBitBrush> first, Map<BlockState, IBitBrush> second)
	{
		return BitIOHelper.areSortedBitMapsIdentical(sortedMap(first), sortedMap(second));
	}

	private Map<BlockState, IBitBrush> getBitMapManual()
	{
		if (designMode)
			return stateToBitMapManual;
		return selectedTab == 2 ? blockToBitMapAllBlocks : stateMode ? stateToBitMapManual : blockToBitMapManual;
	}

	private Map<BlockState, IBitBrush> getBitMapPermanent()
	{
		return designMode || stateMode ? stateToBitMapPermanent : blockToBitMapPermanent;
	}

	private boolean isResultsTabSelected()
	{
		return designMode || selectedTab == 3;
	}

	private static <V> LinkedHashMap<BlockState, V> sortedMap(Map<BlockState, V> map)
	{
		LinkedHashMap<BlockState, V> sorted = new LinkedHashMap<>();
		map.entrySet().stream()
				.sorted(Comparator.comparing(entry -> stateSortKey(entry.getKey())))
				.forEach(entry -> sorted.put(entry.getKey(), entry.getValue()));
		return sorted;
	}

	private static String stateSortKey(BlockState state)
	{
		Identifier id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
		return (id == null ? "" : id.toString()) + state;
	}

	ItemStack getHeldStack()
	{
		return menu.getHeldStack();
	}

	ItemStack getCarriedStack()
	{
		return menu.getCarried();
	}

	void setCarriedStack(ItemStack stack)
	{
		menu.setCarried(stack);
		PacketRegistration.sendToServer(new PacketCursorStack(stack));
	}

	IChiselAndBitsAPI api()
	{
		return api;
	}

	boolean isStateMode()
	{
		return designMode || stateMode;
	}

	boolean isCreative()
	{
		return minecraft.player != null && minecraft.player.getAbilities().instabuild;
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		if (designMode)
		{
			graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, leftPos + 24, topPos,
					24, 0, imageWidth - 24, imageHeight, 256, 256);
		}
		else
		{
			graphics.blit(RenderPipelines.GUI_TEXTURED, GUI_TEXTURE, leftPos, topPos,
					0, 0, imageWidth, imageHeight, 256, 256);
		}
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
	{
		graphics.text(font, Component.literal(designMode ? "Design" : TAB_NAMES[selectedTab]), 127, 7, 0xFF404040, false);
		if (designMode)
			graphics.text(font, playerInventoryTitle, 60, imageHeight - 94, 0xFF404040, false);

		if (!designMode && showSettings)
		{
			graphics.text(font, Component.literal("Map Per Tool"), 163, 29, 0xFF404040, false);
		}
		else
		{
			ItemStack stack = getPreviewStack();
			if (stack.isEmpty())
				graphics.textWithWordWrap(font, Component.literal("No Preview Available"), 148, 58, 70, 0xFF404040);
			else
				extractPreview(graphics, stack);
		}

		if (bitMappingList != null && bitMappingList.size() == 0)
			graphics.textWithWordWrap(font, Component.literal("No " + (isStateMode() ? "States" : "Blocks") + " Found"),
					53, 58, 60, 0xFF404040);
	}

	private void extractPreview(GuiGraphicsExtractor graphics, ItemStack stack)
	{
		TrackingItemStackRenderState renderState = new TrackingItemStackRenderState();
		minecraft.getItemModelResolver().updateForTopItem(renderState, stack, ItemDisplayContext.NONE,
				minecraft.level, minecraft.player, 0);
		if (renderState.isEmpty())
			return;

		ItemStackRenderStateAccessor accessor = (ItemStackRenderStateAccessor) (Object) renderState;
		ItemTransform transform = new ItemTransform(
				new Vector3f(previewRotationX, previewRotationY, 0.0F), new Vector3f(), new Vector3f(1.0F));
		for (int layer = 0; layer < accessor.extrabitmanipulation$getActiveLayerCount(); layer++)
			accessor.extrabitmanipulation$getLayers()[layer].setItemTransform(transform);

		graphics.enableScissor(PREVIEW_X, PREVIEW_Y, PREVIEW_X + PREVIEW_WIDTH, PREVIEW_Y + PREVIEW_HEIGHT);
		graphics.pose().pushMatrix();
		graphics.pose().translate(PREVIEW_X + PREVIEW_WIDTH / 2.0F + previewTranslationX,
				PREVIEW_Y + PREVIEW_HEIGHT / 2.0F + previewTranslationY);
		graphics.pose().scale(previewScale, previewScale);
		graphics.guiRenderState.addItem(new GuiItemRenderState(new Matrix3x2f(graphics.pose()), renderState,
				-8, -8, graphics.scissorStack.peek()));
		graphics.pose().popMatrix();
		graphics.disableScissor();
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
	{
		if (!previewDragging && bitMappingList != null)
		{
			GuiListBitMappingEntry entry = bitMappingList.entryAt(mouseX, mouseY);
			if (entry != null)
			{
				if (entry.isOverBit(mouseX, mouseY))
				{
					graphics.setComponentTooltipForNextFrame(font, bitTooltip(entry), mouseX, mouseY);
					return;
				}
				if (entry.isOverState(mouseX, mouseY))
				{
					String name = isStateMode() ? entry.getState().toString()
							: String.valueOf(BuiltInRegistries.BLOCK.getKey(entry.getState().getBlock()));
					graphics.setTooltipForNextFrame(font,
							Component.literal((isStateMode() ? "State: " : "Block: ") + name), mouseX, mouseY);
					return;
				}
			}
		}
		super.extractTooltip(graphics, mouseX, mouseY);
	}

	private List<Component> bitTooltip(GuiListBitMappingEntry entry)
	{
		List<Component> lines = new ArrayList<>();
		for (BitCount bitCount : entry.getBitCountArray())
		{
			IBitBrush bit = bitCount.getBit();
			ItemStack bitStack = bit == null ? ItemStack.EMPTY : bit.getItemStack(1);
			String name = !bitStack.isEmpty() ? BitToolSettingsHelper.getBitName(bitStack)
					: bit != null && bit.isAir() ? "Empty / Air" : "Unmapped / unchiselable";
			String count = designMode || !entry.isInteractive() ? " (" + bitCount.getCount() + ")" : "";
			lines.add(Component.literal("Bit: " + name + count)
					.withStyle(ChatFormatting.DARK_RED));
		}
		if (entry.getBitCountArray().isEmpty())
			lines.add(Component.literal("Unmapped / unchiselable").withStyle(ChatFormatting.DARK_RED));
		if (entry.isManuallyMapped())
			lines.add(Component.literal("Manually mapped").withStyle(ChatFormatting.BLUE));
		if (entry.isInteractive())
		{
			lines.add(Component.literal("Click with a bit or block to map").withStyle(ChatFormatting.AQUA));
			lines.add(Component.literal("Shift-click empty: map to air").withStyle(ChatFormatting.AQUA));
			lines.add(Component.literal("Ctrl-click empty: remove mapping").withStyle(ChatFormatting.AQUA));
			lines.add(Component.literal("Creative middle-click: pick stack").withStyle(ChatFormatting.AQUA));
		}
		return lines;
	}

	@Override
	public boolean keyPressed(KeyEvent event)
	{
		if (showSettings && (event.isEscape() || minecraft.options.keyInventory.matches(event)))
		{
			showSettings = false;
			updateButtons();
			return true;
		}
		if (!searchField.isFocused() && event.key() == com.mojang.blaze3d.platform.InputConstants.KEY_C)
		{
			previewTranslationX = previewTranslationY = 0.0F;
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
		if (!showSettings && isOverPreview(event.x(), event.y()))
		{
			if (event.button() == 2 && getCarriedStack().isEmpty()
					&& minecraft.player.getAbilities().instabuild && !getPreviewStack().isEmpty())
			{
				ItemStack stack = getPreviewStack().copy();
				stack.setCount(Math.min(stack.getMaxStackSize(), 64));
				setCarriedStack(stack);
				return true;
			}
			if (event.button() == 0 || event.button() == 1)
			{
				previewDragging = true;
				previewDragButton = event.button();
				previewDragStartX = event.x();
				previewDragStartY = event.y();
				previewDragTranslationX = previewTranslationX;
				previewDragTranslationY = previewTranslationY;
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY)
	{
		if (!previewDragging)
			return super.mouseDragged(event, dragX, dragY);

		double deltaX = previewDragStartX - event.x();
		double deltaY = previewDragStartY - event.y();
		if (previewDragButton == 0)
		{
			previewDragStartX = event.x();
			previewDragStartY = event.y();
			if (event.hasShiftDown() || event.hasControlDown())
				previewScale = BitMappingViewState.clampScale(previewScale + (float) (deltaY * 0.05F * previewScale));
			else
			{
				previewRotationX = Mth.clamp(previewRotationX - (float) (deltaY / previewScale * 4.5F), -90.0F, 90.0F);
				previewRotationY -= (float) (deltaX / previewScale * 4.5F);
			}
		}
		else
		{
			previewTranslationX = previewDragTranslationX - (float) deltaX;
			previewTranslationY = previewDragTranslationY - (float) deltaY;
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event)
	{
		if (previewDragging)
		{
			previewDragging = false;
			updateButtons();
			return true;
		}
		return super.mouseReleased(event);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount)
	{
		if (!showSettings && verticalAmount != 0.0D && isOverPreview(mouseX, mouseY))
		{
			float oldScale = previewScale;
			previewScale = BitMappingViewState.clampScale(previewScale + (float) (verticalAmount * 0.1F * previewScale));
			if (previewScale != oldScale)
			{
				float centerX = leftPos + PREVIEW_X + PREVIEW_WIDTH / 2.0F + previewTranslationX;
				float centerY = topPos + PREVIEW_Y + PREVIEW_HEIGHT / 2.0F + previewTranslationY;
				float factor = previewScale / oldScale - 1.0F;
				previewTranslationX -= (float) (mouseX - centerX) * factor;
				previewTranslationY -= (float) (mouseY - centerY) * factor;
			}
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	private boolean isOverPreview(double mouseX, double mouseY)
	{
		return mouseX >= leftPos + PREVIEW_X && mouseX < leftPos + PREVIEW_X + PREVIEW_WIDTH
				&& mouseY >= topPos + PREVIEW_Y && mouseY < topPos + PREVIEW_Y + PREVIEW_HEIGHT;
	}

	private ItemStack getPreviewStack()
	{
		return !designMode && isResultsTabSelected() ? previewResultStack : previewStack;
	}

	@Override
	protected void containerTick()
	{
		if (minecraft.player == null || !menu.stillValid(minecraft.player))
		{
			onClose();
			return;
		}
		super.containerTick();
	}
}
