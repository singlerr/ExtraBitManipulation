package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public final class PacketBitParticles extends ModPacket
{
	public static final CustomPacketPayload.Type<PacketBitParticles> TYPE = type("bit_particles");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketBitParticles> STREAM_CODEC =
			CustomPacketPayload.codec(PacketBitParticles::write, PacketBitParticles::new);

	int flag;
	Vec3 locBit;
	Vec3 locEntity;
	double width;
	double height;

	public PacketBitParticles(int flag, Vec3 hitLocation, Entity entityBit, Entity entity)
	{
		this.flag = flag;
		locBit = hitLocation;
		locEntity = entity.position();
		width = (flag == 0 ? entityBit.getBbWidth() : entity.getBbWidth()) + 0.2D;
		height = (flag == 0 ? entityBit.getBbHeight() : entity.getBbHeight()) + 0.2D;
	}

	public PacketBitParticles(int flag, Vec3 locBit, BlockPos pos)
	{
		this.flag = flag;
		this.locBit = locBit;
		locEntity = Vec3.atLowerCornerOf(pos);
	}

	private PacketBitParticles(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		buffer.writeInt(flag);
		writeVec3(buffer, locBit);
		writeVec3(buffer, locEntity);
		buffer.writeDouble(width);
		buffer.writeDouble(height);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		flag = buffer.readInt();
		locBit = readVec3(buffer);
		locEntity = readVec3(buffer);
		width = buffer.readDouble();
		height = buffer.readDouble();
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	private static void writeVec3(FriendlyByteBuf buffer, Vec3 vec)
	{
		buffer.writeDouble(vec.x);
		buffer.writeDouble(vec.y);
		buffer.writeDouble(vec.z);
	}

	private static Vec3 readVec3(FriendlyByteBuf buffer)
	{
		return new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
	}

}
