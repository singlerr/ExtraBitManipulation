package com.phylogeny.extrabitmanipulation.helper;

import java.util.*;
import org.jetbrains.annotations.Nullable;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.shape.Shape;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.ItemType;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;

/**
 * BitInventoryHelper - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * 플레이어 인벤토리의 비트 관리를 담당하는 Helper 클래스
 */
public class BitInventoryHelper {

	/**
	 * 인벤토리의 비트 수 계산
	 */
	public static Map<Integer, Integer> getInventoryBitCounts(IChiselAndBitsAPI api, Player player) {
		Map<Integer, Integer> bitCounts = new HashMap<>();
		Inventory inventory = player.getInventory();

		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			Set<ItemStack> stacks;

			if (isBitStack(api, stack)) {
				stacks = Collections.singleton(stack);
			} else {
				// Note: Bit Bag support depends on Chisels and Bits API exposing bag inventory access
				// The C&B API does not currently provide a method to iterate bit bag contents
				continue;
			}

			for (ItemStack stackBitType : stacks) {
				try {
					IBitBrush brush = api.createBrush(stackBitType);
					if (brush != null) {
						int bitStateID = brush.getStateID();
						if (!bitCounts.containsKey(bitStateID)) {
							bitCounts.put(bitStateID, countInventoryBits(api, player, stackBitType));
						}
					}
				} catch (Exception e) {
					// InvalidBitItem
				}
			}
		}

		return getSortedLinkedHashMap(bitCounts, new Comparator<Object>() {
			@Override
			@SuppressWarnings("unchecked")
			public int compare(Object object1, Object object2) {
				return ((Comparable<Integer>) ((Map.Entry<Integer, Integer>) object2).getValue())
						.compareTo(((Map.Entry<Integer, Integer>) object1).getValue());
			}
		});
	}

	/**
	 * Map을 정렬된 LinkedHashMap으로 변환
	 */
	@SuppressWarnings({ "rawtypes", "unchecked" })
	public static LinkedHashMap getSortedLinkedHashMap(Map bitCounts, Comparator<Object> comparator) {
		List<Map.Entry> bitCountsList = new LinkedList(bitCounts.entrySet());
		Collections.sort(bitCountsList, comparator);
		LinkedHashMap bitCountsSorted = new LinkedHashMap();
		for (Map.Entry entry : bitCountsList) {
			bitCountsSorted.put(entry.getKey(), entry.getValue());
		}
		return bitCountsSorted;
	}

	/**
	 * 특정 비트 타입의 인벤토리 내 개수 계산
	 */
	public static int countInventoryBits(IChiselAndBitsAPI api, Player player, ItemStack stackBitType) {
		int count = 0;
		Inventory inventory = player.getInventory();

		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty()) {
				continue;
			}

			count += getBitCountFromStack(api, stackBitType, stack);
			// Note: Bit Bag support would require C&B API to expose bag contents
		}
		return count;
	}

	/**
	 * 특정 블록의 인벤토리 내 개수 계산
	 */
	public static int countInventoryBlocks(Player player, Block block) {
		int count = 0;
		Inventory inventory = player.getInventory();

		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (!stack.isEmpty() && stack.getItem() instanceof BlockItem) {
				Block stackBlock = ((BlockItem) stack.getItem()).getBlock();
				if (stackBlock == block) {
					count += stack.getCount();
				}
			}
		}
		return count;
	}

	/**
	 * 스택에서 비트 개수 가져오기
	 */
	private static int getBitCountFromStack(IChiselAndBitsAPI api, ItemStack stackBitType, ItemStack stack) {
		return areBitStacksEqual(api, stackBitType, stack) ? stack.getCount() : 0;
	}

	/**
	 * 두 비트 스택이 같은지 확인
	 */
	private static boolean areBitStacksEqual(IChiselAndBitsAPI api, ItemStack stackBitType,
			ItemStack putativeBitStack) {
		return isBitStack(api, putativeBitStack) && ItemStack.matches(putativeBitStack, stackBitType);
	}

	/**
	 * 비트 스택인지 확인
	 */
	public static boolean isBitStack(IChiselAndBitsAPI api, ItemStack putativeBitStack) {
		return !putativeBitStack.isEmpty() && api.getItemType(putativeBitStack) == ItemType.CHISELED_BIT;
	}

	/**
	 * 블록에서 비트 제거
	 */
	public static void removeBitsFromBlocks(IChiselAndBitsAPI api, Player player, ItemStack bitStack, Block block,
			int quota) {
		if (quota <= 0) {
			return;
		}

		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (stack.isEmpty() || !(stack.getItem() instanceof BlockItem)) {
				continue;
			}

			Block block2 = ((BlockItem) stack.getItem()).getBlock();
			if (block2 != block) {
				continue;
			}

			int count = stack.getCount();
			for (int j = 0; j < count; j++) {
				if (quota >= 4096) {
					quota -= 4096;
					stack.shrink(1);
				} else {
					stack.shrink(1);
					break;
				}
				if (quota <= 0)
					break;
			}

			if (quota > 0 && quota < 4096) {
				Vec3 spawnPos = new Vec3(player.getX(), player.getY(), player.getZ());
				quota = 4096 - quota;
				int stackCount = (int) Math.ceil(quota / 64.0);
				for (int j = 0; j < stackCount; j++) {
					ItemStack stack2 = bitStack.copy();
					stack2.setCount(Math.min(64, quota));
					quota -= stack2.getCount();
					api.giveBitToPlayer(player, stack2, spawnPos);
				}
			}
			if (quota <= 0)
				break;
		}
	}

	/**
	 * 비트를 인벤토리에서 추가/제거
	 */
	public static int removeOrAddInventoryBits(IChiselAndBitsAPI api, Player player, ItemStack stackBitType,
			int quota, boolean addBits) {
		if (quota <= 0) {
			return quota;
		}

		Inventory inventory = player.getInventory();
		for (int i = 0; i < inventory.getContainerSize(); i++) {
			ItemStack stack = inventory.getItem(i);
			if (!addBits) {
				quota = removeBitsFromStack(api, stackBitType, quota, inventory, i, stack);
			}

			// Note: Bit Bag support would require C&B API to expose bag modification methods

			if (quota <= 0)
				break;
		}
		return quota;
	}

	/**
	 * 스택에서 비트 제거
	 */
	private static int removeBitsFromStack(IChiselAndBitsAPI api, ItemStack setBitStack,
			int quota, @Nullable Inventory inventory, int index, ItemStack stack) {
		if (areBitStacksEqual(api, setBitStack, stack)) {
			int size = stack.getCount();
			if (size > quota) {
				stack.shrink(quota);
				quota = 0;
			} else {
				if (inventory != null) {
					inventory.setItem(index, ItemStack.EMPTY);
				}
				quota -= size;
			}
		}
		return quota;
	}

	/**
	 * 비트를 플레이어에게 주거나 드랍
	 */
	public static void giveOrDropStacks(Player player, Level level, BlockPos pos, Shape shape,
			IChiselAndBitsAPI api, Map<BlockState, Integer> bitTypes) {
		if (bitTypes != null) {
			Set<BlockState> keySet = bitTypes.keySet();
			for (BlockState state : keySet) {
				ItemStack stackBitType;
				IBitBrush bitType;
				try {
					stackBitType = api.getBitItem(state);
					if (stackBitType.isEmpty()) {
						continue;
					}
					bitType = api.createBrush(stackBitType);
				} catch (Exception e) {
					continue;
				}

				int totalBits = bitTypes.get(state);

				boolean dropBitsAsFullChiseledBlocks = Configs.dropBitsAsFullChiseledBlocks();

				if (dropBitsAsFullChiseledBlocks && totalBits >= 4096) {
					IBitAccess bitAccess = api.createBitItem(ItemStack.EMPTY);
					setAllBits(bitAccess, bitType);
					int blockCount = totalBits / 4096;
					totalBits -= blockCount * 4096;
					while (blockCount > 0) {
						int stackSize = blockCount > 64 ? 64 : blockCount;
						ItemStack stack2 = bitAccess.getBitsAsItem(null, ItemType.CHISELED_BLOCK, false);
						if (!stack2.isEmpty()) {
							stack2.setCount(stackSize);
							givePlayerStackOrDropOnGround(player, level, api, pos, shape, stack2);
						}
						blockCount -= stackSize;
					}
				}

				while (totalBits > 0) {
					int quotaVal = totalBits > 64 ? 64 : totalBits;
					ItemStack bitStack2 = bitType.getItemStack(quotaVal);
					givePlayerStackOrDropOnGround(player, level, api, pos, shape, bitStack2);
					totalBits -= quotaVal;
				}
			}
			bitTypes.clear();
		}
	}

	/**
	 * 플레이어에게 스택 주거나 땅에 드랍
	 */
	private static void givePlayerStackOrDropOnGround(Player player, Level level, IChiselAndBitsAPI api,
			BlockPos pos, Shape shape, ItemStack stack) {
		boolean placeBitsInInventory = Configs.placeBitsInInventory();
		boolean dropBitsInBlockspace = Configs.dropBitsInBlockspace();

		if (placeBitsInInventory) {
			removeOrAddInventoryBits(api, player, stack, stack.getCount(), true);
			if (stack.getCount() > 0) {
				player.getInventory().add(stack);
			}
		}
		if (stack.getCount() > 0) {
			if (dropBitsInBlockspace) {
				spawnStacksInShape(level, pos, shape, stack);
			} else {
				player.drop(stack, false, false);
			}
		}
	}

	/**
	 * Shape 내에 스택 스폰
	 */
	private static void spawnStacksInShape(Level level, BlockPos pos, Shape shape, ItemStack stack) {
		if (!level.isClientSide
				&& level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) {
			Vec3 spawnPoint = shape.getRandomInternalPoint(level, pos);
			ItemEntity entityItem = new ItemEntity(level, spawnPoint.x, spawnPoint.y - 0.25, spawnPoint.z, stack);
			entityItem.setDefaultPickUpDelay();
			level.addFreshEntity(entityItem);
		}
	}

	/**
	 * 모든 비트 설정
	 */
	private static void setAllBits(IBitAccess bitAccess, IBitBrush bit) {
		for (int i = 0; i < 16; i++) {
			for (int j = 0; j < 16; j++) {
				for (int k = 0; k < 16; k++) {
					try {
						bitAccess.setBitAt(i, j, k, bit);
					} catch (Exception e) {
						// SpaceOccupied
					}
				}
			}
		}
	}
}