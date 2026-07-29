package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public abstract class PacketArmorSlotInt extends ModPacket
{
	protected ArmorType armorType;
	protected int armorSet;
	protected int value;

	protected PacketArmorSlotInt(ArmorType armorType, int armorSet, int value)
	{
		this.armorType = armorType;
		this.armorSet = armorSet;
		this.value = value;
	}

	protected PacketArmorSlotInt(FriendlyByteBuf buffer)
	{
		readArmorTarget(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		buffer.writeInt(value);
		buffer.writeInt(armorSet);
		buffer.writeBoolean(armorType != null);
		if (armorType != null)
			buffer.writeEnum(armorType);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		readArmorTarget(buffer);
	}

	protected final boolean hasValidArmorTarget()
	{
		return armorSet >= 0 && armorSet <= ChiseledArmorSlotsHandler.COUNT_SETS
				&& (armorType != null || armorSet == 0);
	}

	protected final ItemStack armorStack(Player player)
	{
		if (!hasValidArmorTarget())
			return ItemStack.EMPTY;
		ItemStack stack = ItemStackHelper.getChiseledArmorStack(player, armorType, armorSet);
		return ItemStackHelper.isChiseledArmorStack(stack) ? stack : ItemStack.EMPTY;
	}

	protected final void syncEditedStack(Player player, ItemStack stack)
	{
		if (armorSet > 0)
			ChiseledArmorSlotsHandler.get(player).setEditedItem(armorType.getSlotIndex(armorSet), stack);
		player.containerMenu.broadcastChanges();
	}

	private void readArmorTarget(FriendlyByteBuf buffer)
	{
		value = buffer.readInt();
		armorSet = buffer.readInt();
		armorType = buffer.readBoolean() ? buffer.readEnum(ArmorType.class) : null;
	}
}
