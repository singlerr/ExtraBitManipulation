package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class PacketOpenChiseledArmorGui extends PacketEmpty {
    public static final CustomPacketPayload.Type<PacketOpenChiseledArmorGui> TYPE = type("open_chiseled_armor_gui");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketOpenChiseledArmorGui> STREAM_CODEC =
            CustomPacketPayload.codec(PacketOpenChiseledArmorGui::write, PacketOpenChiseledArmorGui::new);

    public PacketOpenChiseledArmorGui() {}

    private PacketOpenChiseledArmorGui(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        MenusExtraBitManipulation.openChiseledArmor(player);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
