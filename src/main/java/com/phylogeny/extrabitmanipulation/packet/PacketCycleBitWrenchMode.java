package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PacketCycleBitWrenchMode extends PacketBoolean
{
	public static final CustomPacketPayload.Type<PacketCycleBitWrenchMode> TYPE = type("cycle_bit_wrench_mode");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketCycleBitWrenchMode> STREAM_CODEC =
			CustomPacketPayload.codec(PacketCycleBitWrenchMode::write, PacketCycleBitWrenchMode::new);

	public PacketCycleBitWrenchMode(boolean forward)
	{
		super(forward);
	}

	private PacketCycleBitWrenchMode(FriendlyByteBuf buffer)
	{
		super(buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = player.getMainHandItem();
		if (ItemStackHelper.isBitWrenchStack(stack))
		{
			((ItemBitWrench) stack.getItem()).cycleModes(stack, value);
			player.containerMenu.broadcastChanges();
		}
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
