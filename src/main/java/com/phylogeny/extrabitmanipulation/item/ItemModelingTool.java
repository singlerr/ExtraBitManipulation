package com.phylogeny.extrabitmanipulation.item;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Modeling Tool - 모델링 도구
 * 
 * Fabric 1.20.4 포팅 - ChiselsAndBits API 연동 완료 (Mojang Official Mappings)
 */
public class ItemModelingTool extends ItemBitToolBase {

	public static final String[] AREA_MODE_TITLES = new String[] { "Local", "Global", "Drawn" };
	public static final String[] SNAP_MODE_TITLES = new String[] { "Chunk", "Block", "None" };

	private static final String NBT_SAVED_BITS = "SavedBits";
	private static final String NBT_HAS_DATA = "HasData";

	public ItemModelingTool(Properties properties) {
		super(properties);
	}

	public ItemModelingTool() {
		super();
	}

	/**
	 * 블록 사용 시 (우클릭) - 복사/붙여넣기
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		Player player = context.getPlayer();
		Direction side = context.getClickedFace();
		ItemStack stack = context.getItemInHand();

		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}

		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.getApiInstance();
		if (api == null) {
			return InteractionResult.FAIL;
		}

		CompoundTag nbt = stack.getOrCreateTag();
		boolean hasData = nbt.getBoolean(NBT_HAS_DATA);

		try {
			if (player.isShiftKeyDown()) {
				// Shift + 우클릭: 비트 복사
				return copyBits(api, level, pos, player, stack);
			} else if (hasData) {
				// 우클릭: 비트 붙여넣기
				return pasteBits(api, level, pos, player, side, stack);
			} else {
				// 데이터 없음 - 복사 안내
				return InteractionResult.PASS;
			}
		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 비트 복사
	 */
	private InteractionResult copyBits(IChiselAndBitsAPI api, Level level, BlockPos pos,
			Player player, ItemStack stack) {
		try {
			IBitAccess bitAccess = api.getBitAccess(level, pos);
			if (bitAccess == null) {
				return InteractionResult.FAIL;
			}

			CompoundTag nbt = stack.getOrCreateTag();

			// 16x16x16 비트를 int 배열로 저장
			int[] bitData = new int[4096];
			int index = 0;

			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						IBitBrush bit = bitAccess.getBitAt(x, y, z);
						bitData[index++] = bit != null ? bit.getStateID() : 0;
					}
				}
			}

			nbt.putIntArray(NBT_SAVED_BITS, bitData);
			nbt.putBoolean(NBT_HAS_DATA, true);

			// 복사 위치 저장
			nbt.putLong("CopiedPos", pos.asLong());

			damageItem(stack, player);
			return InteractionResult.SUCCESS;

		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 비트 붙여넣기
	 */
	private InteractionResult pasteBits(IChiselAndBitsAPI api, Level level, BlockPos pos,
			Player player, Direction side, ItemStack stack) {
		try {
			CompoundTag nbt = stack.getOrCreateTag();

			if (!nbt.contains(NBT_SAVED_BITS)) {
				return InteractionResult.FAIL;
			}

			int[] bitData = nbt.getIntArray(NBT_SAVED_BITS);
			if (bitData.length != 4096) {
				return InteractionResult.FAIL;
			}

			// 붙여넣기 위치 (클릭된 면의 인접 블록)
			BlockPos targetPos = pos.relative(side);

			IBitAccess bitAccess = api.createBitItem(ItemStack.EMPTY);
			if (bitAccess == null) {
				return InteractionResult.FAIL;
			}

			// 비트 데이터 복원
			int index = 0;
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						int stateId = bitData[index++];
						if (stateId != 0) {
							IBitBrush brush = api.createBrushFromState(
									Block.stateById(stateId));
							bitAccess.setBitAt(x, y, z, brush);
						}
					}
				}
			}

			// 월드에 배치
			bitAccess.commitChanges(true);

			damageItem(stack, player);
			return InteractionResult.SUCCESS;

		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 복사된 데이터 지우기
	 */
	public void clearData(ItemStack stack) {
		CompoundTag nbt = stack.getOrCreateTag();
		nbt.remove(NBT_SAVED_BITS);
		nbt.putBoolean(NBT_HAS_DATA, false);
	}

	/**
	 * 데이터 있는지 확인
	 */
	public boolean hasData(ItemStack stack) {
		return stack.getOrCreateTag().getBoolean(NBT_HAS_DATA);
	}

	/**
	 * 아이템 이름
	 */
	@Override
	public Component getName(ItemStack stack) {
		boolean hasData = hasData(stack);
		return Component.literal("Modeling Tool" + (hasData ? " (Data)" : ""));
	}

	/**
	 * 툴팁
	 */
	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		CompoundTag nbt = stack.getOrCreateTag();

		int areaMode = BitToolSettingsHelper.getModelAreaMode(nbt);
		int snapMode = BitToolSettingsHelper.getModelSnapMode(nbt);

		tooltip.add(Component.literal("Area Mode: " + AREA_MODE_TITLES[areaMode]).withStyle(ChatFormatting.GRAY));
		tooltip.add(Component.literal("Snap Mode: " + SNAP_MODE_TITLES[snapMode]).withStyle(ChatFormatting.GRAY));

		if (hasData(stack)) {
			tooltip.add(Component.literal("Has copied bit data").withStyle(ChatFormatting.GREEN));
			tooltip.add(Component.literal("Right-click to paste").withStyle(ChatFormatting.DARK_GRAY));
		} else {
			tooltip.add(Component.literal("No data copied").withStyle(ChatFormatting.YELLOW));
		}

		tooltip.add(Component.literal("Shift+Right-click to copy").withStyle(ChatFormatting.DARK_GRAY));

		addKeyInformation(tooltip, true);
	}

	/**
	 * BitCount - 비트 브러시와 개수 쌍 저장 클래스
	 * 
	 * GUI에서 비트 매핑 정보를 표시할 때 사용됨
	 */
	public static class BitCount {
		private IBitBrush bit;
		private final int count;

		public BitCount(IBitBrush bit, int count) {
			this.bit = bit;
			this.count = count;
		}

		public IBitBrush getBit() {
			return bit;
		}

		public void setBit(IBitBrush bit) {
			this.bit = bit;
		}

		public int getCount() {
			return count;
		}
	}

	/**
	 * Map bits to states for model creation
	 * Returns a list of error states that couldn't be mapped
	 */
	public List<BlockState> mapBitsToStates(IChiselAndBitsAPI api, 
			com.phylogeny.extrabitmanipulation.config.ConfigReplacementBits replacementBitsUnchiselable,
			com.phylogeny.extrabitmanipulation.config.ConfigReplacementBits replacementBitsInsufficient,
			Map<Integer, Integer> inventoryBitCounts,
			Map<BlockState, Integer> stateMap,
			Map<BlockState, ArrayList<BitCount>> stateToBitCountArray,
			Map<BlockState, IBitBrush> stateToBitMapPermanent,
			Map<BlockState, IBitBrush> blockToBitMapPermanent,
			Map<IBitBrush, Integer> bitMap,
			boolean isCreative) {
		
		List<BlockState> errorStates = new ArrayList<>();
		
		for (Map.Entry<BlockState, Integer> entry : stateMap.entrySet()) {
			BlockState state = entry.getKey();
			int count = entry.getValue();
			
			// Try to find a mapping for this state
			IBitBrush bit = null;
			
			// Check permanent state map first
			if (stateToBitMapPermanent.containsKey(state)) {
				bit = stateToBitMapPermanent.get(state);
			} 
			// Then check permanent block map
			else if (blockToBitMapPermanent.containsKey(state.getBlock().defaultBlockState())) {
				bit = blockToBitMapPermanent.get(state.getBlock().defaultBlockState());
			}
			// Try to create bit from state
			else {
				try {
					bit = api.createBrushFromState(state);
				} catch (Exception e) {
					// State cannot be chiseled
				}
			}
			
			// If no bit found, use replacement
			if (bit == null) {
				try {
					bit = api.createBrushFromState(replacementBitsUnchiselable.getDefaultReplacementBit().defaultBlockState());
				} catch (Exception e) {
					errorStates.add(state);
					continue;
				}
			}
			
			// Check inventory for bits (unless creative)
			if (!isCreative) {
				int available = inventoryBitCounts.getOrDefault(bit.getStateID(), 0);
				if (available < count) {
					// Not enough bits - try replacement
					try {
						bit = api.createBrushFromState(replacementBitsInsufficient.getDefaultReplacementBit().defaultBlockState());
					} catch (Exception e) {
						// Use what we have
					}
				}
			}
			
			// Add to bit count array
			ArrayList<BitCount> bitCountArray = stateToBitCountArray.computeIfAbsent(state, k -> new ArrayList<>());
			bitCountArray.add(new BitCount(bit, count));
			
			// Track total bits needed
			bitMap.merge(bit, count, Integer::sum);
		}
		
		return errorStates;
	}

	/**
	 * Create the model from state array and bit count mappings
	 * @return true if model was created successfully
	 */
	public boolean createModel(Level level, Player player, ItemStack stack,
			BlockState[][][] stateArray,
			Map<BlockState, ArrayList<BitCount>> stateToBitCountArray,
			IBitAccess bitAccess) {
		
		if (bitAccess == null) return false;
		
		try {
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						BlockState state = stateArray[x][y][z];
						ArrayList<BitCount> bitCountArray = stateToBitCountArray.get(state);
						
						if (bitCountArray != null && !bitCountArray.isEmpty()) {
							// Use the first bit in the array
							IBitBrush bit = bitCountArray.get(0).getBit();
							if (bit != null) {
								try {
									bitAccess.setBitAt(x, y, z, bit);
								} catch (Exception e) {
									// SpaceOccupied or other error
								}
							}
						}
					}
				}
			}
			return true;
		} catch (Exception e) {
			return false;
		}
	}
}