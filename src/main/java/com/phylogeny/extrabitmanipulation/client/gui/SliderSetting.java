package com.phylogeny.extrabitmanipulation.client.gui;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public abstract class SliderSetting
{
	int getMaxValue()
	{
		return 0;
	}

	int getValue()
	{
		return 0;
	}

	final void set(int value)
	{
		Player player = Minecraft.getInstance().player;
		int clamped = Math.clamp(value, 0, Math.max(0, getMaxValue()));
		if (player != null)
			setValue(player, clamped);
	}

	protected abstract void setValue(Player player, int value);

	protected final CompoundTag getHeldStackNBT()
	{
		Player player = Minecraft.getInstance().player;
		ItemStack stack = player == null ? ItemStack.EMPTY : player.getMainHandItem();
		return ItemStackHelper.getNBTOrNew(stack);
	}

	public static final class SemiDiameter extends SliderSetting
	{
		@Override
		int getMaxValue()
		{
			return Configs.maxSemiDiameter;
		}

		@Override
		int getValue()
		{
			return BitToolSettingsHelper.getSemiDiameter(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setSemiDiameter(player, player.getMainHandItem(), value, Configs.sculptSemiDiameter);
		}
	}

	public static final class WallThickness extends SliderSetting
	{
		@Override
		int getMaxValue()
		{
			return Configs.maxWallThickness;
		}

		@Override
		int getValue()
		{
			return BitToolSettingsHelper.getWallThickness(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setWallThickness(player, player.getMainHandItem(), value, Configs.sculptWallThickness);
		}
	}
}
