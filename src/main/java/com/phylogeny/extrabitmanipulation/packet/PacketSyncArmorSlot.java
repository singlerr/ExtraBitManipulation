package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import java.util.UUID;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;

public final class PacketSyncArmorSlot extends ModPacket
{
	public static final CustomPacketPayload.Type<PacketSyncArmorSlot> TYPE = type("sync_armor_slot");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketSyncArmorSlot> STREAM_CODEC =
			CustomPacketPayload.codec(PacketSyncArmorSlot::write, PacketSyncArmorSlot::new);

	UUID playerId;
	ItemStack stack;
	int index;

	public PacketSyncArmorSlot(UUID playerId, ItemStack stack, int index)
	{
		this.playerId = playerId;
		this.stack = stack.copy();
		this.index = index;
	}

	private PacketSyncArmorSlot(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		buffer.writeUUID(playerId);
		ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf)buffer, stack);
		buffer.writeInt(index);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		playerId = buffer.readUUID();
		stack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf)buffer);
		index = buffer.readInt();
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

}
