package com.phylogeny.extrabitmanipulation.mixin;

import com.mojang.serialization.Dynamic;
import java.util.Set;
import mod.chiselsandbits.legacy.LegacyChiseledBlockFix;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = LegacyChiseledBlockFix.class, remap = false)
abstract class LegacyChiseledBlockFixMixin {

    private static final Set<String> LEGACY_ARMOR_IDS = Set.of(
            "extrabitmanipulation:chiseled_helmet",
            "extrabitmanipulation:chiseled_chestplate",
            "extrabitmanipulation:chiseled_leggings",
            "extrabitmanipulation:chiseled_boots",
            "extrabitmanipulation:chiseled_helmet_iron",
            "extrabitmanipulation:chiseled_chestplate_iron",
            "extrabitmanipulation:chiseled_leggings_iron",
            "extrabitmanipulation:chiseled_boots_iron");

    @Inject(method = "convertItemStack", at = @At("HEAD"), cancellable = true)
    private static <T> void extrabitmanipulation$keepRegisteredArmor(
            final Dynamic<T> itemStack, final CallbackInfoReturnable<Dynamic<T>> callback) {
        if (LEGACY_ARMOR_IDS.contains(itemStack.get("id").asString(""))) {
            callback.setReturnValue(null);
        }
    }

    @Inject(method = "recoverItem", at = @At("HEAD"), cancellable = true)
    private static void extrabitmanipulation$keepRegisteredArmor(
            final Tag value, final CallbackInfoReturnable<Integer> callback) {
        if (value instanceof CompoundTag item
                && LEGACY_ARMOR_IDS.contains(item.getStringOr("id", "").toLowerCase(java.util.Locale.ROOT))) {
            callback.setReturnValue(0);
        }
    }
}
