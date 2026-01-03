package com.phylogeny.extrabitmanipulation.item;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;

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

import java.util.List;

/**
 * Bit Wrench - 비트 회전/미러링/이동/반전 도구
 * 
 * Fabric 1.20.4 포팅 - ChiselsAndBits API 연동 완료 (Mojang Official Mappings)
 */
public class ItemBitWrench extends ItemBitToolBase {

	public static final String[] MODE_TITLES = new String[] { "Rotation", "Mirroring", "Translation", "Inversion" };
	private static final int MODE_COUNT = MODE_TITLES.length;

	// 모드 상수
	public static final int MODE_ROTATION = 0;
	public static final int MODE_MIRRORING = 1;
	public static final int MODE_TRANSLATION = 2;
	public static final int MODE_INVERSION = 3;

	public ItemBitWrench(Properties properties) {
		super(properties);
	}

	public ItemBitWrench() {
		super();
	}

	/**
	 * 모드 순환 (패킷에서 호출)
	 */
	public void cycleModes(ItemStack stack, boolean forward) {
		initialize(stack);
		CompoundTag nbt = stack.getOrCreateTag();
		int mode = nbt.getInt("Mode");
		mode = forward ? (mode + 1) % MODE_COUNT : (mode - 1 + MODE_COUNT) % MODE_COUNT;
		nbt.putInt("Mode", mode);
	}

	/**
	 * 블록 사용 시 (우클릭) - 핵심 기능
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

		// 치즐된 블록인지 확인
		if (!api.isBlockChiseled(level, pos)) {
			return InteractionResult.PASS;
		}

		int mode = getMode(stack);

		try {
			return switch (mode) {
				case MODE_ROTATION -> rotateBits(api, level, pos, player, side, stack);
				case MODE_MIRRORING -> mirrorBits(api, level, pos, player, side, stack);
				case MODE_TRANSLATION -> translateBits(api, level, pos, player, side, stack);
				case MODE_INVERSION -> invertBits(api, level, pos, player, stack);
				default -> InteractionResult.PASS;
			};
		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 비트 회전 - 주어진 방향 축을 기준으로 90도 회전
	 */
	private InteractionResult rotateBits(IChiselAndBitsAPI api, Level level, BlockPos pos,
			Player player, Direction side, ItemStack stack) {
		try {
			IBitAccess bitAccess = api.getBitAccess(level, pos);
			if (bitAccess == null) {
				return InteractionResult.FAIL;
			}

			// 16x16x16 비트 배열 읽기
			IBitBrush[][][] bits = new IBitBrush[16][16][16];
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						bits[x][y][z] = bitAccess.getBitAt(x, y, z);
					}
				}
			}

			// 축에 따라 90도 회전
			IBitBrush[][][] rotated = rotateArray(bits, side.getAxis());

			// 회전된 비트 적용
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						bitAccess.setBitAt(x, y, z, rotated[x][y][z]);
					}
				}
			}

			bitAccess.commitChanges(true);
			damageItem(stack, player);
			return InteractionResult.SUCCESS;

		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 비트 미러링 - 주어진 방향 축을 기준으로 대칭 복사
	 */
	private InteractionResult mirrorBits(IChiselAndBitsAPI api, Level level, BlockPos pos,
			Player player, Direction side, ItemStack stack) {
		try {
			IBitAccess bitAccess = api.getBitAccess(level, pos);
			if (bitAccess == null) {
				return InteractionResult.FAIL;
			}

			// 16x16x16 비트 배열 읽기
			IBitBrush[][][] bits = new IBitBrush[16][16][16];
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						bits[x][y][z] = bitAccess.getBitAt(x, y, z);
					}
				}
			}

			// 축에 따라 미러링
			IBitBrush[][][] mirrored = mirrorArray(bits, side.getAxis());

			// 미러링된 비트 적용
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						bitAccess.setBitAt(x, y, z, mirrored[x][y][z]);
					}
				}
			}

			bitAccess.commitChanges(true);
			damageItem(stack, player);
			return InteractionResult.SUCCESS;

		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 비트 이동 - 주어진 방향으로 1비트 이동
	 */
	private InteractionResult translateBits(IChiselAndBitsAPI api, Level level, BlockPos pos,
			Player player, Direction side, ItemStack stack) {
		try {
			IBitAccess bitAccess = api.getBitAccess(level, pos);
			if (bitAccess == null) {
				return InteractionResult.FAIL;
			}

			// 16x16x16 비트 배열 읽기
			IBitBrush[][][] bits = new IBitBrush[16][16][16];
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						bits[x][y][z] = bitAccess.getBitAt(x, y, z);
					}
				}
			}

			// 방향에 따라 이동
			IBitBrush[][][] translated = translateArray(bits, side);

			// 이동된 비트 적용
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						bitAccess.setBitAt(x, y, z, translated[x][y][z]);
					}
				}
			}

			bitAccess.commitChanges(true);
			damageItem(stack, player);
			return InteractionResult.SUCCESS;

		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 비트 반전 - 공기 ↔ 블록 교환
	 */
	private InteractionResult invertBits(IChiselAndBitsAPI api, Level level, BlockPos pos,
			Player player, ItemStack stack) {
		try {
			IBitAccess bitAccess = api.getBitAccess(level, pos);
			if (bitAccess == null) {
				return InteractionResult.FAIL;
			}

			// 기본 비트 (돌) 가져오기
			IBitBrush defaultBit = api.createBrushFromState(
					net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());

			// 반전 적용
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						IBitBrush current = bitAccess.getBitAt(x, y, z);
						if (current == null || current.isAir()) {
							bitAccess.setBitAt(x, y, z, defaultBit);
						} else {
							bitAccess.setBitAt(x, y, z, null); // 공기로
						}
					}
				}
			}

			bitAccess.commitChanges(true);
			damageItem(stack, player);
			return InteractionResult.SUCCESS;

		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	// ==================== 배열 변환 유틸리티 ====================

	private IBitBrush[][][] rotateArray(IBitBrush[][][] bits, Direction.Axis axis) {
		IBitBrush[][][] result = new IBitBrush[16][16][16];

		for (int x = 0; x < 16; x++) {
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					int newX, newY, newZ;
					switch (axis) {
						case Y -> { // Y축 기준 회전
							newX = 15 - z;
							newY = y;
							newZ = x;
						}
						case X -> { // X축 기준 회전
							newX = x;
							newY = 15 - z;
							newZ = y;
						}
						case Z -> { // Z축 기준 회전
							newX = y;
							newY = 15 - x;
							newZ = z;
						}
						default -> {
							newX = x;
							newY = y;
							newZ = z;
						}
					}
					result[newX][newY][newZ] = bits[x][y][z];
				}
			}
		}
		return result;
	}

	private IBitBrush[][][] mirrorArray(IBitBrush[][][] bits, Direction.Axis axis) {
		IBitBrush[][][] result = new IBitBrush[16][16][16];

		for (int x = 0; x < 16; x++) {
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					int mirrorX = x, mirrorY = y, mirrorZ = z;
					switch (axis) {
						case X -> mirrorX = 15 - x;
						case Y -> mirrorY = 15 - y;
						case Z -> mirrorZ = 15 - z;
					}
					result[x][y][z] = bits[mirrorX][mirrorY][mirrorZ];
				}
			}
		}
		return result;
	}

	private IBitBrush[][][] translateArray(IBitBrush[][][] bits, Direction direction) {
		IBitBrush[][][] result = new IBitBrush[16][16][16];

		// 기본값: null (공기)
		for (int x = 0; x < 16; x++) {
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					int srcX = x - direction.getStepX();
					int srcY = y - direction.getStepY();
					int srcZ = z - direction.getStepZ();

					if (srcX >= 0 && srcX < 16 && srcY >= 0 && srcY < 16 && srcZ >= 0 && srcZ < 16) {
						result[x][y][z] = bits[srcX][srcY][srcZ];
					} else {
						result[x][y][z] = null;
					}
				}
			}
		}
		return result;
	}

	/**
	 * 현재 모드 가져오기
	 */
	public int getMode(ItemStack stack) {
		initialize(stack);
		return stack.getOrCreateTag().getInt("Mode");
	}

	/**
	 * 아이템 이름에 모드 표시
	 */
	@Override
	public Component getName(ItemStack stack) {
		int mode = getMode(stack);
		return Component.literal(super.getName(stack).getString() + " (" + MODE_TITLES[mode] + ")");
	}

	/**
	 * 툴팁
	 */
	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		int mode = getMode(stack);
		tooltip.add(Component.literal("Mode: " + MODE_TITLES[mode]).withStyle(ChatFormatting.GRAY));

		String description = switch (mode) {
			case MODE_ROTATION -> "Rotates bits 90° on clicked axis";
			case MODE_MIRRORING -> "Mirrors bits across clicked axis";
			case MODE_TRANSLATION -> "Shifts bits 1 pixel in clicked direction";
			case MODE_INVERSION -> "Swaps air and solid bits";
			default -> "";
		};
		tooltip.add(Component.literal(description).withStyle(ChatFormatting.DARK_GRAY));

		tooltip.add(Component.literal("Right-click chiseled blocks to use").withStyle(ChatFormatting.GRAY));
		addKeyInformation(tooltip, true);
	}
}