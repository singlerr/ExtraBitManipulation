package com.phylogeny.extrabitmanipulation.packet;

import java.util.Map;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.helper.BitIOHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.IBitBrush;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class PacketAddBitMapping extends PacketBitMapIO
{
	public static final CustomPacketPayload.Type<PacketAddBitMapping> TYPE = type("add_bit_mapping");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketAddBitMapping> STREAM_CODEC =
			CustomPacketPayload.codec(PacketAddBitMapping::write, PacketAddBitMapping::new);

	private BlockState state;
	private IBitBrush bit;

	public PacketAddBitMapping(String nbtKey, BlockState state, IBitBrush bit, boolean saveStatesById)
	{
		super(nbtKey, saveStatesById);
		this.state = state;
		this.bit = bit;
	}

	private PacketAddBitMapping(FriendlyByteBuf buffer)
	{
		super(buffer);
		readMapping(buffer);
	}

	private void readMapping(FriendlyByteBuf buffer)
	{
		state = BitIOHelper.stateFromBytes(buffer);
		if (buffer.readBoolean())
		{
			bit = null;
			return;
		}
		try
		{
			bit = ChiselsAndBitsAPIAccess.apiInstance.createBrush(
					ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buffer));
		}
		catch (InvalidBitItem ignored)
		{
			bit = null;
		}
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		BitIOHelper.stateToBytes(buffer, state);
		buffer.writeBoolean(bit == null);
		if (bit != null)
			ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buffer, bit.getItemStack(1));
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		readMapping(buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = ContainerHeldItem.getOpenHeldStack(player);
		if (!hasValidMapKey() || BitIOHelper.isAir(state) || !ItemStackHelper.isModelingToolStack(stack))
			return;

		Map<BlockState, IBitBrush> bitMap = BitIOHelper.readStateToBitMapFromNBT(
				ChiselsAndBitsAPIAccess.apiInstance, stack, nbtKey);
		if (bit == null)
			bitMap.remove(state);
		else
			bitMap.put(state, bit);
		BitIOHelper.writeStateToBitMapToNBT(stack, nbtKey, bitMap, saveStatesById);
		player.containerMenu.broadcastChanges();
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
