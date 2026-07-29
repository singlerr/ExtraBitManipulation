package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ArmorCollectionData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class PacketCollectArmorBlocks extends ModPacket
{
	public static final CustomPacketPayload.Type<PacketCollectArmorBlocks> TYPE = type("collect_armor_blocks");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketCollectArmorBlocks> STREAM_CODEC =
			CustomPacketPayload.codec(PacketCollectArmorBlocks::write, PacketCollectArmorBlocks::new);

	private ArmorCollectionData collectionData;

	public PacketCollectArmorBlocks(ArmorCollectionData collectionData)
	{
		this.collectionData = collectionData;
	}

	private PacketCollectArmorBlocks(FriendlyByteBuf buffer)
	{
		collectionData = new ArmorCollectionData();
		collectionData.fromBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		collectionData.toBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		collectionData = new ArmorCollectionData();
		collectionData.fromBytes((RegistryFriendlyByteBuf) buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		if (ItemStackHelper.isChiseledArmorStack(player.getMainHandItem()))
			ItemChiseledArmor.collectArmorBlocks(player, collectionData);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
