package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PacketOpenBitMappingGui extends PacketEmpty {
    public static final CustomPacketPayload.Type<PacketOpenBitMappingGui> TYPE = type("open_bit_mapping_gui");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketOpenBitMappingGui> STREAM_CODEC =
            CustomPacketPayload.codec(PacketOpenBitMappingGui::write, PacketOpenBitMappingGui::new);

    public PacketOpenBitMappingGui() {}

    private PacketOpenBitMappingGui(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        ItemStack stack = player.getMainHandItem();
        if (ItemStackHelper.isModelingToolStack(stack) || ItemStackHelper.isDesignStack(stack)) {
            MenusExtraBitManipulation.openBitMapping(player);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
