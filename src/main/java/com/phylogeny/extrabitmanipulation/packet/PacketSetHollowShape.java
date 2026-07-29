package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetHollowShape extends ModPacket {
    public static final CustomPacketPayload.Type<PacketSetHollowShape> TYPE = type("set_hollow_shape");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetHollowShape> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetHollowShape::write, PacketSetHollowShape::new);

    private boolean wire;
    private boolean hollow;

    public PacketSetHollowShape(boolean hollow, boolean wire) {
        this.hollow = hollow;
        this.wire = wire;
    }

    private PacketSetHollowShape(FriendlyByteBuf buffer) {
        read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(hollow);
        buffer.writeBoolean(wire);
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
        hollow = buffer.readBoolean();
        wire = buffer.readBoolean();
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setHollowShape(player, player.getMainHandItem(), wire, hollow, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
