package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.IBitBrush;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public class PacketSetBitStack extends ModPacket {
    public static final CustomPacketPayload.Type<PacketSetBitStack> TYPE = type("set_bit_stack");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetBitStack> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSetBitStack::write, PacketSetBitStack::new);

    private boolean wire;
    private ItemStack bitStack;

    public PacketSetBitStack(boolean wire, IBitBrush bit) {
        this.wire = wire;
        bitStack = bit == null ? ItemStack.EMPTY : bit.getItemStack(1);
    }

    private PacketSetBitStack(FriendlyByteBuf buffer) {
        read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(wire);
        ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buffer, bitStack);
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
        wire = buffer.readBoolean();
        bitStack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        try {
            BitToolSettingsHelper.setBitStack(
                    player, player.getMainHandItem(), wire, ChiselsAndBitsAPIAccess.apiInstance.createBrush(bitStack), null);
        } catch (InvalidBitItem ignored) {
            return;
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
