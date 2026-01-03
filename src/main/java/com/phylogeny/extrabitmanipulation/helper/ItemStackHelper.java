package com.phylogeny.extrabitmanipulation.helper;

import javax.annotation.Nullable;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.item.ItemBitToolBase;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import mod.chiselsandbits.api.ItemType;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

/**
 * ItemStackHelper - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * NBT 관리 및 아이템 타입 확인을 담당하는 Helper 클래스
 */
public class ItemStackHelper {

	// ==================== NBT 관리 ====================

	public static CompoundTag initNBT(ItemStack stack) {
		return stack.getOrCreateTag();
	}

	public static int getInt(@Nullable CompoundTag nbt, int defaultValue, String key) {
		if (nbt != null && nbt.contains(key)) {
			return nbt.getInt(key);
		}
		return defaultValue;
	}

	public static void setInt(Player player, ItemStack stack, int value, String key) {
		CompoundTag nbt = initNBT(stack);
		nbt.putInt(key, value);
	}

	public static boolean getBoolean(@Nullable CompoundTag nbt, boolean defaultValue, String key) {
		if (nbt != null && nbt.contains(key)) {
			return nbt.getBoolean(key);
		}
		return defaultValue;
	}

	public static void setBoolean(Player player, ItemStack stack, boolean value, String key) {
		CompoundTag nbt = initNBT(stack);
		nbt.putBoolean(key, value);
	}

	public static ItemStack getStack(@Nullable CompoundTag nbt, String key) {
		return nbt != null ? loadStackFromNBT(nbt, key) : ItemStack.EMPTY;
	}

	public static void setStack(Player player, ItemStack stack, @Nullable ItemStack stackToSet, String key) {
		CompoundTag nbt = initNBT(stack);
		if (stackToSet != null && !stackToSet.isEmpty()) {
			saveStackToNBT(nbt, stackToSet, key);
		} else {
			nbt.remove(key);
		}
	}

	public static void saveStackToNBT(CompoundTag nbt, ItemStack stack, String key) {
		CompoundTag stackNbt = new CompoundTag();
		stack.save(stackNbt);
		nbt.put(key, stackNbt);
	}

	public static ItemStack loadStackFromNBT(CompoundTag nbt, String key) {
		if (nbt.contains(key)) {
			return ItemStack.of(nbt.getCompound(key));
		}
		return ItemStack.EMPTY;
	}

	public static boolean hasKey(ItemStack stack, String key) {
		return stack.hasTag() && stack.getTag().contains(key);
	}

	@Nullable
	public static CompoundTag getNBT(ItemStack stack) {
		return stack.getTag();
	}

	public static CompoundTag getNBTOrNew(ItemStack stack) {
		return stack.hasTag() ? stack.getTag() : new CompoundTag();
	}

	// ==================== 아이템 타입 확인 ====================

	public static boolean isModelingToolStack(ItemStack stack) {
		return isModelingToolItem(stack.getItem());
	}

	public static boolean isModelingToolItem(Item item) {
		return item instanceof ItemModelingTool;
	}

	public static boolean isSculptingToolStack(ItemStack stack) {
		return isSculptingToolItem(stack.getItem());
	}

	public static boolean isSculptingToolItem(Item item) {
		return item instanceof ItemSculptingTool;
	}

	public static boolean isBitToolStack(ItemStack stack) {
		return isBitToolItem(stack.getItem());
	}

	public static boolean isBitToolItem(Item item) {
		return item instanceof ItemBitToolBase;
	}

	public static boolean isBitWrenchStack(ItemStack stack) {
		return isBitWrenchItem(stack.getItem());
	}

	public static boolean isBitWrenchItem(Item item) {
		return item instanceof ItemBitWrench;
	}

	// TODO: ItemChiseledArmor 포팅 후 추가
	public static boolean isChiseledArmorStack(ItemStack stack) {
		return false;
	}

	public static boolean isChiseledArmorItem(Item item) {
		return false;
	}

	public static boolean isDesignStack(ItemStack stack) {
		return isDesignItemType(ChiselsAndBitsAPIAccess.getApiInstance().getItemType(stack));
	}

	public static boolean isDesignItemType(ItemType itemType) {
		return itemType == ItemType.MIRROR_DESIGN ||
				itemType == ItemType.NEGATIVE_DESIGN ||
				itemType == ItemType.POSITIVE_DESIGN;
	}

	// ==================== Armor 데이터 ====================

	public static CompoundTag getArmorData(CompoundTag armorNbt) {
		return armorNbt.getCompound("ArmorData");
	}

	public static boolean isChiseledArmorNotEmpty(ItemStack stack) {
		return getArmorData(getNBTOrNew(stack)).getBoolean("ArmorNotEmpty");
	}
}