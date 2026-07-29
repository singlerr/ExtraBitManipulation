package com.phylogeny.extrabitmanipulation.packet;

import java.util.Map;

import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.helper.BitIOHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import mod.chiselsandbits.api.IBitBrush;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class PacketOverwriteStackBitMappings extends PacketBitMapIO
{
	public static final CustomPacketPayload.Type<PacketOverwriteStackBitMappings> TYPE =
			type("overwrite_stack_bit_mappings");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketOverwriteStackBitMappings> STREAM_CODEC =
			CustomPacketPayload.codec(PacketOverwriteStackBitMappings::write,
					PacketOverwriteStackBitMappings::new);

	private Map<BlockState, IBitBrush> bitMap;

	public PacketOverwriteStackBitMappings(Map<BlockState, IBitBrush> bitMap, String nbtKey,
			boolean saveStatesById)
	{
		super(nbtKey, saveStatesById);
		this.bitMap = bitMap;
	}

	private PacketOverwriteStackBitMappings(FriendlyByteBuf buffer)
	{
		super(buffer);
		bitMap = BitIOHelper.stateToBitMapFromBytes(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		BitIOHelper.stateToBitMapToBytes(buffer, bitMap);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		bitMap = BitIOHelper.stateToBitMapFromBytes(buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = ContainerHeldItem.getOpenHeldStack(player);
		if (!hasValidMapKey() || !ItemStackHelper.isModelingToolStack(stack))
			return;

		BitIOHelper.writeStateToBitMapToNBT(stack, nbtKey, bitMap, saveStatesById);
		player.containerMenu.broadcastChanges();
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
