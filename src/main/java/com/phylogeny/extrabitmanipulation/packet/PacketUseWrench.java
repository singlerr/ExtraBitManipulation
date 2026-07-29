package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PacketUseWrench extends PacketBlockInteraction
{
	public static final CustomPacketPayload.Type<PacketUseWrench> TYPE = type("use_wrench");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketUseWrench> STREAM_CODEC =
			CustomPacketPayload.codec(PacketUseWrench::write, PacketUseWrench::new);

	private boolean bitRequirement;
	private boolean invertDirection;

	public PacketUseWrench(BlockPos pos, Direction side, boolean bitRequirement, boolean invertDirection)
	{
		super(pos, side, Vec3.ZERO);
		this.bitRequirement = bitRequirement;
		this.invertDirection = invertDirection;
	}

	private PacketUseWrench(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		bitRequirement = buffer.readBoolean();
		invertDirection = buffer.readBoolean();
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		buffer.writeBoolean(bitRequirement);
		buffer.writeBoolean(invertDirection);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = player.getMainHandItem();
		if (ItemStackHelper.isBitWrenchStack(stack))
			((ItemBitWrench) stack.getItem()).useWrench(stack, player, player.level(), pos, side,
					bitRequirement, invertDirection);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
