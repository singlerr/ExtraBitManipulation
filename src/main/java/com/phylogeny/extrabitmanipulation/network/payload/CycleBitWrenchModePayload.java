package com.phylogeny.extrabitmanipulation.network.payload;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import net.fabricmc.fabric.api.networking.v1.FabricPacket;
import net.fabricmc.fabric.api.networking.v1.PacketType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/**
 * Bit Wrench 모드 순환 패킷 (Client → Server) - Mojang Official Mappings
 * 
 * Forge PacketCycleBitWrenchMode를 Fabric FabricPacket으로 변환 (1.20.4)
 */
public class CycleBitWrenchModePayload implements FabricPacket {
    public static final PacketType<CycleBitWrenchModePayload> TYPE = PacketType.create(
            new ResourceLocation(ExtraBitManipulation.MOD_ID, "cycle_bit_wrench_mode"),
            CycleBitWrenchModePayload::new);

    private final boolean forward;

    // 생성자 - 패킷 생성 시 사용
    public CycleBitWrenchModePayload(boolean forward) {
        this.forward = forward;
    }

    // 생성자 - 패킷 수신 시 사용 (FriendlyByteBuf에서 읽기)
    public CycleBitWrenchModePayload(FriendlyByteBuf buf) {
        this.forward = buf.readBoolean();
    }

    @Override
    public void write(FriendlyByteBuf buf) {
        buf.writeBoolean(forward);
    }

    @Override
    public PacketType<?> getType() {
        return TYPE;
    }

    public boolean forward() {
        return forward;
    }
}
