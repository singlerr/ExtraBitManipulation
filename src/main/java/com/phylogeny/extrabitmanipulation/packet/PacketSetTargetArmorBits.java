package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public class PacketSetTargetArmorBits extends PacketBoolean {
    public static final CustomPacketPayload.Type<PacketSetTargetArmorBits> TYPE = type("set_target_armor_bits");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetTargetArmorBits> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetTargetArmorBits::write, PacketSetTargetArmorBits::new);

    public PacketSetTargetArmorBits() {}

    public PacketSetTargetArmorBits(boolean targetBits) {
        super(targetBits);
    }

    private PacketSetTargetArmorBits(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        BitToolSettingsHelper.setArmorBitsTargeted(player, player.getMainHandItem(), value, null);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
