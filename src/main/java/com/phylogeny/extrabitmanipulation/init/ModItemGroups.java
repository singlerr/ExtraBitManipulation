package com.phylogeny.extrabitmanipulation.init;

import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;

/**
 * ModItemGroups - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Creative Tab 등록
 */
public class ModItemGroups {

    public static final CreativeModeTab EXTRA_BIT_MANIPULATION = FabricItemGroup.builder()
            .icon(() -> new ItemStack(ItemsExtraBitManipulation.BIT_WRENCH))
            .title(Component.translatable("itemGroup." + ExtraBitManipulation.MOD_ID))
            .displayItems((displayContext, entries) -> {
                // Tools
                entries.accept(ItemsExtraBitManipulation.BIT_WRENCH);
                entries.accept(ItemsExtraBitManipulation.MODELING_TOOL);
                entries.accept(ItemsExtraBitManipulation.SCULPTING_LOOP);
                entries.accept(ItemsExtraBitManipulation.SCULPTING_SQUARE);
                entries.accept(ItemsExtraBitManipulation.SCULPTING_SPADE_CURVED);
                entries.accept(ItemsExtraBitManipulation.SCULPTING_SPADE_SQUARED);

                // Blocks
                entries.accept(BlocksExtraBitManipulation.BODY_PART_TEMPLATE);
            })
            .build();

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB,
                new ResourceLocation(ExtraBitManipulation.MOD_ID, "main"),
                EXTRA_BIT_MANIPULATION);
    }
}
