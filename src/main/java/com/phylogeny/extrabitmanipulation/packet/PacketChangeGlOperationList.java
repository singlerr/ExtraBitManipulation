package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.container.ContainerPlayerInventory;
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

public final class PacketChangeGlOperationList extends PacketChangeChiseledArmorList
{
	public static final CustomPacketPayload.Type<PacketChangeGlOperationList> TYPE = type("change_gl_operation_list");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketChangeGlOperationList> STREAM_CODEC =
			CustomPacketPayload.codec(PacketChangeGlOperationList::write, PacketChangeGlOperationList::new);
	private static final int MAX_OPERATIONS = 256;

	private String nbtKey;

	public PacketChangeGlOperationList(CompoundTag nbt, String nbtKey, ArmorType armorType,
			int armorSet, int partIndex, int armorItemIndex, int selectedEntry, boolean refreshLists)
	{
		super(nbt, armorType, armorSet, partIndex, armorItemIndex, selectedEntry, refreshLists);
		this.nbtKey = nbtKey;
	}

	private PacketChangeGlOperationList(FriendlyByteBuf buffer)
	{
		super(buffer);
		nbtKey = buffer.readUtf(128);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		buffer.writeUtf(nbtKey, 128);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		nbtKey = buffer.readUtf(128);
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
		if (!hasValidListTarget() || !isAllowedKey(nbtKey))
			return false;
		ListTag operations = nbt.getListOrEmpty(nbtKey);
		if (operations.size() > MAX_OPERATIONS)
			return false;

		ItemStack armorStack = armorStack(player);
		if (armorStack.isEmpty())
			return false;
		CompoundTag root = initializeAndGetRoot(armorStack);
		CompoundTag data = getArmorData(root);

		if (NBTKeys.ARMOR_GL_OPERATIONS.equals(nbtKey))
		{
			ListTag movingParts = data.getListOrEmpty(NBTKeys.ARMOR_PART_DATA);
			if (value >= movingParts.size())
				return false;
			ListTag itemList = movingParts.getListOrEmpty(value);
			if (armorItemIndex < 0 || armorItemIndex >= itemList.size())
				return false;
			CompoundTag armorItemNbt = itemList.getCompoundOrEmpty(armorItemIndex);
			armorItemNbt.put(nbtKey, operations.copy());
			itemList.set(armorItemIndex, armorItemNbt);
			movingParts.set(value, itemList);
			data.put(NBTKeys.ARMOR_PART_DATA, movingParts);
		}
		else
		{
			data.put(nbtKey, operations.copy());
		}

		finishChange(player, armorStack, root, data);
		return true;
	}

	private static boolean isAllowedKey(String key)
	{
		return NBTKeys.ARMOR_GL_OPERATIONS.equals(key)
				|| NBTKeys.ARMOR_GL_OPERATIONS_PRE.equals(key)
				|| NBTKeys.ARMOR_GL_OPERATIONS_POST.equals(key);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
