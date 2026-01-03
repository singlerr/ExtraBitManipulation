package com.phylogeny.extrabitmanipulation.network.handler;

import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.network.payload.CycleBitWrenchModePayload;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.server.level.ServerPlayer;

/**
 * 서버 측 패킷 핸들러 모음 - Mojang Official Mappings
 */
public class ServerPacketHandlers {

    /**
     * Bit Wrench 모드 순환 패킷 처리
     */
    public static void handleCycleBitWrenchMode(
            MinecraftServer server,
            ServerPlayer player,
            ServerGamePacketListenerImpl handler,
            CycleBitWrenchModePayload payload,
            PacketSender responseSender) {

        // 메인 스레드에서 실행
        server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (ItemStackHelper.isBitWrenchStack(stack)) {
                ((ItemBitWrench) stack.getItem()).cycleModes(stack, payload.forward());
            }
        });
    }
}
