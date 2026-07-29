package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetShapeType extends ModPacket {
    public static final CustomPacketPayload.Type<PacketSetShapeType> TYPE = type("set_shape_type");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetShapeType> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetShapeType::write, PacketSetShapeType::new);

    private boolean curved;
    private int shapeType;

    public PacketSetShapeType(boolean curved, int shapeType) {
        this.curved = curved;
        this.shapeType = shapeType;
    }

    private PacketSetShapeType(FriendlyByteBuf buffer) {
        read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(curved);
        buffer.writeInt(shapeType);
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
        curved = buffer.readBoolean();
        shapeType = buffer.readInt();
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setShapeType(player, player.getMainHandItem(), curved, shapeType, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
