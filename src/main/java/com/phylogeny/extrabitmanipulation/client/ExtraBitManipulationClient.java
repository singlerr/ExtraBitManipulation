package com.phylogeny.extrabitmanipulation.client;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.client.render.RenderEntityBit;
import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.RenderLayersExtraBitManipulation;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;

@Environment(EnvType.CLIENT)
public class ExtraBitManipulationClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ExtraBitManipulation.LOGGER.info("Initializing ExtraBitManipulation client...");

        // 클라이언트 네트워킹 핸들러 등록
        com.phylogeny.extrabitmanipulation.network.PacketRegistrationClient.init();

        // 키바인딩 등록
        KeyBindingsExtraBitManipulation.register();

        // 클라이언트 이벤트 핸들러 등록 (월드 렌더링, 틱 이벤트 등)
        ClientEventHandler.register();

        // 렌더 레이어 등록 (Chiseled Armor)
        RenderLayersExtraBitManipulation.initLayers();

        // EntityBit 렌더러 등록
        EntityRendererRegistry.register(EntityBit.TYPE, RenderEntityBit::new);

        ExtraBitManipulation.LOGGER.info("ExtraBitManipulation client initialized");
    }
}
