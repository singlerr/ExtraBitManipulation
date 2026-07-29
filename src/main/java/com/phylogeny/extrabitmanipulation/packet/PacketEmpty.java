package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import net.minecraft.network.FriendlyByteBuf;

public abstract class PacketEmpty extends ModPacket {
    protected PacketEmpty() {}

    protected PacketEmpty(FriendlyByteBuf buffer) {}

    @Override
    public void write(FriendlyByteBuf buffer) {}

    @Override
    public void read(FriendlyByteBuf buffer) {}
}
