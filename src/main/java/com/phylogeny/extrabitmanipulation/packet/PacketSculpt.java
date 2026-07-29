package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.SculptingData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PacketSculpt extends PacketBlockInteraction
{
	public static final CustomPacketPayload.Type<PacketSculpt> TYPE = type("sculpt");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketSculpt> STREAM_CODEC =
			CustomPacketPayload.codec(PacketSculpt::write, PacketSculpt::new);

	private Vec3 drawnStartPoint;
	private SculptingData sculptingData;

	public PacketSculpt(BlockPos pos, Direction side, Vec3 hit, Vec3 drawnStartPoint, SculptingData sculptingData)
	{
		super(pos, side, hit);
		this.drawnStartPoint = drawnStartPoint;
		this.sculptingData = sculptingData;
	}

	private PacketSculpt(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		if (buffer.readBoolean())
			drawnStartPoint = new Vec3(buffer.readDouble(), buffer.readDouble(), buffer.readDouble());
		else
			drawnStartPoint = null;
		sculptingData = new SculptingData();
		sculptingData.fromBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		buffer.writeBoolean(drawnStartPoint != null);
		if (drawnStartPoint != null)
		{
			buffer.writeDouble(drawnStartPoint.x);
			buffer.writeDouble(drawnStartPoint.y);
			buffer.writeDouble(drawnStartPoint.z);
		}
		sculptingData.toBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = player.getMainHandItem();
		if (ItemStackHelper.isSculptingToolStack(stack))
			((ItemSculptingTool) stack.getItem()).sculptBlocks(stack, player, player.level(), pos, side, hit,
					drawnStartPoint, sculptingData);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
