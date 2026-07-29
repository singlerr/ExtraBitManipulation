package com.phylogeny.extrabitmanipulation.item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.config.ConfigReplacementBits;
import com.phylogeny.extrabitmanipulation.helper.BitIOHelper;
import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ModelReadData;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ModelWriteData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.packet.PacketCreateModel;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import mod.chiselsandbits.api.APIExceptions.CannotBeChiseled;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.APIExceptions.SpaceOccupied;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public class ItemModelingTool extends ItemBitToolBase
{
	public static final String[] AREA_MODE_TITLES = new String[]{"Centered", "Corner", "Drawn"};
	public static final String[] SNAP_MODE_TITLES = new String[]{"Off", "Snap-to-Chunk XZ", "Snap-to-Chunk XYZ"};

	public ItemModelingTool(String name)
	{
		super(name);
	}

	public CompoundTag initialize(ItemStack stack, ModelReadData modelingData)
	{
		CompoundTag nbt = ItemStackHelper.initNBT(stack);
		initInt(nbt, NBTKeys.MODEL_AREA_MODE, modelingData.getAreaMode());
		initInt(nbt, NBTKeys.MODEL_SNAP_MODE, modelingData.getSnapMode());
		initBoolean(nbt, NBTKeys.MODEL_GUI_OPEN, modelingData.getGuiOpen());
		ItemStackHelper.setNBT(stack, nbt);
		return nbt;
	}

	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		Player player = context.getPlayer();
		if (player == null)
			return InteractionResult.PASS;

		ItemStack stack = context.getItemInHand();
		CompoundTag nbt = ItemStackHelper.getNBT(stack);
		if (context.getLevel().isClientSide() && nbt != null)
		{
			ModelWriteData modelingData = new ModelWriteData(nbt.getBooleanOr(NBTKeys.BIT_MAPS_PER_TOOL, false));
			if (createModel(stack, player, context.getLevel(), context.getClickedPos(), context.getClickedFace(), modelingData)
					== InteractionResult.SUCCESS)
				PacketRegistration.sendToServer(new PacketCreateModel(context.getClickedPos(), context.getClickedFace(), modelingData));
		}
		return InteractionResult.SUCCESS;
	}

	public InteractionResult createModel(ItemStack stack, Player player, Level level, BlockPos pos,
			Direction facing, ModelWriteData modelingData)
	{
		CompoundTag nbt = ItemStackHelper.getNBT(stack);
		if (nbt == null)
			return InteractionResult.FAIL;

		if (!level.getBlockState(pos).canBeReplaced())
		{
			pos = pos.relative(facing);
			if (!level.isEmptyBlock(pos))
				return InteractionResult.FAIL;
		}
		level.removeBlock(pos, false);
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		if (!nbt.contains(NBTKeys.SAVED_STATES))
			return InteractionResult.FAIL;

		Map<BlockState, Integer> stateMap = new HashMap<>();
		BlockState[][][] stateArray = new BlockState[16][16][16];
		BitIOHelper.readStatesFromNBT(nbt, stateMap, stateArray);
		Map<BlockState, ArrayList<BitCount>> stateToBitCountArray = new HashMap<>();
		Map<IBitBrush, Integer> bitMap = new HashMap<>();
		Map<BlockState, Integer> missingBitMap = mapBitsToStates(api, modelingData.getReplacementBitsUnchiselable(),
				modelingData.getReplacementBitsInsufficient(), BitInventoryHelper.getInventoryBitCounts(api, player), stateMap,
				stateToBitCountArray, modelingData.getStateToBitMap(api, stack), modelingData.getBlockToBitMap(api, stack),
				bitMap, player.getAbilities().instabuild);
		if (!missingBitMap.isEmpty())
		{
			if (level.isClientSide())
			{
				int missingBitCount = missingBitMap.values().stream().mapToInt(Integer::intValue).sum();
				sendMessage(player, "Missing " + missingBitCount + " bits to represent the following blocks:");
				for (Map.Entry<BlockState, Integer> entry : missingBitMap.entrySet())
					sendMessage(player, "  " + entry.getValue() + " - " + getBlockName(api, entry.getKey()));
			}
			return InteractionResult.FAIL;
		}
		return createModel(player, level, pos, stack, api, stateArray, stateToBitCountArray, bitMap);
	}

	private InteractionResult createModel(Player player, Level level, BlockPos pos, ItemStack stack,
			IChiselAndBitsAPI api, BlockState[][][] stateArray,
			Map<BlockState, ArrayList<BitCount>> stateToBitCountArray, Map<IBitBrush, Integer> bitMap)
	{
		IBitAccess bitAccess;
		try
		{
			bitAccess = api.getBitAccess(level, pos);
		}
		catch (CannotBeChiseled ignored)
		{
			return InteractionResult.FAIL;
		}

		try
		{
			api.beginUndoGroup(player);
			if (!createModel(player, level, stack, stateArray, stateToBitCountArray, bitAccess))
				return InteractionResult.FAIL;
			bitAccess.commitChanges(true);
		}
		finally
		{
			api.endUndoGroup(player);
		}

		if (!level.isClientSide() && !player.getAbilities().instabuild)
		{
			for (Map.Entry<IBitBrush, Integer> entry : bitMap.entrySet())
				BitInventoryHelper.removeOrAddInventoryBits(api, player, entry.getKey().getItemStack(1), entry.getValue(), false);
			player.containerMenu.broadcastChanges();
		}
		damageTool(stack, player);
		return InteractionResult.SUCCESS;
	}

	public boolean createModel(Player player, Level level, ItemStack stack, BlockState[][][] stateArray,
			Map<BlockState, ArrayList<BitCount>> stateToBitCountArray, IBitAccess bitAccess)
	{
		if (!ItemStackHelper.hasKey(stack, NBTKeys.SAVED_STATES))
			return false;

		for (int i = 0; i < 16; i++)
		{
			for (int j = 0; j < 16; j++)
			{
				for (int k = 0; k < 16; k++)
				{
					try
					{
						IBitBrush bit = null;
						BlockState state = stateArray[i][j][k];
						if (!state.isAir())
						{
							List<BitCount> bitCounts = stateToBitCountArray.get(state);
							if (bitCounts != null)
							{
								for (BitCount bitCount : bitCounts)
								{
									if (bitCount.count > 0)
									{
										bitCount.count--;
										bit = bitCount.bit;
										break;
									}
								}
							}
						}
						bitAccess.setBitAt(i, j, k, bit);
					}
					catch (SpaceOccupied ignored)
					{
						if (level != null && level.isClientSide())
							sendMessage(player, "Multipart(s) are in the way.");
						return false;
					}
				}
			}
		}
		return true;
	}

	public Map<BlockState, Integer> mapBitsToStates(IChiselAndBitsAPI api,
			ConfigReplacementBits replacementBitsUnchiselable, ConfigReplacementBits replacementBitsInsufficient,
			Map<Integer, Integer> inventoryBitCounts, Map<BlockState, Integer> stateMap,
			Map<BlockState, ArrayList<BitCount>> stateToBitCountArray, Map<BlockState, IBitBrush> manualStateToBitMap,
			Map<BlockState, IBitBrush> manualBlockToBitMap, Map<IBitBrush, Integer> bitMap, boolean isCreative)
	{
		Map<BlockState, Integer> missingBitMap = new HashMap<>();
		Map<BlockState, Integer> skippedStatesMap = new HashMap<>();
		Map<BlockState, ArrayList<BitCount>> skippedBitCountArrayMap = new HashMap<>();
		for (int pass = 0; pass < 2; pass++)
		{
			for (BlockState state : stateMap.keySet())
			{
				if (pass == 1 && !skippedStatesMap.containsKey(state))
					continue;

				int bitCount = stateMap.get(state);
				ArrayList<BitCount> bitCountArray = pass == 1 ? skippedBitCountArrayMap.get(state) : new ArrayList<>();
				int remainingBitCount = pass == 1 ? skippedStatesMap.get(state) : 0;
				try
				{
					if (pass == 0)
					{
						BlockState defaultState = state.getBlock().defaultBlockState();
						IBitBrush bit = manualStateToBitMap.containsKey(state) ? manualStateToBitMap.get(state)
								: manualBlockToBitMap.containsKey(defaultState) ? manualBlockToBitMap.get(defaultState)
								: api.createBrushFromState(state);
						remainingBitCount = addBitCountObject(bitCountArray, bitMap, inventoryBitCounts,
								bit, bitCount, isCreative);
					}
					if (remainingBitCount > 0)
					{
						remainingBitCount = getReplacementBit(api, replacementBitsInsufficient, bitMap,
								inventoryBitCounts, bitCountArray, remainingBitCount, isCreative, pass);
						if (remainingBitCount < 0)
						{
							skippedStatesMap.put(state, -remainingBitCount);
							skippedBitCountArrayMap.put(state, bitCountArray);
						}
					}
				}
				catch (InvalidBitItem ignored)
				{
					remainingBitCount = getReplacementBit(api, replacementBitsUnchiselable, bitMap,
							inventoryBitCounts, bitCountArray, bitCount, isCreative, pass);
					if (remainingBitCount < 0)
					{
						skippedStatesMap.put(state, -remainingBitCount);
						skippedBitCountArrayMap.put(state, bitCountArray);
					}
				}
				stateToBitCountArray.put(state, bitCountArray);
				if (remainingBitCount > 0 && (pass == 1 || !skippedStatesMap.containsKey(state)))
					missingBitMap.put(state, remainingBitCount);
			}
			if (skippedStatesMap.isEmpty())
				break;
		}
		return missingBitMap;
	}

	private int getReplacementBit(IChiselAndBitsAPI api, ConfigReplacementBits replacementBitsConfig,
			Map<IBitBrush, Integer> bitMap, Map<Integer, Integer> inventoryBitCounts,
			ArrayList<BitCount> bitCountArray, int remainingBitCount, boolean isCreative, int pass)
	{
		if (pass == 0 && replacementBitsConfig.useDefaultReplacementBit())
		{
			try
			{
				remainingBitCount = addBitCountObject(bitCountArray, bitMap, inventoryBitCounts,
						api.createBrush(replacementBitsConfig.getDefaultReplacementBit().getDefaultValue()),
						remainingBitCount, isCreative);
			}
			catch (InvalidBitItem ignored)
			{
			}
		}
		if (remainingBitCount > 0 && replacementBitsConfig.useAnyBitsAsReplacements())
		{
			if (pass == 0)
				return -remainingBitCount;

			try
			{
				for (Integer stateId : inventoryBitCounts.keySet())
				{
					remainingBitCount = addBitCountObject(bitCountArray, bitMap, inventoryBitCounts,
							api.createBrushFromState(Block.stateById(stateId)), remainingBitCount, isCreative);
					if (remainingBitCount == 0)
						break;
				}
			}
			catch (InvalidBitItem ignored)
			{
			}
		}
		if (remainingBitCount > 0 && replacementBitsConfig.useAirAsReplacement())
		{
			try
			{
				remainingBitCount = addBitCountObject(bitCountArray, bitMap, inventoryBitCounts,
						api.createBrush(ItemStack.EMPTY), remainingBitCount, isCreative);
			}
			catch (InvalidBitItem ignored)
			{
			}
		}
		return remainingBitCount;
	}

	private int addBitCountObject(ArrayList<BitCount> bitCountArray, Map<IBitBrush, Integer> bitMap,
			Map<Integer, Integer> inventoryBitCounts, IBitBrush bit, int bitCount, boolean isCreative)
	{
		if (bit.isAir())
		{
			bitCountArray.add(new BitCount(bit, bitCount));
			return 0;
		}
		boolean hasBitSurvival = inventoryBitCounts.containsKey(bit.getStateID()) && !isCreative;
		int inventoryBitCount = isCreative ? Integer.MAX_VALUE
				: hasBitSurvival ? inventoryBitCounts.get(bit.getStateID()) : 0;
		if (inventoryBitCount > 0)
		{
			int bitCount2 = Math.min(inventoryBitCount, bitCount);
			bitCountArray.add(new BitCount(bit, bitCount2));
			bitCount -= bitCount2;
			bitMap.merge(bit, bitCount2, Integer::sum);
			if (hasBitSurvival)
				inventoryBitCounts.put(bit.getStateID(), inventoryBitCount - bitCount2);
		}
		return bitCount;
	}

	private static void sendMessage(Player player, String message)
	{
		player.sendSystemMessage(Component.literal(message));
	}

	private static String getBlockName(IChiselAndBitsAPI api, BlockState state)
	{
		ItemStack blockStack = api.getItemStackForState(state);
		if (!blockStack.isEmpty())
			return blockStack.getHoverName().getString();

		String path = !state.getFluidState().isEmpty()
				? BuiltInRegistries.FLUID.getKey(state.getFluidState().getType()).getPath()
				: BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
		String[] words = path.replace('_', ' ').split(" ");
		for (int i = 0; i < words.length; i++)
			if (!words[i].isEmpty())
				words[i] = words[i].substring(0, 1).toUpperCase(Locale.ROOT) + words[i].substring(1);
		return String.join(" ", words);
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> builder, TooltipFlag flag)
	{
		List<String> tooltip = new ArrayList<>();
		boolean shiftDown = Minecraft.getInstance().hasShiftDown();
		boolean ctrlDown = Minecraft.getInstance().hasControlDown();
		addColorInformation(tooltip, shiftDown);
		CompoundTag nbt = ItemStackHelper.getNBT(stack);
		int areaMode = BitToolSettingsHelper.getModelAreaMode(nbt);
		int snapMode = BitToolSettingsHelper.getModelSnapMode(nbt);
		if (!ctrlDown || shiftDown)
			tooltip.add(colorSettingText(BitToolSettingsHelper.getModelAreaModeText(areaMode), Configs.modelAreaMode));
		if (shiftDown)
		{
			tooltip.add(colorSettingText(BitToolSettingsHelper.getModelSnapModeText(snapMode), Configs.modelSnapMode));
			tooltip.add(colorSettingText(BitToolSettingsHelper.getModelGuiOpenText(nbt), Configs.modelGuiOpen));
		}
		else if (ctrlDown)
		{
			if (areaMode == 2)
			{
				tooltip.add("Left click a block, drag to");
				tooltip.add("    another block, then release");
				tooltip.add("    to read all intersecting");
				tooltip.add("    block states.");
			}
			else
			{
				tooltip.add("Left click a block to read all");
				String readText = "    block states in an area";
				if (areaMode == 0)
				{
					tooltip.add(readText);
					tooltip.add("    centered on the nearest");
				}
				else
				{
					tooltip.add(readText + " that");
					tooltip.add("    faces away from the player");
					tooltip.add("    and has one of its corners");
					tooltip.add("    positioned on the nearest");
				}
				tooltip.add("    block grid vertex.");
				if (snapMode > 0)
				{
					tooltip.add("    (the area will snap in the");
					tooltip.add(snapMode == 1 ? "    XZ axes to the 2D chuck" : "    XYZ axes to the 3D chuck");
					tooltip.add("    containing the block looked at)");
				}
			}

			tooltip.add("Right click to create model block.");
			tooltip.add("");
			String shiftText = getColoredKeyBindText(KeyBindingsExtraBitManipulation.SHIFT);
			if (KeyBindingsExtraBitManipulation.OPEN_BIT_MAPPING_GUI.getKeyBinding().isDefault())
			{
				tooltip.add(shiftText + " right click to open");
				tooltip.add("    mapping/preview GUI.");
			}
			else
			{
				tooltip.add(shiftText + " right click or press " + KeyBindingsExtraBitManipulation.OPEN_BIT_MAPPING_GUI.getText());
				tooltip.add("    to open mapping/preview GUI.");
			}
			tooltip.add(shiftText + " mouse wheel to cycle");
			tooltip.add("    area modes.");
			tooltip.add("");
			String controlText = getColoredKeyBindText(KeyBindingsExtraBitManipulation.CONTROL);
			tooltip.add(controlText + " right click to toggle GUI");
			tooltip.add("    opening upon model read.");
			tooltip.add(controlText + " mouse wheel to");
			tooltip.add("    cycle chunk snap mode.");
			addKeybindReminders(tooltip, KeyBindingsExtraBitManipulation.SHIFT, KeyBindingsExtraBitManipulation.CONTROL);
		}
		else
		{
			addKeyInformation(tooltip, true);
		}
		tooltip.forEach(line -> builder.accept(Component.literal(line)));
	}

	public static class BitCount
	{
		private IBitBrush bit;
		private int count;

		public BitCount(IBitBrush bit, int count)
		{
			this.bit = bit;
			this.count = count;
		}

		public IBitBrush getBit()
		{
			return bit;
		}

		public void setBit(IBitBrush bit)
		{
			this.bit = bit;
		}

		public int getCount()
		{
			return count;
		}
	}
}
