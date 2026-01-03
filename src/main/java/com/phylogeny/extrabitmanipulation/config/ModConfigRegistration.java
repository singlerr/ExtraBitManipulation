package com.phylogeny.extrabitmanipulation.config;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import fuzs.forgeconfigapiport.api.config.v2.ForgeConfigRegistry;
import net.minecraftforge.fml.config.ModConfig;

/**
 * ModConfigRegistration - Config 등록 클래스
 * 
 * Forge Config API Port를 사용하여 Config를 등록합니다.
 */
public class ModConfigRegistration {

    public static void register() {
        ExtraBitManipulation.LOGGER.info("Registering configuration");

        // Common config (서버와 클라이언트 양쪽에서 사용됨)
        ForgeConfigRegistry.INSTANCE.register(
                ExtraBitManipulation.MOD_ID,
                ModConfig.Type.COMMON,
                ConfigHandlerExtraBitManipulation.COMMON_SPEC);

        // Client config (클라이언트에서만 사용됨)
        ForgeConfigRegistry.INSTANCE.register(
                ExtraBitManipulation.MOD_ID,
                ModConfig.Type.CLIENT,
                ConfigHandlerExtraBitManipulation.CLIENT_SPEC);

        ExtraBitManipulation.LOGGER.info("Configuration registered");
    }
}
