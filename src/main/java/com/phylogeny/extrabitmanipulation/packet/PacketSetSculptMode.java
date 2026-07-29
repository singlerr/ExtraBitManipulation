package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetSculptMode extends PacketInt {
    public static final CustomPacketPayload.Type<PacketSetSculptMode> TYPE = type("set_sculpt_mode");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetSculptMode> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetSculptMode::write, PacketSetSculptMode::new);

    public PacketSetSculptMode() {}

    public PacketSetSculptMode(int mode) {
        super(mode);
    }

    private PacketSetSculptMode(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setSculptMode(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
