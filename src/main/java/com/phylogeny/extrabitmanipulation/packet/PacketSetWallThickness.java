package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetWallThickness extends PacketInt {
    public static final CustomPacketPayload.Type<PacketSetWallThickness> TYPE = type("set_wall_thickness");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetWallThickness> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetWallThickness::write, PacketSetWallThickness::new);

    public PacketSetWallThickness() {}

    public PacketSetWallThickness(int wallThickness) {
        super(wallThickness);
    }

    private PacketSetWallThickness(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setWallThickness(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
