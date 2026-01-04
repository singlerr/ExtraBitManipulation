package com.phylogeny.extrabitmanipulation.item;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.shape.Shape;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

/**
 * Sculpting Tool - 조각 도구 (curved/straight, spade/wire)
 * 
 * Fabric 1.20.4 포팅 - ChiselsAndBits API 연동 완료 (Mojang Official Mappings)
 */
public class ItemSculptingTool extends ItemBitToolBase {

	public static final String[] MODE_TITLES = new String[] { "Local", "Global", "Drawn" };
	public static final String[] CURVED_SHAPE_NAMES = new String[] { "Sphere", "Cylinder", "Cone" };
	public static final String[] FLAT_SHAPE_NAMES = new String[] { "Cube", "Triangular Prism", "Square Pyramid" };

	private final boolean curved;
	private final boolean removeBits;

	public ItemSculptingTool(boolean curved, boolean removeBits, Properties properties) {
		super(properties);
		this.curved = curved;
		this.removeBits = removeBits;
	}

	public ItemSculptingTool(boolean curved, boolean removeBits) {
		this(curved, removeBits, new Properties());
	}

	public boolean isCurved() {
		return curved;
	}

	public boolean removeBits() {
		return removeBits;
	}

	/**
	 * 블록 사용 시 (우클릭) - 조각 기능
	 */
	@Override
	public InteractionResult useOn(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		Player player = context.getPlayer();
		Direction side = context.getClickedFace();
		ItemStack stack = context.getItemInHand();
		Vec3 hitPos = context.getClickLocation();

		if (level.isClientSide) {
			return InteractionResult.SUCCESS;
		}

		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.getApiInstance();
		if (api == null) {
			return InteractionResult.FAIL;
		}

		try {
			return sculptBits(api, level, pos, player, side, stack, hitPos);
		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 조각 수행
	 */
	private InteractionResult sculptBits(IChiselAndBitsAPI api, Level level, BlockPos pos,
			Player player, Direction side, ItemStack stack, Vec3 hitPos) {
		try {
			CompoundTag nbt = stack.getOrCreateTag();

			// 설정 읽기
			int semiDiameter = BitToolSettingsHelper.getSemiDiameter(nbt);
			int shapeType = BitToolSettingsHelper.getShapeType(nbt, curved);
			boolean hollowShape = BitToolSettingsHelper.isHollowShape(nbt);

			// 중심점 계산 (클릭 위치 기준)
			float centerX = (float) hitPos.x;
			float centerY = (float) hitPos.y;
			float centerZ = (float) hitPos.z;

			// 비트 브러시 가져오기
			IBitBrush brush = null;
			if (!removeBits) {
				// Spade 모드: 비트 추가 (설정된 비트 사용 또는 기본 돌)
				ItemStack bitStack = BitToolSettingsHelper.getBitStack(nbt);
				if (!bitStack.isEmpty()) {
					brush = api.createBrush(bitStack);
				} else {
					brush = api.createBrushFromState(Blocks.STONE.defaultBlockState());
				}
			}

			// 조각 적용할 블록 범위 계산
			int radius = semiDiameter / 16 + 1;
			int bitsAffected = 0;

			for (int bx = -radius; bx <= radius; bx++) {
				for (int by = -radius; by <= radius; by++) {
					for (int bz = -radius; bz <= radius; bz++) {
						BlockPos currentPos = pos.offset(bx, by, bz);

						// 이 블록 내의 비트 조각
						bitsAffected += sculptBlock(api, level, currentPos,
								centerX, centerY, centerZ, semiDiameter,
								shapeType, hollowShape, brush);
					}
				}
			}

			if (bitsAffected > 0) {
				damageItem(stack, player);
				return InteractionResult.SUCCESS;
			}

			return InteractionResult.PASS;

		} catch (Exception e) {
			return InteractionResult.FAIL;
		}
	}

	/**
	 * 단일 블록 조각
	 */
	private int sculptBlock(IChiselAndBitsAPI api, Level level, BlockPos pos,
			float centerX, float centerY, float centerZ, int semiDiameter,
			int shapeType, boolean hollowShape, IBitBrush brush) {
		try {
			IBitAccess bitAccess = api.getBitAccess(level, pos);
			if (bitAccess == null) {
				return 0;
			}

			int bitsChanged = 0;
			float radius = semiDiameter / 16.0f;
			float innerRadius = hollowShape ? radius - 0.0625f : 0;

			for (int i = 0; i < 16; i++) {
				for (int j = 0; j < 16; j++) {
					for (int k = 0; k < 16; k++) {
						// 비트의 월드 좌표
						float bitX = pos.getX() + (i + 0.5f) / 16.0f;
						float bitY = pos.getY() + (j + 0.5f) / 16.0f;
						float bitZ = pos.getZ() + (k + 0.5f) / 16.0f;

						// 도형 내부인지 확인
						boolean insideShape = isPointInsideShape(
								bitX, bitY, bitZ,
								centerX, centerY, centerZ,
								radius, innerRadius, shapeType);

						if (insideShape) {
							IBitBrush current = bitAccess.getBitAt(i, j, k);

							if (removeBits) {
								// Wire 모드: 비트 제거
								if (current != null && !current.isAir()) {
									bitAccess.setBitAt(i, j, k, null);
									bitsChanged++;
								}
							} else {
								// Spade 모드: 비트 추가
								if (current == null || current.isAir()) {
									bitAccess.setBitAt(i, j, k, brush);
									bitsChanged++;
								}
							}
						}
					}
				}
			}

			if (bitsChanged > 0) {
				bitAccess.commitChanges(true);
			}
			return bitsChanged;

		} catch (Exception e) {
			return 0;
		}
	}

	/**
	 * 도형 내부 판별
	 */
	private boolean isPointInsideShape(float x, float y, float z,
			float cx, float cy, float cz, float radius, float innerRadius, int shapeType) {
		float dx = x - cx;
		float dy = y - cy;
		float dz = z - cz;

		boolean inside = false;

		if (curved) {
			// 곡선 도형
			switch (shapeType) {
				case 0: // Sphere
					float dist = dx * dx + dy * dy + dz * dz;
					inside = dist <= radius * radius && dist >= innerRadius * innerRadius;
					break;
				case 1: // Cylinder (Y축)
					float distXZ = dx * dx + dz * dz;
					inside = distXZ <= radius * radius && distXZ >= innerRadius * innerRadius
							&& Math.abs(dy) <= radius;
					break;
				case 2: // Cone (Y축)
					float coneRadius = radius * (1 - (dy + radius) / (2 * radius));
					float distC = dx * dx + dz * dz;
					inside = distC <= coneRadius * coneRadius && dy >= -radius && dy <= radius;
					break;
			}
		} else {
			// 직선 도형
			switch (shapeType) {
				case 0: // Cube
					inside = Math.abs(dx) <= radius && Math.abs(dy) <= radius && Math.abs(dz) <= radius;
					break;
				case 1: // Triangular Prism (Y축)
					inside = Math.abs(dy) <= radius && dx >= -radius && dx <= radius
							&& Math.abs(dz) <= radius * (1 - Math.abs(dx) / radius);
					break;
				case 2: // Square Pyramid (Y축)
					float scale = 1 - (dy + radius) / (2 * radius);
					inside = dy >= -radius && dy <= radius
							&& Math.abs(dx) <= radius * scale && Math.abs(dz) <= radius * scale;
					break;
			}
		}

		return inside;
	}

	/**
	 * 내구도 바 표시
	 */
	@Override
	public boolean isBarVisible(ItemStack stack) {
		return false;
	}

	/**
	 * 아이템 이름
	 */
	@Override
	public Component getName(ItemStack stack) {
		String type = (curved ? "Curved " : "Straight ") + (removeBits ? "Wire" : "Spade");
		return Component.literal(type);
	}

	/**
	 * 배치 사운드 재생
	 */
	public static void playPlacementSound(Player player, Level level, BlockPos pos, float volume) {
		level.playSound(player, pos, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, volume, 1.0f);
	}

	/**
	 * 툴팁
	 */
	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, Level level, List<Component> tooltip, TooltipFlag flag) {
		String toolType = (curved ? "Curved" : "Straight") + " " + (removeBits ? "Wire" : "Spade");
		tooltip.add(Component.literal(toolType).withStyle(ChatFormatting.YELLOW));

		CompoundTag nbt = stack.getOrCreateTag();
		int shapeType = BitToolSettingsHelper.getShapeType(nbt, curved);
		int semiDiameter = BitToolSettingsHelper.getSemiDiameter(nbt);

		String[] shapeNames = curved ? CURVED_SHAPE_NAMES : FLAT_SHAPE_NAMES;
		if (shapeType < shapeNames.length) {
			tooltip.add(Component.literal("Shape: " + shapeNames[shapeType]).withStyle(ChatFormatting.GRAY));
		}
		tooltip.add(Component.literal("Semi-Diameter: " + semiDiameter + " bits").withStyle(ChatFormatting.GRAY));

		if (removeBits) {
			tooltip.add(Component.literal("Removes bits in shape").withStyle(ChatFormatting.DARK_GRAY));
		} else {
			tooltip.add(Component.literal("Adds bits in shape").withStyle(ChatFormatting.DARK_GRAY));
		}

		addKeyInformation(tooltip, true);
	}
}