package com.phylogeny.extrabitmanipulation.network;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.network.handler.ServerPacketHandlers;
import com.phylogeny.extrabitmanipulation.network.payload.CycleBitWrenchModePayload;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.resources.ResourceLocation;

/**
 * Fabric 네트워킹 패킷 등록 클래스 (1.20.4) - Mojang Official Mappings
 * 
 * Forge의 SimpleNetworkWrapper 시스템을 Fabric의 FabricPacket으로 변환
 */
public class PacketRegistration {

    public static void registerPackets() {
        ExtraBitManipulation.LOGGER.info("Registering network packets");

        // Client → Server 패킷 등록
        registerC2S();

        ExtraBitManipulation.LOGGER.info("Network packets registered");
    }

    private static void registerC2S() {
        // 1.20.4 방식: ServerPlayNetworking.registerGlobalReceiver()
        // PacketType은 Payload 클래스에서 정의됨

        ServerPlayNetworking.registerGlobalReceiver(
                CycleBitWrenchModePayload.TYPE,
                ServerPacketHandlers::handleCycleBitWrenchMode);

        // TODO: 나머지 C2S 패킷들 등록 (총 약 40개)
        // - PacketSculpt
        // - PacketSetDirection
        // - PacketSetShapeType
        // ... 등
    }

    public static void registerClientReceivers() {
        ExtraBitManipulation.LOGGER.info("Registering client packet receivers");

        // TODO: Server → Client 패킷 수신자 등록
        // ClientPlayNetworking.registerGlobalReceiver() 사용
        // - PacketBitParticles
        // - PacketPlaceEntityBit
        // - PacketSyncArmorSlot
        // ... 등

        ExtraBitManipulation.LOGGER.info("Client packet receivers registered");
    }

    // 패킷 ID 생성을 위한 유틸리티
    public static ResourceLocation id(String name) {
        return new ResourceLocation(ExtraBitManipulation.MOD_ID, name);
    }
}
