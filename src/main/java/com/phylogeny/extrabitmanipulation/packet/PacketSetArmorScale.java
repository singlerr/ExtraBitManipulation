package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class PacketSetArmorScale extends PacketArmorSlotInt {
    public static final CustomPacketPayload.Type<PacketSetArmorScale> TYPE = type("set_armor_scale");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetArmorScale> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetArmorScale::write, PacketSetArmorScale::new);

    public PacketSetArmorScale(int scale, ArmorType armorType, int armorSet) {
        super(armorType, armorSet, scale);
    }

    private PacketSetArmorScale(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        ItemStack stack = armorStack(player);
        if (!stack.isEmpty()) {
            BitToolSettingsHelper.setArmorScale(player, stack, value, null, armorType, armorSet);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
