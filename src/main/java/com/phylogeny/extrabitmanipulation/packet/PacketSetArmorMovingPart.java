package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class PacketSetArmorMovingPart extends PacketArmorSlotInt {
    public static final CustomPacketPayload.Type<PacketSetArmorMovingPart> TYPE = type("set_armor_moving_part");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetArmorMovingPart> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetArmorMovingPart::write, PacketSetArmorMovingPart::new);

    public PacketSetArmorMovingPart(int partIndex, ArmorType armorType, int armorSet) {
        super(armorType, armorSet, partIndex);
    }

    private PacketSetArmorMovingPart(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        ItemStack stack = armorStack(player);
        if (!stack.isEmpty()) {
            BitToolSettingsHelper.setArmorMovingPart(player, stack, value, null, armorType, armorSet);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
