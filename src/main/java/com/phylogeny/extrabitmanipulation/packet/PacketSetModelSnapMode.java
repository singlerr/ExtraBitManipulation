package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetModelSnapMode extends PacketInt {
    public static final CustomPacketPayload.Type<PacketSetModelSnapMode> TYPE = type("set_model_snap_mode");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetModelSnapMode> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetModelSnapMode::write, PacketSetModelSnapMode::new);

    public PacketSetModelSnapMode() {}

    public PacketSetModelSnapMode(int mode) {
        super(mode);
    }

    private PacketSetModelSnapMode(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setModelSnapMode(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
