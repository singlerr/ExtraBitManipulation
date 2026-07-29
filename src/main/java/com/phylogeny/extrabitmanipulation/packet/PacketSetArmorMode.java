package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetArmorMode extends PacketInt {
    public static final CustomPacketPayload.Type<PacketSetArmorMode> TYPE = type("set_armor_mode");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetArmorMode> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetArmorMode::write, PacketSetArmorMode::new);

    public PacketSetArmorMode() {}

    public PacketSetArmorMode(int mode) {
        super(mode);
    }

    private PacketSetArmorMode(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setArmorMode(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
