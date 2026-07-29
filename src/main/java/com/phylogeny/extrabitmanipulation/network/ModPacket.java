package com.phylogeny.extrabitmanipulation.network;

import com.phylogeny.extrabitmanipulation.reference.Reference;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

public abstract class ModPacket implements CustomPacketPayload {
    protected static <T extends CustomPacketPayload> Type<T> type(String path) {
        return new Type<>(Identifier.fromNamespaceAndPath(Reference.MOD_ID, path));
    }

    public void server(ServerPlayer player) {
        throw new IllegalStateException(getClass().getName() + " is not a serverbound packet");
    }

	public abstract void write(FriendlyByteBuf buffer);

    public abstract void read(FriendlyByteBuf buffer);
}
