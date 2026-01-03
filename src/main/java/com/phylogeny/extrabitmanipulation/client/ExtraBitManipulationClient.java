package com.phylogeny.extrabitmanipulation.client;

import com.phylogeny.extrabitmanipulation.network.PacketRegistration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public class ExtraBitManipulationClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        // 클라이언트 네트워킹 핸들러 등록
        PacketRegistration.registerClientReceivers();

        // TODO: 다음 단계에서 구현
        // - 렌더링 등록
        // - 키바인딩 등록
        // - Screen 핸들러 등록
    }
}
