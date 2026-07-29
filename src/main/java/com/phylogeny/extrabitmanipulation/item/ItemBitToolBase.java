package com.phylogeny.extrabitmanipulation.item;

import java.util.List;

import mod.chiselsandbits.api.ModKeyBinding;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.config.ConfigBitToolSettingBase;
import com.phylogeny.extrabitmanipulation.config.ConfigProperty;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class ItemBitToolBase extends ItemExtraBitManipulationBase
{
	
	public ItemBitToolBase(String name)
	{
		super(name, ItemsExtraBitManipulation.properties(name).stacksTo(1));
	}
	
	public boolean initialize(ItemStack stack)
	{
		if (ItemStackHelper.getNBT(stack) != null)
			return false;

		ItemStackHelper.setNBT(stack, new CompoundTag());
		return true;
	}
	
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged)
	{
		return slotChanged;
	}
	
	protected void damageTool(ItemStack stack, Player player)
	{
		ConfigProperty config = (ConfigProperty) Configs.itemPropertyMap.get(this);
		if (config != null && config.takesDamage)
		{
			int breakDamage = config.maxDamage == Integer.MAX_VALUE ? Integer.MAX_VALUE : config.maxDamage + 1;
			stack.set(DataComponents.MAX_DAMAGE, Math.max(1, breakDamage));
			int damage = stack.getDamageValue() + 1;
			stack.setDamageValue(damage);
			if (damage > config.maxDamage)
			{
				player.onEquippedItemBroken(stack.getItem(), EquipmentSlot.MAINHAND);
				player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
			}
		}
	}
	
	protected void initInt(CompoundTag nbt, String nbtKey, int initInt)
	{
		if (!nbt.contains(nbtKey))
			nbt.putInt(nbtKey, initInt);
	}
	
	protected void initBoolean(CompoundTag nbt, String nbtKey, boolean initBoolean)
	{
		if (!nbt.contains(nbtKey))
			nbt.putBoolean(nbtKey, initBoolean);
	}
	
	public static String colorSettingText(String text, ConfigBitToolSettingBase setting)
	{
		return (setting.isPerTool() ? ChatFormatting.GREEN : ChatFormatting.BLUE) + text;
	}
	
	public static void addColorInformation(List<String> tooltip, boolean shiftDown)
	{
		if (shiftDown)
		{
			tooltip.add(ChatFormatting.BLUE + "Blue = data stored/accessed per client");
			tooltip.add(ChatFormatting.GREEN + "Green = data stored/accessed per tool");
			tooltip.add("");
		}
	}
	
	public static void addKeyInformation(List<String> tooltip, boolean hasSettings)
	{
		if (hasSettings)
			tooltip.add("Hold SHIFT for settings.");
		
		tooltip.add("Hold CONTROL for controls.");
		tooltip.add(ChatFormatting.AQUA + "Use the Chisels & Bits radial");
		tooltip.add(ChatFormatting.AQUA + "    menu key [" + (ChiselsAndBitsAPIAccess.apiInstance == null ? "null"
				: ChiselsAndBitsAPIAccess.apiInstance.getKeyBinding(ModKeyBinding.MODE_MENU).getTranslatedKeyMessage().getString()) + "] or the");
		tooltip.add(ChatFormatting.AQUA + "    controls listed above");
		tooltip.add(ChatFormatting.AQUA + "    to change tool settings.");
	}
	
	public static void addKeybindReminders(List<String> tooltip, KeyBindingsExtraBitManipulation... keyBinds)
	{
		tooltip.add("");
		tooltip.add(ChatFormatting.DARK_AQUA + ">>Replacable with " + (keyBinds.length > 1 ? "Keybinds" : "a Keybind") + "<<");
	}
	
	public static String getColoredKeyBindText(KeyBindingsExtraBitManipulation keyBind)
	{
		return ChatFormatting.DARK_AQUA + keyBind.getText() + ChatFormatting.GRAY;
	}
	
}
