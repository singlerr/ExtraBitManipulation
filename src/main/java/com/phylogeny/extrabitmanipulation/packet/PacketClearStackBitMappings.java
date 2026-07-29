package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.helper.BitIOHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PacketClearStackBitMappings extends PacketEmpty {
    public static final CustomPacketPayload.Type<PacketClearStackBitMappings> TYPE =
            type("clear_stack_bit_mappings");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketClearStackBitMappings> STREAM_CODEC =
            CustomPacketPayload.codec(PacketClearStackBitMappings::write, PacketClearStackBitMappings::new);

    public PacketClearStackBitMappings() {}

    private PacketClearStackBitMappings(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        ItemStack stack = ContainerHeldItem.getOpenHeldStack(player);
        if (ItemStackHelper.isModelingToolStack(stack)) {
            BitIOHelper.clearAllBitMapsFromNbt(stack);
            player.containerMenu.broadcastChanges();
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
