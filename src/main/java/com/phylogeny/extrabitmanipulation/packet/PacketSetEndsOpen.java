package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetEndsOpen extends PacketBoolean {
    public static final CustomPacketPayload.Type<PacketSetEndsOpen> TYPE = type("set_ends_open");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetEndsOpen> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetEndsOpen::write, PacketSetEndsOpen::new);

    public PacketSetEndsOpen() {}

    public PacketSetEndsOpen(boolean openEnds) {
        super(openEnds);
    }

    private PacketSetEndsOpen(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setEndsOpen(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
