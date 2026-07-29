package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetModelGuiOpen extends PacketBoolean {
    public static final CustomPacketPayload.Type<PacketSetModelGuiOpen> TYPE = type("set_model_gui_open");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetModelGuiOpen> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetModelGuiOpen::write, PacketSetModelGuiOpen::new);

    public PacketSetModelGuiOpen() {}

    public PacketSetModelGuiOpen(boolean openGui) {
        super(openGui);
    }

    private PacketSetModelGuiOpen(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setModelGuiOpen(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
