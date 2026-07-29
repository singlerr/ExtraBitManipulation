package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitAreaHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ModelReadData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PacketReadBlockStates extends PacketBlockInteraction
{
	public static final CustomPacketPayload.Type<PacketReadBlockStates> TYPE = type("read_block_states");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketReadBlockStates> STREAM_CODEC =
			CustomPacketPayload.codec(PacketReadBlockStates::write, PacketReadBlockStates::new);

	private Vec3i drawnStartPoint;
	private ModelReadData modelingData;

	public PacketReadBlockStates(BlockPos pos, Vec3 hit, Vec3i drawnStartPoint, ModelReadData modelingData)
	{
		super(pos, Direction.UP, hit);
		this.drawnStartPoint = drawnStartPoint;
		this.modelingData = modelingData;
	}

	private PacketReadBlockStates(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		if (buffer.readBoolean())
			drawnStartPoint = new Vec3i(buffer.readInt(), buffer.readInt(), buffer.readInt());
		else
			drawnStartPoint = null;
		modelingData = new ModelReadData();
		modelingData.fromBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		buffer.writeBoolean(drawnStartPoint != null);
		if (drawnStartPoint != null)
		{
			buffer.writeInt(drawnStartPoint.getX());
			buffer.writeInt(drawnStartPoint.getY());
			buffer.writeInt(drawnStartPoint.getZ());
		}
		modelingData.toBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = player.getMainHandItem();
		if (ItemStackHelper.isModelingToolStack(stack))
			BitAreaHelper.readBlockStates(stack, player, player.level(), pos, hit, drawnStartPoint, modelingData);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
