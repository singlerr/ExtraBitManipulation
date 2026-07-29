package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.armor.ArmorItem;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerInventory;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class PacketChangeArmorItemList extends PacketChangeChiseledArmorList
{
	public static final CustomPacketPayload.Type<PacketChangeArmorItemList> TYPE = type("change_armor_item_list");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketChangeArmorItemList> STREAM_CODEC =
			CustomPacketPayload.codec(PacketChangeArmorItemList::write, PacketChangeArmorItemList::new);
	private static final int MAX_ARMOR_ITEMS_PER_PART = 256;

	private ItemStack stack;
	ListOperation listOperation;

	public PacketChangeArmorItemList(ArmorType armorType, int armorSet, int partIndex, int armorItemIndex,
			int selectedEntry, ListOperation listOperation, ItemStack stack, CompoundTag glOperationsNbt,
			boolean refreshLists)
	{
		super(glOperationsNbt, armorType, armorSet, partIndex, armorItemIndex, selectedEntry, refreshLists);
		this.listOperation = listOperation;
		this.stack = stack.copy();
	}

	private PacketChangeArmorItemList(FriendlyByteBuf buffer)
	{
		super(buffer);
		listOperation = buffer.readEnum(ListOperation.class);
		stack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		buffer.writeEnum(listOperation);
		ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buffer, stack);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		listOperation = buffer.readEnum(ListOperation.class);
		stack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		if (!(player.containerMenu instanceof ContainerPlayerInventory) || !apply(player))
			return;
		PacketRegistration.sendToPlayer(this, player);
	}

	boolean apply(Player player)
	{
		if (!hasValidListTarget() || listOperation == null)
			return false;
		ItemStack armorStack = armorStack(player);
		if (armorStack.isEmpty())
			return false;

		CompoundTag root = initializeAndGetRoot(armorStack);
		CompoundTag data = getArmorData(root);
		ListTag movingParts = data.getListOrEmpty(NBTKeys.ARMOR_PART_DATA);
		if (value >= movingParts.size())
			return false;
		ListTag itemList = movingParts.getListOrEmpty(value);

		boolean add = listOperation == ListOperation.ADD;
		int removedOperationList = -1;
		switch (listOperation)
		{
			case ADD ->
			{
				if (itemList.size() >= MAX_ARMOR_ITEMS_PER_PART)
					return false;
				CompoundTag armorItemNbt = new CompoundTag();
				new ArmorItem(stack).saveToNBT(armorItemNbt);
				if (nbt.contains(NBTKeys.ARMOR_GL_OPERATIONS))
					armorItemNbt.put(NBTKeys.ARMOR_GL_OPERATIONS,
							nbt.getListOrEmpty(NBTKeys.ARMOR_GL_OPERATIONS).copy());
				itemList.add(armorItemNbt);
			}
			case MODIFY ->
			{
				if (armorItemIndex < 0 || armorItemIndex >= itemList.size())
					return false;
				CompoundTag armorItemNbt = itemList.getCompoundOrEmpty(armorItemIndex);
				ItemStackHelper.saveStackToNBT(armorItemNbt, stack, NBTKeys.ARMOR_ITEM);
				itemList.set(armorItemIndex, armorItemNbt);
			}
			case REMOVE ->
			{
				if (armorItemIndex < 0 || armorItemIndex >= itemList.size())
					return false;
				itemList.remove(armorItemIndex);
				removedOperationList = armorItemIndex;
			}
		}

		movingParts.set(value, itemList);
		DataChiseledArmorPiece.setPartData(data, movingParts);
		finishChange(player, armorStack, root, data);
		return true;
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	public enum ListOperation
	{
		ADD,
		REMOVE,
		MODIFY
	}
}
