package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PacketSetDesign extends ModPacket {
    public static final CustomPacketPayload.Type<PacketSetDesign> TYPE = type("set_design");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetDesign> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetDesign::write, PacketSetDesign::new);

    private ItemStack stack;

    public PacketSetDesign(ItemStack stack) {
        this.stack = stack;
    }

    private PacketSetDesign(FriendlyByteBuf buffer) {
        read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buffer, stack);
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
        stack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        if (ItemStackHelper.isDesignStack(ContainerHeldItem.getOpenHeldStack(player))) {
            BitInventoryHelper.setHeldDesignStack(player, stack);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
