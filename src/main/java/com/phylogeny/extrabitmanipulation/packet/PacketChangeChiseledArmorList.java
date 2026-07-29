package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public abstract class PacketChangeChiseledArmorList extends PacketArmorSlotInt
{
	protected int armorItemIndex;
	protected int selectedEntry;
	protected boolean refreshLists;
	protected CompoundTag nbt;

	protected PacketChangeChiseledArmorList(CompoundTag nbt, ArmorType armorType, int armorSet,
			int partIndex, int armorItemIndex, int selectedEntry, boolean refreshLists)
	{
		super(armorType, armorSet, partIndex);
		this.nbt = nbt.copy();
		this.armorItemIndex = armorItemIndex;
		this.selectedEntry = selectedEntry;
		this.refreshLists = refreshLists;
	}

	protected PacketChangeChiseledArmorList(FriendlyByteBuf buffer)
	{
		super(buffer);
		nbt = buffer.readNbt();
		if (nbt == null)
			nbt = new CompoundTag();
		armorItemIndex = buffer.readInt();
		selectedEntry = buffer.readInt();
		refreshLists = buffer.readBoolean();
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		buffer.writeNbt(nbt);
		buffer.writeInt(armorItemIndex);
		buffer.writeInt(selectedEntry);
		buffer.writeBoolean(refreshLists);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		nbt = buffer.readNbt();
		if (nbt == null)
			nbt = new CompoundTag();
		armorItemIndex = buffer.readInt();
		selectedEntry = buffer.readInt();
		refreshLists = buffer.readBoolean();
	}

	protected final boolean hasValidListTarget()
	{
		return hasValidArmorTarget() && armorType != null
				&& value >= 0 && value < armorType.getMovingpartCount();
	}

	protected final CompoundTag initializeAndGetRoot(ItemStack stack)
	{
		CompoundTag root = ItemStackHelper.getNBTOrNew(stack);
		if (!root.contains(NBTKeys.ARMOR_DATA))
			new DataChiseledArmorPiece(armorType).saveToNBT(root);
		return root;
	}

	protected final CompoundTag getArmorData(CompoundTag root)
	{
		return ItemStackHelper.getArmorData(root);
	}

	protected final void finishChange(Player player, ItemStack stack, CompoundTag root, CompoundTag data)
	{
		root.put(NBTKeys.ARMOR_DATA, data);
		ItemStackHelper.setNBT(stack, root);
		syncEditedStack(player, stack);
	}
}
