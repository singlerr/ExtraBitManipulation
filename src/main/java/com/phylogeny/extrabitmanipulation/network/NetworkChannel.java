package com.phylogeny.extrabitmanipulation.network;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public final class NetworkChannel {
    private static final int MAX_PAYLOAD_BYTES = 8 * 1024 * 1024;

    public <T extends ModPacket> void registerServerbound(
            CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.serverboundPlay().registerLarge(type, codec, MAX_PAYLOAD_BYTES);
        ServerPlayNetworking.registerGlobalReceiver(type, (packet, context) -> {
            ServerPlayer player = context.player();
            context.server().execute(() -> packet.server(player));
        });
    }

    public <T extends ModPacket> void registerClientboundType(
            CustomPacketPayload.Type<T> type, StreamCodec<RegistryFriendlyByteBuf, T> codec) {
        PayloadTypeRegistry.clientboundPlay().registerLarge(type, codec, MAX_PAYLOAD_BYTES);
    }

	public void sendToServer(ModPacket packet) {
        ClientPlayNetworking.send(packet);
    }

    public void sendToPlayer(ModPacket packet, ServerPlayer player) {
        ServerPlayNetworking.send(player, packet);
    }

    public void sendToAllAround(
            ModPacket packet, ServerLevel level, double x, double y, double z, double radius) {
        for (ServerPlayer player : PlayerLookup.around(level, new Vec3(x, y, z), radius)) {
            sendToPlayer(packet, player);
        }
    }
}
