package com.phylogeny.extrabitmanipulation.helper;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.item.ItemBitToolBase;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;

import mod.chiselsandbits.api.ItemType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class ItemStackHelper
{
	private ItemStackHelper()
	{
	}

	/** Returns a mutable copy. Call {@link #setNBT(ItemStack, CompoundTag)} after changing it. */
	public static CompoundTag initNBT(ItemStack stack)
	{
		return getNBTOrNew(stack);
	}

	public static void setNBT(ItemStack stack, CompoundTag nbt)
	{
		CustomData.set(DataComponents.CUSTOM_DATA, stack, nbt);
	}

	public static void updateNBT(ItemStack stack, Consumer<CompoundTag> update)
	{
		CustomData.update(DataComponents.CUSTOM_DATA, stack, update);
	}

	public static int getInt(@Nullable CompoundTag nbt, int defaultValue, String key)
	{
		return nbt == null ? defaultValue : nbt.getIntOr(key, defaultValue);
	}

	public static void setInt(Player player, ItemStack stack, int value, String key)
	{
		updateNBT(stack, nbt -> nbt.putInt(key, value));
		sync(player);
	}

	public static boolean getBoolean(@Nullable CompoundTag nbt, boolean defaultValue, String key)
	{
		return nbt == null ? defaultValue : nbt.getBooleanOr(key, defaultValue);
	}

	public static void setBoolean(Player player, ItemStack stack, boolean value, String key)
	{
		updateNBT(stack, nbt -> nbt.putBoolean(key, value));
		sync(player);
	}

	public static ItemStack getStack(@Nullable CompoundTag nbt, String key)
	{
		return nbt == null ? ItemStack.EMPTY : loadStackFromNBT(nbt, key);
	}

	public static void setStack(Player player, ItemStack stack, @Nullable ItemStack stackToSet, String key)
	{
		updateNBT(stack, nbt -> saveStackToNBT(nbt, stackToSet == null ? ItemStack.EMPTY : stackToSet, key));
		sync(player);
	}

	public static void saveStackToNBT(CompoundTag nbt, ItemStack stack, String key)
	{
		Tag encoded = ItemStack.OPTIONAL_CODEC.encodeStart(NbtOps.INSTANCE, stack).getOrThrow();
		nbt.put(key, encoded);
	}

	public static ItemStack loadStackFromNBT(CompoundTag nbt, String key)
	{
		Tag encoded = nbt.get(key);
		return encoded == null ? ItemStack.EMPTY
				: ItemStack.OPTIONAL_CODEC.parse(NbtOps.INSTANCE, encoded).result().orElse(ItemStack.EMPTY);
	}

	public static boolean hasKey(ItemStack stack, String key)
	{
		CompoundTag nbt = getNBT(stack);
		return nbt != null && nbt.contains(key);
	}

	@Nullable
	public static CompoundTag getNBT(ItemStack stack)
	{
		CustomData data = stack.get(DataComponents.CUSTOM_DATA);
		return data == null ? null : data.copyTag();
	}

	public static CompoundTag getNBTOrNew(ItemStack stack)
	{
		CompoundTag nbt = getNBT(stack);
		return nbt == null ? new CompoundTag() : nbt;
	}

	public static boolean isModelingToolStack(ItemStack stack)
	{
		return isModelingToolItem(stack.getItem());
	}

	public static boolean isModelingToolItem(Item item)
	{
		return item instanceof ItemModelingTool;
	}

	public static boolean isSculptingToolStack(ItemStack stack)
	{
		return isSculptingToolItem(stack.getItem());
	}

	public static boolean isSculptingToolItem(Item item)
	{
		return item instanceof ItemSculptingTool;
	}

	public static boolean isBitToolStack(ItemStack stack)
	{
		return isBitToolItem(stack.getItem());
	}

	public static boolean isBitToolItem(Item item)
	{
		return item instanceof ItemBitToolBase;
	}

	public static boolean isBitWrenchStack(ItemStack stack)
	{
		return isBitWrenchItem(stack.getItem());
	}

	public static boolean isBitWrenchItem(Item item)
	{
		return item instanceof ItemBitWrench;
	}

	public static boolean isChiseledArmorStack(ItemStack stack)
	{
		return isChiseledArmorItem(stack.getItem());
	}

	public static boolean isChiseledArmorItem(Item item)
	{
		return item instanceof ItemChiseledArmor;
	}

	public static boolean isDesignStack(ItemStack stack)
	{
		return isDesignItemType(ChiselsAndBitsAPIAccess.apiInstance.getItemType(stack));
	}

	public static boolean isDesignItemType(@Nullable ItemType itemType)
	{
		return itemType == ItemType.MIRROR_DESIGN || itemType == ItemType.NEGATIVE_DESIGN
				|| itemType == ItemType.POSITIVE_DESIGN;
	}

	public static CompoundTag getArmorData(@Nullable CompoundTag armorNbt)
	{
		return armorNbt == null ? new CompoundTag() : armorNbt.getCompoundOrEmpty(NBTKeys.ARMOR_DATA);
	}

	public static ItemStack getChiseledArmorStack(Player player, @Nullable ArmorType armorType, int indexArmorSet)
	{
		if (armorType == null)
			return player.getMainHandItem();
		if (indexArmorSet == 0)
			return armorType.getEquipmentSlot() == null ? ItemStack.EMPTY : player.getItemBySlot(armorType.getEquipmentSlot());

		return ChiseledArmorSlotsHandler.get(player).getItem(armorType.getSlotIndex(indexArmorSet));
	}

	public static boolean isChiseledArmorNotEmpty(ItemStack stack)
	{
		return getArmorData(getNBT(stack)).getBooleanOr(NBTKeys.ARMOR_NOT_EMPTY, false);
	}

	private static void sync(Player player)
	{
		player.containerMenu.broadcastChanges();
	}
}
