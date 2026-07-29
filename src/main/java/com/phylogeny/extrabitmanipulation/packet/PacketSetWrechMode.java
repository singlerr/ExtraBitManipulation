package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PacketSetWrechMode extends PacketInt
{
	public static final CustomPacketPayload.Type<PacketSetWrechMode> TYPE = type("set_wrench_mode");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetWrechMode> STREAM_CODEC =
			CustomPacketPayload.codec(PacketSetWrechMode::write, PacketSetWrechMode::new);

	public PacketSetWrechMode(int mode)
	{
		super(mode);
	}

	private PacketSetWrechMode(FriendlyByteBuf buffer)
	{
		super(buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = player.getMainHandItem();
		if (ItemStackHelper.isBitWrenchStack(stack))
		{
			((ItemBitWrench) stack.getItem()).initialize(stack);
			ItemStackHelper.setInt(player, stack, Math.floorMod(value, ItemBitWrench.MODE_TEXT.length), NBTKeys.WRENCH_MODE);
		}
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
