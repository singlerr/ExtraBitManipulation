package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;

public abstract class PacketBoolean extends ModPacket {
    protected boolean value;

    protected PacketBoolean() {}

    protected PacketBoolean(boolean value) {
        this.value = value;
    }

    protected PacketBoolean(FriendlyByteBuf buffer) {
        read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeBoolean(value);
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
        value = buffer.readBoolean();
    }
}
