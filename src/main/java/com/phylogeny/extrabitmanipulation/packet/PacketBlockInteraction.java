package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;

public abstract class PacketBlockInteraction extends ModPacket
{
	protected BlockPos pos;
	protected Direction side;
	protected Vec3 hit;

	protected PacketBlockInteraction()
	{
	}

	protected PacketBlockInteraction(BlockPos pos, Direction side, Vec3 hit)
	{
		this.pos = pos;
		this.side = side;
		this.hit = hit;
	}

	protected PacketBlockInteraction(FriendlyByteBuf buffer)
	{
		readBlockInteraction(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		buffer.writeBlockPos(pos);
		buffer.writeEnum(side);
		buffer.writeDouble(hit.x);
		buffer.writeDouble(hit.y);
		buffer.writeDouble(hit.z);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		readBlockInteraction(buffer);
	}

	private void readBlockInteraction(FriendlyByteBuf buffer)
	{
		pos = buffer.readBlockPos();
		side = buffer.readEnum(Direction.class);
		hit = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
	}
}
