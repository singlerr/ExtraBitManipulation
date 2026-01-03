package com.phylogeny.extrabitmanipulation.screen;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import net.fabricmc.fabric.api.screenhandler.v1.ExtendedScreenHandlerType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;

/**
 * ScreenHandler 타입 등록
 */
public class ModScreenHandlers {

    // TODO: 실제 GUI가 필요한 경우 등록
    // public static ScreenHandlerType<ChiseledArmorScreenHandler> CHISELED_ARMOR;

    public static void register() {
        ExtraBitManipulation.LOGGER.info("Registering screen handlers");

        // TODO: 스크린 핸들러 등록
        // CHISELED_ARMOR = Registry.register(
        // Registries.SCREEN_HANDLER,
        // new Identifier(ExtraBitManipulation.MOD_ID, "chiseled_armor"),
        // new ScreenHandlerType<>(ChiseledArmorScreenHandler::new)
        // );

        ExtraBitManipulation.LOGGER.info("Screen handlers registered (placeholder)");
    }
}
