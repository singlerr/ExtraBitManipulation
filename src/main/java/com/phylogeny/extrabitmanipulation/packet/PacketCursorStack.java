package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PacketCursorStack extends ModPacket {
    public static final CustomPacketPayload.Type<PacketCursorStack> TYPE = type("cursor_stack");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketCursorStack> STREAM_CODEC =
            CustomPacketPayload.codec(PacketCursorStack::write, PacketCursorStack::new);

    private ItemStack stack;

    public PacketCursorStack(ItemStack stack) {
        this.stack = stack;
    }

    private PacketCursorStack(FriendlyByteBuf buffer) {
        read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        ItemStack.OPTIONAL_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buffer, stack);
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
        stack = ItemStack.OPTIONAL_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        if (player.getAbilities().instabuild) {
            ItemStack carried = stack.copy();
            if (!carried.isEmpty()) {
                carried.setCount(Math.min(carried.getCount(), carried.getMaxStackSize()));
            }
            player.containerMenu.setCarried(carried);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
