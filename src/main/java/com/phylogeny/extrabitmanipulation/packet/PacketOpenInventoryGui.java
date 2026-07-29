package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public final class PacketOpenInventoryGui extends PacketBoolean {
    public static final CustomPacketPayload.Type<PacketOpenInventoryGui> TYPE = type("open_inventory_gui");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketOpenInventoryGui> STREAM_CODEC =
            CustomPacketPayload.codec(PacketOpenInventoryGui::write, PacketOpenInventoryGui::new);

    public PacketOpenInventoryGui(boolean openVanilla) {
        super(openVanilla);
    }

    private PacketOpenInventoryGui(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        if (value) {
            // The client immediately replaces the custom screen with InventoryScreen. Avoid a
            // ClientboundContainerClosePacket, which would close that newly opened vanilla screen.
            player.doCloseContainer();
        } else {
            MenusExtraBitManipulation.openChiseledArmorSlots(player);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
