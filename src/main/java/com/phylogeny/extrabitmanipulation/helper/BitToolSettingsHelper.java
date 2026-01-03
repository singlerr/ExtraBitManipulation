package com.phylogeny.extrabitmanipulation.helper;

import javax.annotation.Nullable;

import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.shape.Shape;
import mod.chiselsandbits.api.IBitBrush;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;

/**
 * BitToolSettingsHelper - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * 도구 설정 관리를 담당하는 Helper 클래스
 */
public class BitToolSettingsHelper {

	// ==================== 기본값 상수 ====================

	// Model Tool
	public static final int DEFAULT_MODEL_AREA_MODE = 0;
	public static final int DEFAULT_MODEL_SNAP_MODE = 0;
	public static final boolean DEFAULT_MODEL_GUI_OPEN = true;

	// Sculpting Tool
	public static final int DEFAULT_SCULPT_MODE = 0;
	public static final int DEFAULT_DIRECTION = 0;
	public static final int DEFAULT_SHAPE_TYPE_CURVED = 0;
	public static final int DEFAULT_SHAPE_TYPE_FLAT = 3;
	public static final boolean DEFAULT_TARGET_BIT_GRID = false;
	public static final int DEFAULT_SEMI_DIAMETER = 8;
	public static final boolean DEFAULT_HOLLOW_SHAPE = false;
	public static final boolean DEFAULT_OPEN_ENDS = false;
	public static final int DEFAULT_WALL_THICKNESS = 1;
	public static final boolean DEFAULT_OFFSET_SHAPE = false;

	// Armor
	public static final int DEFAULT_ARMOR_MODE = 0;
	public static final int DEFAULT_ARMOR_SCALE = 1;
	public static final boolean DEFAULT_ARMOR_TARGET_BITS = false;

	// NBT 키
	public static final String NBT_MODEL_AREA_MODE = "ModelAreaMode";
	public static final String NBT_MODEL_SNAP_MODE = "ModelSnapMode";
	public static final String NBT_MODEL_GUI_OPEN = "ModelGuiOpen";
	public static final String NBT_SCULPT_MODE = "SculptMode";
	public static final String NBT_DIRECTION = "Direction";
	public static final String NBT_SHAPE_TYPE = "ShapeType";
	public static final String NBT_TARGET_BIT_GRID = "TargetBitGrid";
	public static final String NBT_SEMI_DIAMETER = "SemiDiameter";
	public static final String NBT_HOLLOW_SHAPE = "HollowShape";
	public static final String NBT_OPEN_ENDS = "OpenEnds";
	public static final String NBT_WALL_THICKNESS = "WallThickness";
	public static final String NBT_SET_BIT = "SetBit";
	public static final String NBT_OFFSET_SHAPE = "OffsetShape";
	public static final String NBT_ARMOR_MODE = "ArmorMode";
	public static final String NBT_ARMOR_SCALE = "ArmorScale";
	public static final String NBT_ARMOR_TARGET_BITS = "ArmorTargetBits";

	// ==================== Direction 이름 ====================

	public static String[] getDirectionNames() {
		String[] names = new String[6];
		for (Direction dir : Direction.values()) {
			names[dir.get3DDataValue()] = capitalize(dir.getName());
		}
		return names;
	}

	private static String capitalize(String s) {
		return s.substring(0, 1).toUpperCase() + s.substring(1);
	}

	// ==================== Model Tool 설정 ====================

	public static int getModelAreaMode(CompoundTag nbt) {
		return nbt.contains(NBT_MODEL_AREA_MODE) ? nbt.getInt(NBT_MODEL_AREA_MODE) : DEFAULT_MODEL_AREA_MODE;
	}

	public static void setModelAreaMode(Player player, ItemStack stack, int mode) {
		stack.getOrCreateTag().putInt(NBT_MODEL_AREA_MODE, mode);
	}

	public static int getModelSnapMode(CompoundTag nbt) {
		return nbt.contains(NBT_MODEL_SNAP_MODE) ? nbt.getInt(NBT_MODEL_SNAP_MODE) : DEFAULT_MODEL_SNAP_MODE;
	}

	public static void setModelSnapMode(Player player, ItemStack stack, int mode) {
		stack.getOrCreateTag().putInt(NBT_MODEL_SNAP_MODE, mode);
	}

	public static boolean getModelGuiOpen(CompoundTag nbt) {
		return nbt.contains(NBT_MODEL_GUI_OPEN) ? nbt.getBoolean(NBT_MODEL_GUI_OPEN) : DEFAULT_MODEL_GUI_OPEN;
	}

	public static void setModelGuiOpen(Player player, ItemStack stack, boolean isOpen) {
		stack.getOrCreateTag().putBoolean(NBT_MODEL_GUI_OPEN, isOpen);
	}

	// ==================== Sculpting Tool 설정 ====================

	public static int getSculptMode(CompoundTag nbt) {
		return nbt.contains(NBT_SCULPT_MODE) ? nbt.getInt(NBT_SCULPT_MODE) : DEFAULT_SCULPT_MODE;
	}

	public static void setSculptMode(Player player, ItemStack stack, int mode) {
		stack.getOrCreateTag().putInt(NBT_SCULPT_MODE, mode);
	}

	public static int getDirection(CompoundTag nbt) {
		return nbt.contains(NBT_DIRECTION) ? nbt.getInt(NBT_DIRECTION) : DEFAULT_DIRECTION;
	}

	public static void setDirection(Player player, ItemStack stack, int direction) {
		stack.getOrCreateTag().putInt(NBT_DIRECTION, direction);
	}

	public static int getShapeType(CompoundTag nbt, boolean isCurved) {
		int defaultValue = isCurved ? DEFAULT_SHAPE_TYPE_CURVED : DEFAULT_SHAPE_TYPE_FLAT;
		return nbt.contains(NBT_SHAPE_TYPE) ? nbt.getInt(NBT_SHAPE_TYPE) : defaultValue;
	}

	public static void setShapeType(Player player, ItemStack stack, int shapeType) {
		stack.getOrCreateTag().putInt(NBT_SHAPE_TYPE, shapeType);
	}

	public static boolean isBitGridTargeted(CompoundTag nbt) {
		return nbt.contains(NBT_TARGET_BIT_GRID) ? nbt.getBoolean(NBT_TARGET_BIT_GRID) : DEFAULT_TARGET_BIT_GRID;
	}

	public static void setBitGridTargeted(Player player, ItemStack stack, boolean isTargeted) {
		stack.getOrCreateTag().putBoolean(NBT_TARGET_BIT_GRID, isTargeted);
	}

	public static int getSemiDiameter(CompoundTag nbt) {
		return nbt.contains(NBT_SEMI_DIAMETER) ? nbt.getInt(NBT_SEMI_DIAMETER) : DEFAULT_SEMI_DIAMETER;
	}

	public static void setSemiDiameter(Player player, ItemStack stack, int semiDiameter) {
		stack.getOrCreateTag().putInt(NBT_SEMI_DIAMETER, semiDiameter);
	}

	public static boolean isHollowShape(CompoundTag nbt) {
		return nbt.contains(NBT_HOLLOW_SHAPE) ? nbt.getBoolean(NBT_HOLLOW_SHAPE) : DEFAULT_HOLLOW_SHAPE;
	}

	public static void setHollowShape(Player player, ItemStack stack, boolean hollowShape) {
		stack.getOrCreateTag().putBoolean(NBT_HOLLOW_SHAPE, hollowShape);
	}

	public static boolean areEndsOpen(CompoundTag nbt) {
		return nbt.contains(NBT_OPEN_ENDS) ? nbt.getBoolean(NBT_OPEN_ENDS) : DEFAULT_OPEN_ENDS;
	}

	public static void setEndsOpen(Player player, ItemStack stack, boolean openEnds) {
		stack.getOrCreateTag().putBoolean(NBT_OPEN_ENDS, openEnds);
	}

	public static int getWallThickness(CompoundTag nbt) {
		return nbt.contains(NBT_WALL_THICKNESS) ? nbt.getInt(NBT_WALL_THICKNESS) : DEFAULT_WALL_THICKNESS;
	}

	public static void setWallThickness(Player player, ItemStack stack, int wallThickness) {
		stack.getOrCreateTag().putInt(NBT_WALL_THICKNESS, wallThickness);
	}

	public static ItemStack getBitStack(CompoundTag nbt) {
		if (nbt.contains(NBT_SET_BIT)) {
			return ItemStack.of(nbt.getCompound(NBT_SET_BIT));
		}
		return ItemStack.EMPTY;
	}

	public static void setBitStack(Player player, ItemStack stack, @Nullable IBitBrush bit) {
		CompoundTag nbt = stack.getOrCreateTag();
		if (bit != null) {
			CompoundTag bitNbt = new CompoundTag();
			bit.getItemStack(1).save(bitNbt);
			nbt.put(NBT_SET_BIT, bitNbt);
		} else {
			nbt.remove(NBT_SET_BIT);
		}
	}

	public static boolean isShapeOffset(CompoundTag nbt) {
		return nbt.contains(NBT_OFFSET_SHAPE) ? nbt.getBoolean(NBT_OFFSET_SHAPE) : DEFAULT_OFFSET_SHAPE;
	}

	public static void setShapeOffset(Player player, ItemStack stack, boolean offsetShape) {
		stack.getOrCreateTag().putBoolean(NBT_OFFSET_SHAPE, offsetShape);
	}

	// ==================== Armor 설정 ====================

	public static int getArmorMode(CompoundTag nbt) {
		return nbt.contains(NBT_ARMOR_MODE) ? nbt.getInt(NBT_ARMOR_MODE) : DEFAULT_ARMOR_MODE;
	}

	public static void setArmorMode(Player player, ItemStack stack, int mode) {
		stack.getOrCreateTag().putInt(NBT_ARMOR_MODE, mode);
	}

	public static int getArmorScale(CompoundTag nbt) {
		return nbt.contains(NBT_ARMOR_SCALE) ? nbt.getInt(NBT_ARMOR_SCALE) : DEFAULT_ARMOR_SCALE;
	}

	public static void setArmorScale(Player player, ItemStack stack, int scale) {
		stack.getOrCreateTag().putInt(NBT_ARMOR_SCALE, scale);
	}

	public static boolean areArmorBitsTargeted(CompoundTag nbt) {
		return nbt.contains(NBT_ARMOR_TARGET_BITS) ? nbt.getBoolean(NBT_ARMOR_TARGET_BITS) : DEFAULT_ARMOR_TARGET_BITS;
	}

	public static void setArmorBitsTargeted(Player player, ItemStack stack, boolean isTargeted) {
		stack.getOrCreateTag().putBoolean(NBT_ARMOR_TARGET_BITS, isTargeted);
	}

	// ==================== 텍스트 생성 ====================

	public static String getArmorModeText(int mode) {
		String[] titles = { "Place", "Remove", "Collect" };
		return "Mode: " + (mode < titles.length ? titles[mode].toLowerCase() : "unknown");
	}

	public static String getArmorScaleText(int scale) {
		String[] titles = { "1x", "2x", "4x" };
		return "Scale: " + (scale < titles.length ? titles[scale] : "unknown");
	}

	public static String getArmorBitsTargetedText(boolean targetBits) {
		return "Targeting: " + (targetBits ? "bits" : "blocks");
	}

	public static String getModeText(String[] titles, String prefaceText, int mode) {
		return prefaceText + " Mode: " + (mode < titles.length ? titles[mode].toLowerCase() : "unknown");
	}

	public static String getModelAreaModeText(int mode) {
		String[] titles = { "Local", "Global", "Drawn" };
		return getModeText(titles, "Area", mode);
	}

	public static String getModelSnapModeText(int mode) {
		String[] titles = { "Chunk", "Block", "None" };
		return getModeText(titles, "Chunk Snap", mode);
	}

	public static String getModelGuiOpenText(boolean openGui) {
		return "Open GUI Upon Read: " + (openGui ? "true" : "false");
	}

	public static String getSculptModeText(int mode) {
		return getModeText(ItemSculptingTool.MODE_TITLES, "Sculpting", mode);
	}

	public static String getDirectionText(int direction, boolean showRotation) {
		Direction facing = Direction.from3DDataValue(direction % 6);
		String text = "Direction: " + facing.getName().toLowerCase();
		if (showRotation) {
			int rotation = direction / 6;
			if (rotation > 0) {
				text += " (rotation " + (rotation * 90) + "°)";
			}
		}
		return text;
	}

	public static String getShapeTypeText(int shapeType) {
		return "Shape: "
				+ (shapeType < Shape.SHAPE_NAMES.length ? Shape.SHAPE_NAMES[shapeType].toLowerCase() : "unknown");
	}

	public static String getBitGridTargetedText(boolean isTargeted) {
		return "Target Grid Vertices: " + (isTargeted ? "true" : "false");
	}

	public static String getSemiDiameterText(int semiDiameter) {
		return "Semi-Diameter: " + semiDiameter;
	}

	public static String getHollowShapeText(boolean hollowShape) {
		return "Hollow Shape: " + (hollowShape ? "true" : "false");
	}

	public static String getOpenEndsText(boolean openEnds) {
		return "Open Ends: " + (openEnds ? "true" : "false");
	}

	public static String getWallThicknessText(int wallThickness) {
		return "Wall Thickness: " + wallThickness;
	}

	public static String getOffsetShapeText(boolean offsetShape) {
		return "Offset Shape: " + (offsetShape ? "true" : "false");
	}
}