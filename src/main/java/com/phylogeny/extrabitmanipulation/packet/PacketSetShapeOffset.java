package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetShapeOffset extends PacketBoolean {
    public static final CustomPacketPayload.Type<PacketSetShapeOffset> TYPE = type("set_shape_offset");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetShapeOffset> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetShapeOffset::write, PacketSetShapeOffset::new);

    public PacketSetShapeOffset() {}

    public PacketSetShapeOffset(boolean offsetShape) {
        super(offsetShape);
    }

    private PacketSetShapeOffset(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setShapeOffset(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
