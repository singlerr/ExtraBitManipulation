package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetDirection extends PacketInt {
    public static final CustomPacketPayload.Type<PacketSetDirection> TYPE = type("set_direction");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetDirection> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetDirection::write, PacketSetDirection::new);

    public PacketSetDirection() {}

    public PacketSetDirection(int direction) {
        super(direction);
    }

    private PacketSetDirection(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setDirection(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
