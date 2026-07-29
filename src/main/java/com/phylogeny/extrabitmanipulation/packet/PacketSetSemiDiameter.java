package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetSemiDiameter extends PacketInt {
    public static final CustomPacketPayload.Type<PacketSetSemiDiameter> TYPE = type("set_semi_diameter");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetSemiDiameter> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetSemiDiameter::write, PacketSetSemiDiameter::new);

    public PacketSetSemiDiameter() {}

    public PacketSetSemiDiameter(int semiDiameter) {
        super(semiDiameter);
    }

    private PacketSetSemiDiameter(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setSemiDiameter(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
