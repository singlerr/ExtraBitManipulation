package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerArmorSlots;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerInventory;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public final class MenusExtraBitManipulation {
    public static final MenuType<ContainerHeldItem> BIT_MAPPING =
            new MenuType<>(ContainerHeldItem::new, FeatureFlags.VANILLA_SET);
    public static final MenuType<ContainerPlayerInventory> CHISELED_ARMOR =
            new MenuType<>(ContainerPlayerInventory::new, FeatureFlags.VANILLA_SET);
    public static final MenuType<ContainerPlayerArmorSlots> CHISELED_ARMOR_SLOTS =
            new MenuType<>(ContainerPlayerArmorSlots::new, FeatureFlags.VANILLA_SET);

    private MenusExtraBitManipulation() {}

    public static void register() {
        Registry.register(BuiltInRegistries.MENU, ExtraBitManipulation.id("bit_mapping"), BIT_MAPPING);
        Registry.register(BuiltInRegistries.MENU, ExtraBitManipulation.id("chiseled_armor"), CHISELED_ARMOR);
        Registry.register(
                BuiltInRegistries.MENU,
                ExtraBitManipulation.id("chiseled_armor_slots"),
                CHISELED_ARMOR_SLOTS);
    }

    public static void openBitMapping(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, ignored) -> new ContainerHeldItem(containerId, inventory),
                Component.literal("Bit Mapping")));
    }

    public static void openChiseledArmor(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, ignored) -> new ContainerPlayerInventory(containerId, inventory),
                Component.literal("Chiseled Armor")));
    }

    public static void openChiseledArmorSlots(ServerPlayer player) {
        player.openMenu(new SimpleMenuProvider(
                (containerId, inventory, ignored) -> new ContainerPlayerArmorSlots(containerId, inventory),
                Component.literal("Chiseled Armor Slots")));
    }
}
