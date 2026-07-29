package com.phylogeny.extrabitmanipulation.client.gui;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.packet.PacketSetWrechMode;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public abstract class ButtonsSetting
{
	int getValue()
	{
		return 0;
	}

	final void select(int index)
	{
		Player player = Minecraft.getInstance().player;
		if (player != null)
			setValue(player, toStoredValue(index));
	}

	int toStoredValue(int index)
	{
		return index;
	}

	protected abstract void setValue(Player player, int value);

	protected final CompoundTag getHeldStackNBT()
	{
		return ItemStackHelper.getNBTOrNew(getHeldStack());
	}

	private static ItemStack getHeldStack()
	{
		Player player = Minecraft.getInstance().player;
		return player == null ? ItemStack.EMPTY : player.getMainHandItem();
	}

	private static ItemSculptingTool getSculptingTool()
	{
		return getHeldStack().getItem() instanceof ItemSculptingTool tool ? tool : null;
	}

	private static ItemChiseledArmor getChiseledArmor()
	{
		return getHeldStack().getItem() instanceof ItemChiseledArmor armor ? armor : null;
	}

	public static final class WrenchMode extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return getHeldStackNBT().getIntOr(NBTKeys.WRENCH_MODE, 0);
		}

		@Override
		protected void setValue(Player player, int value)
		{
			PacketRegistration.sendToServer(new PacketSetWrechMode(value));
		}
	}

	public static final class ModelAreaMode extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.getModelAreaMode(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setModelAreaMode(player, player.getMainHandItem(), value, Configs.modelAreaMode);
		}
	}

	public static final class ModelSnapMode extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.getModelSnapMode(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setModelSnapMode(player, player.getMainHandItem(), value, Configs.modelSnapMode);
		}
	}

	public static final class ModelGuiOpen extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.getModelGuiOpen(getHeldStackNBT()) ? 0 : 1;
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setModelGuiOpen(player, player.getMainHandItem(), value == 0, Configs.modelGuiOpen);
		}
	}

	public static final class SculptMode extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.getSculptMode(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setSculptMode(player, player.getMainHandItem(), value, Configs.sculptMode);
		}
	}

	public static final class Direction extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return Math.floorMod(BitToolSettingsHelper.getDirection(getHeldStackNBT()), 6);
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setDirection(player, player.getMainHandItem(), Math.floorMod(value, 6), Configs.sculptDirection);
		}
	}

	public static final class ShapeType extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			ItemSculptingTool tool = getSculptingTool();
			return tool == null ? 0 : ShapeTypeIndex.toUi(tool.isCurved(),
					BitToolSettingsHelper.getShapeType(getHeldStackNBT(), tool.isCurved()));
		}

		@Override
		int toStoredValue(int index)
		{
			ItemSculptingTool tool = getSculptingTool();
			return tool == null ? index : ShapeTypeIndex.toStored(tool.isCurved(), index);
		}

		@Override
		protected void setValue(Player player, int value)
		{
			ItemSculptingTool tool = getSculptingTool();
			if (tool != null)
				BitToolSettingsHelper.setShapeType(player, player.getMainHandItem(), tool.isCurved(), value,
						tool.isCurved() ? Configs.sculptShapeTypeCurved : Configs.sculptShapeTypeFlat);
		}
	}

	public static final class BitGridTargeted extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.isBitGridTargeted(getHeldStackNBT()) ? 1 : 0;
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setBitGridTargeted(player, player.getMainHandItem(), value == 1,
					Configs.sculptTargetBitGridVertexes);
		}
	}

	public static final class HollowShape extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			ItemSculptingTool tool = getSculptingTool();
			return tool == null || BitToolSettingsHelper.isHollowShape(getHeldStackNBT(), tool.removeBits()) ? 0 : 1;
		}

		@Override
		protected void setValue(Player player, int value)
		{
			ItemSculptingTool tool = getSculptingTool();
			if (tool != null)
				BitToolSettingsHelper.setHollowShape(player, player.getMainHandItem(), tool.removeBits(), value == 0,
						tool.removeBits() ? Configs.sculptHollowShapeWire : Configs.sculptHollowShapeSpade);
		}
	}

	public static final class OpenEnds extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.areEndsOpen(getHeldStackNBT()) ? 0 : 1;
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setEndsOpen(player, player.getMainHandItem(), value == 0, Configs.sculptOpenEnds);
		}
	}

	public static final class OffsetShape extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.isShapeOffset(getHeldStackNBT()) ? 0 : 1;
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setShapeOffset(player, player.getMainHandItem(), value == 0, Configs.sculptOffsetShape);
		}
	}

	public static final class ArmorMode extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.getArmorMode(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setArmorMode(player, player.getMainHandItem(), value, Configs.armorMode);
		}
	}

	public static final class ArmorScale extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.getArmorScale(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setArmorScale(player, player.getMainHandItem(), value, Configs.armorScale);
		}
	}

	public static final class ArmorMovingPart extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			ItemChiseledArmor armor = getChiseledArmor();
			return armor == null ? 0 : BitToolSettingsHelper.getArmorMovingPart(getHeldStackNBT(), armor).getPartIndex();
		}

		@Override
		protected void setValue(Player player, int value)
		{
			ItemChiseledArmor armor = getChiseledArmor();
			if (armor != null)
				BitToolSettingsHelper.setArmorMovingPart(player, player.getMainHandItem(), armor, value);
		}
	}

	public static final class ArmorGridTarget extends ButtonsSetting
	{
		@Override
		int getValue()
		{
			return BitToolSettingsHelper.areArmorBitsTargeted(getHeldStackNBT()) ? 1 : 0;
		}

		@Override
		protected void setValue(Player player, int value)
		{
			BitToolSettingsHelper.setArmorBitsTargeted(player, player.getMainHandItem(), value == 1, Configs.armorTargetBits);
		}
	}
}
