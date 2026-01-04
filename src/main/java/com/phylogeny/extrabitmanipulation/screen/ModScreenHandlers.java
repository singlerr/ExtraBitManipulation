package com.phylogeny.extrabitmanipulation.screen;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.container.ContainerChiseledArmor;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

/**
 * Menu 타입 등록 - Fabric 1.20.4 (Mojang Official Mappings)
 */
public class ModScreenHandlers {

    public static MenuType<BitMappingMenu> BIT_MAPPING;
    public static MenuType<ContainerChiseledArmor> CHISELED_ARMOR_MENU;

    public static void register() {
        ExtraBitManipulation.LOGGER.info("Registering screen handlers");

        BIT_MAPPING = Registry.register(
                BuiltInRegistries.MENU,
                new ResourceLocation(ExtraBitManipulation.MOD_ID, "bit_mapping"),
                new MenuType<>(BitMappingMenu::new, FeatureFlags.VANILLA_SET));

        CHISELED_ARMOR_MENU = Registry.register(
                BuiltInRegistries.MENU,
                new ResourceLocation(ExtraBitManipulation.MOD_ID, "chiseled_armor"),
                new MenuType<>(ContainerChiseledArmor::new, FeatureFlags.VANILLA_SET));

        ExtraBitManipulation.LOGGER.info("Screen handlers registered");
    }
}
