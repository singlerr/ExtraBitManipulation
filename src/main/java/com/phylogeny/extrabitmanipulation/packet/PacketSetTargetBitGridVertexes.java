package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetTargetBitGridVertexes extends PacketBoolean {
    public static final CustomPacketPayload.Type<PacketSetTargetBitGridVertexes> TYPE =
            type("set_target_bit_grid_vertices");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetTargetBitGridVertexes> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetTargetBitGridVertexes::write, PacketSetTargetBitGridVertexes::new);

    public PacketSetTargetBitGridVertexes() {}

    public PacketSetTargetBitGridVertexes(boolean targetBitGridVertexes) {
        super(targetBitGridVertexes);
    }

    private PacketSetTargetBitGridVertexes(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setBitGridTargeted(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
