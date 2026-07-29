package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class PacketPlaceEntityBit extends ModPacket
{
	public static final CustomPacketPayload.Type<PacketPlaceEntityBit> TYPE = type("place_entity_bit");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketPlaceEntityBit> STREAM_CODEC =
			CustomPacketPayload.codec(PacketPlaceEntityBit::write, PacketPlaceEntityBit::new);

	ItemStack bitStack;
	BlockPos pos;
	Vec3 hitVec;
	Direction sideHit;

	public PacketPlaceEntityBit(ItemStack bitStack, BlockPos pos, BlockHitResult result)
	{
		this.bitStack = bitStack.copyWithCount(1);
		this.pos = pos;
		hitVec = result.getLocation();
		sideHit = result.getDirection();
	}

	private PacketPlaceEntityBit(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf)buffer, bitStack);
		buffer.writeBlockPos(pos);
		buffer.writeDouble(hitVec.x);
		buffer.writeDouble(hitVec.y);
		buffer.writeDouble(hitVec.z);
		buffer.writeEnum(sideHit);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		bitStack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf)buffer);
		pos = buffer.readBlockPos();
		hitVec = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
		sideHit = buffer.readEnum(Direction.class);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

}
