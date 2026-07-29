package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ArmorBodyPartTemplateData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PacketCreateBodyPartTemplate extends PacketBlockInteraction
{
	public static final CustomPacketPayload.Type<PacketCreateBodyPartTemplate> TYPE = type("create_body_part_template");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketCreateBodyPartTemplate> STREAM_CODEC =
			CustomPacketPayload.codec(PacketCreateBodyPartTemplate::write, PacketCreateBodyPartTemplate::new);

	private ArmorBodyPartTemplateData templateData;

	public PacketCreateBodyPartTemplate(BlockPos pos, Direction side, Vec3 hit, ArmorBodyPartTemplateData templateData)
	{
		super(pos, side, hit);
		this.templateData = templateData;
	}

	private PacketCreateBodyPartTemplate(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		templateData = new ArmorBodyPartTemplateData();
		templateData.fromBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		templateData.toBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = player.getMainHandItem();
		if (ItemStackHelper.isChiseledArmorStack(stack))
			ItemChiseledArmor.createBodyPartTemplate(player, player.level(), pos, side, hit, templateData);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
