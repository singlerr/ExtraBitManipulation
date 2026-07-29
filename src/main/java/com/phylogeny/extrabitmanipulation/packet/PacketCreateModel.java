package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ModelWriteData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PacketCreateModel extends PacketBlockInteraction
{
	public static final CustomPacketPayload.Type<PacketCreateModel> TYPE = type("create_model");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketCreateModel> STREAM_CODEC =
			CustomPacketPayload.codec(PacketCreateModel::write, PacketCreateModel::new);

	private ModelWriteData modelingData;

	public PacketCreateModel(BlockPos pos, Direction side, ModelWriteData modelingData)
	{
		super(pos, side, Vec3.ZERO);
		this.modelingData = modelingData;
	}

	private PacketCreateModel(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		modelingData = new ModelWriteData();
		modelingData.fromBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		modelingData.toBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = player.getMainHandItem();
		if (ItemStackHelper.isModelingToolStack(stack))
			((ItemModelingTool) stack.getItem()).createModel(stack, player, player.level(), pos, side, modelingData);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
