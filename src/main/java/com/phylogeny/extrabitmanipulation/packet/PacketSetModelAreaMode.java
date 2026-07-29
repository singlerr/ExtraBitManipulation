package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetModelAreaMode extends PacketInt {
    public static final CustomPacketPayload.Type<PacketSetModelAreaMode> TYPE = type("set_model_area_mode");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetModelAreaMode> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetModelAreaMode::write, PacketSetModelAreaMode::new);

    public PacketSetModelAreaMode() {}

    public PacketSetModelAreaMode(int mode) {
        super(mode);
    }

    private PacketSetModelAreaMode(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setModelAreaMode(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
