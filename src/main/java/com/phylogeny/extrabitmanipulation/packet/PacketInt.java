package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;

public abstract class PacketInt extends ModPacket {
    protected int value;

    protected PacketInt() {}

    protected PacketInt(int value) {
        this.value = value;
    }

    protected PacketInt(FriendlyByteBuf buffer) {
        read(buffer);
    }

    @Override
    public void write(FriendlyByteBuf buffer) {
        buffer.writeInt(value);
    }

    @Override
    public void read(FriendlyByteBuf buffer) {
        value = buffer.readInt();
    }
}
