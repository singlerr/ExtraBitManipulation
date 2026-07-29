package com.phylogeny.extrabitmanipulation.helper;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.reference.ChiselsAndBitsReferences;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.shape.Shape;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.APIExceptions.SpaceOccupied;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBag;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.ItemType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.phys.Vec3;

public final class BitInventoryHelper
{
	private BitInventoryHelper()
	{
	}

	public static Map<Integer, Integer> getInventoryBitCounts(IChiselAndBitsAPI api, Player player)
	{
		Map<Integer, Integer> bitCounts = new HashMap<>();
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++)
		{
			ItemStack stack = inventory.getItem(i);
			if (isBitStack(api, stack))
			{
				addInventoryBitCount(api, player, stack, bitCounts);
				continue;
			}

			IBitBag bitBag = api.getBitbag(stack);
			if (bitBag == null)
				continue;

			for (int slot = 0; slot < bitBag.getSlots(); slot++)
				addInventoryBitCount(api, player, bitBag.getStackInSlot(slot), bitCounts);
		}
		return getSortedLinkedHashMap(bitCounts, (first, second) ->
				Integer.compare(((Map.Entry<Integer, Integer>) second).getValue(),
						((Map.Entry<Integer, Integer>) first).getValue()));
	}

	private static void addInventoryBitCount(IChiselAndBitsAPI api, Player player, ItemStack stack,
			Map<Integer, Integer> bitCounts)
	{
		try
		{
			int stateId = api.createBrush(stack).getStateID();
			bitCounts.computeIfAbsent(stateId, ignored -> countInventoryBits(api, player, stack));
		}
		catch (InvalidBitItem ignored)
		{
		}
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	public static LinkedHashMap getSortedLinkedHashMap(Map values, Comparator<Object> comparator)
	{
		List<Map.Entry> entries = new ArrayList<>(values.entrySet());
		entries.sort(comparator);
		LinkedHashMap sorted = new LinkedHashMap();
		for (Map.Entry entry : entries)
			sorted.put(entry.getKey(), entry.getValue());
		return sorted;
	}

	public static int countInventoryBits(IChiselAndBitsAPI api, Player player, ItemStack stackBitType)
	{
		int count = 0;
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++)
		{
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty())
				continue;

			count += getBitCountFromStack(api, stackBitType, stack);
			IBitBag bitBag = api.getBitbag(stack);
			if (bitBag == null)
				continue;

			for (int slot = 0; slot < bitBag.getSlots(); slot++)
				count += getBitCountFromStack(api, stackBitType, bitBag.getStackInSlot(slot));
		}
		return count;
	}

	public static int countInventoryBlocks(Player player, Block block)
	{
		int count = 0;
		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++)
		{
			ItemStack stack = inventory.getItem(i);
			if (!stack.isEmpty() && stack.getItem() instanceof BlockItem blockItem && blockItem.getBlock() == block)
				count += stack.getCount();
		}
		return count;
	}

	private static int getBitCountFromStack(IChiselAndBitsAPI api, ItemStack stackBitType, ItemStack stack)
	{
		return areBitStacksEqual(api, stackBitType, stack) ? stack.getCount() : 0;
	}

	private static boolean areBitStacksEqual(IChiselAndBitsAPI api, ItemStack stackBitType, ItemStack putativeBitStack)
	{
		return isBitStack(api, putativeBitStack) && ItemStack.isSameItemSameComponents(putativeBitStack, stackBitType);
	}

	public static boolean isBitStack(IChiselAndBitsAPI api, ItemStack putativeBitStack)
	{
		return !putativeBitStack.isEmpty() && api.getItemType(putativeBitStack) == ItemType.CHISELED_BIT;
	}

	public static void removeBitsFromBlocks(IChiselAndBitsAPI api, Player player, ItemStack bitStack, Block block, int quota)
	{
		if (quota <= 0)
			return;

		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++)
		{
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem blockItem) || blockItem.getBlock() != block)
				continue;

			int count = stack.getCount();
			for (int j = 0; j < count; j++)
			{
				if (quota >= 4096)
				{
					quota -= 4096;
					stack.shrink(1);
				}
				else
				{
					stack.shrink(1);
					break;
				}
				if (quota <= 0)
					break;
			}
			if (quota > 0 && quota < 4096)
			{
				Vec3 spawnPos = player.position();
				quota = 4096 - quota;
				int stackCount = (int) Math.ceil(quota / 64.0);
				for (int j = 0; j < stackCount; j++)
				{
					ItemStack returnedBits = bitStack.copy();
					returnedBits.setCount(Math.min(64, quota));
					quota -= returnedBits.getCount();
					api.giveBitToPlayer(player, returnedBits, spawnPos);
				}
			}
			if (quota <= 0)
				break;
		}
	}

	public static int removeOrAddInventoryBits(IChiselAndBitsAPI api, Player player, ItemStack stackBitType,
			int quota, boolean addBits)
	{
		if (quota <= 0)
			return quota;

		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++)
		{
			ItemStack stack = inventory.getItem(i);
			if (!addBits)
				quota = removeBitsFromStack(api, stackBitType, quota, inventory, null, i, stack);

			IBitBag bitBag = api.getBitbag(stack);
			if (bitBag != null)
			{
				for (int slot = 0; slot < bitBag.getSlots(); slot++)
				{
					quota = addBits ? addBitsToBag(quota, bitBag, slot, stackBitType)
							: removeBitsFromStack(api, stackBitType, quota, null, bitBag, slot, bitBag.getStackInSlot(slot));
					if (quota <= 0)
						break;
				}
			}
			if (quota <= 0)
				break;
		}
		return quota;
	}

	private static int addBitsToBag(int quota, IBitBag bitBag, int index, ItemStack stack)
	{
		if (!stack.isEmpty())
		{
			int size = stack.getCount();
			ItemStack remainingStack = bitBag.insertItem(index, stack, false);
			int reduction = size - (remainingStack.isEmpty() ? 0 : remainingStack.getCount());
			quota -= reduction;
			stack.shrink(reduction);
		}
		return quota;
	}

	private static int removeBitsFromStack(IChiselAndBitsAPI api, ItemStack setBitStack, int quota,
			@Nullable Inventory inventory, @Nullable IBitBag bitBag, int index, ItemStack stack)
	{
		if (!areBitStacksEqual(api, setBitStack, stack))
			return quota;

		int size = stack.getCount();
		if (size > quota)
		{
			if (bitBag != null)
				bitBag.extractItem(index, quota, false);
			else
				stack.shrink(quota);
			return 0;
		}

		if (bitBag != null)
			bitBag.extractItem(index, size, false);
		else if (inventory != null)
			inventory.setItem(index, ItemStack.EMPTY);
		return quota - size;
	}

	public static void giveOrDropStacks(Player player, Level level, BlockPos pos, Shape shape,
			IChiselAndBitsAPI api, @Nullable Map<BlockState, Integer> bitTypes)
	{
		if (bitTypes == null)
			return;

		for (Map.Entry<BlockState, Integer> entry : bitTypes.entrySet())
		{
			BlockState state = entry.getKey();
			ItemStack stackBitType;
			IBitBrush bitType;
			try
			{
				stackBitType = api.getBitItem(state);
				if (stackBitType.isEmpty())
					continue;
				bitType = api.createBrush(stackBitType);
			}
			catch (InvalidBitItem ignored)
			{
				continue;
			}

			int totalBits = entry.getValue();
			if (Configs.dropBitsAsFullChiseledBlocks && totalBits >= 4096)
			{
				IBitAccess bitAccess = api.createBitItem(ItemStack.EMPTY);
				if (bitAccess != null)
				{
					setAllBits(bitAccess, bitType);
					int blockCount = totalBits / 4096;
					totalBits -= blockCount * 4096;
					while (blockCount > 0)
					{
						int stackSize = Math.min(64, blockCount);
						ItemStack chiseledStack = bitAccess.getBitsAsItem(null, ItemType.CHISELED_BLOCK, false);
						if (!chiseledStack.isEmpty())
						{
							chiseledStack.setCount(stackSize);
							givePlayerStackOrDropOnGround(player, level, api, pos, shape, chiseledStack);
						}
						blockCount -= stackSize;
					}
				}
			}

			while (totalBits > 0)
			{
				int quota = Math.min(64, totalBits);
				givePlayerStackOrDropOnGround(player, level, api, pos, shape, bitType.getItemStack(quota));
				totalBits -= quota;
			}
		}
		bitTypes.clear();
		if (Configs.placeBitsInInventory)
			player.containerMenu.broadcastChanges();
	}

	private static void givePlayerStackOrDropOnGround(Player player, Level level, IChiselAndBitsAPI api,
			BlockPos pos, Shape shape, ItemStack stack)
	{
		if (Configs.placeBitsInInventory)
		{
			removeOrAddInventoryBits(api, player, stack, stack.getCount(), true);
			if (!stack.isEmpty())
				player.getInventory().add(stack);
		}
		if (!stack.isEmpty())
		{
			if (Configs.dropBitsInBlockspace)
				spawnStacksInShape(level, pos, shape, stack);
			else
				player.drop(stack, false);
		}
	}

	private static void spawnStacksInShape(Level level, BlockPos pos, Shape shape, ItemStack stack)
	{
		if (!(level instanceof ServerLevel serverLevel) || !serverLevel.getGameRules().get(GameRules.BLOCK_DROPS))
			return;

		Vec3 spawnPoint = shape.getRandomInternalPoint(level, pos);
		ItemEntity itemEntity = new ItemEntity(level, spawnPoint.x, spawnPoint.y - 0.25, spawnPoint.z, stack);
		itemEntity.setDefaultPickUpDelay();
		level.addFreshEntity(itemEntity);
	}

	private static void setAllBits(IBitAccess bitAccess, IBitBrush bit)
	{
		for (int i = 0; i < 16; i++)
			for (int j = 0; j < 16; j++)
				for (int k = 0; k < 16; k++)
					try
					{
						bitAccess.setBitAt(i, j, k, bit);
					}
					catch (SpaceOccupied ignored)
					{
					}
	}

	public static void setHeldDesignStack(Player player, ItemStack stackChiseledBlock)
	{
		ItemStack heldStack = player.getMainHandItem();
		ItemType itemType = ChiselsAndBitsAPIAccess.apiInstance.getItemType(heldStack);
		if (!ItemStackHelper.isDesignItemType(itemType))
			return;

		IBitAccess bitAccess = ChiselsAndBitsAPIAccess.apiInstance.createBitItem(stackChiseledBlock);
		if (bitAccess == null)
			return;

		CompoundTag nbt = ItemStackHelper.getNBTOrNew(heldStack);
		Direction side = Direction.from3DDataValue(nbt.getIntOr(ChiselsAndBitsReferences.NBT_KEY_DESIGN_SIDE, 0));
		ItemStack designStack = bitAccess.getBitsAsItem(side, itemType, false);
		if (designStack.isEmpty())
		{
			String itemPath = itemType == ItemType.POSITIVE_DESIGN ? ChiselsAndBitsReferences.ITEM_PATH_DESIGN_POSITIVE
					: itemType == ItemType.NEGATIVE_DESIGN ? ChiselsAndBitsReferences.ITEM_PATH_DESIGN_NEGATIVE
					: ChiselsAndBitsReferences.ITEM_PATH_DESIGN_MIRROR;
			Item item = BuiltInRegistries.ITEM.getValue(
					Identifier.fromNamespaceAndPath(ChiselsAndBitsReferences.MOD_ID, itemPath));
			designStack = new ItemStack(item);
		}

		if (nbt.contains(ChiselsAndBitsReferences.NBT_KEY_DESIGN_MODE))
		{
			CompoundTag designNbt = ItemStackHelper.getNBTOrNew(designStack);
			designNbt.putString(ChiselsAndBitsReferences.NBT_KEY_DESIGN_MODE,
					nbt.getStringOr(ChiselsAndBitsReferences.NBT_KEY_DESIGN_MODE, ""));
			ItemStackHelper.setNBT(designStack, designNbt);
		}
		player.setItemInHand(InteractionHand.MAIN_HAND, designStack);
	}
}
