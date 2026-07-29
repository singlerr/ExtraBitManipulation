package com.phylogeny.extrabitmanipulation.armor.capability;

import com.mojang.serialization.Codec;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;

public final class ChiseledArmorSlotsStorage {
    public static final Codec<ChiseledArmorSlotsStorage> CODEC = ItemStack.OPTIONAL_CODEC
            .listOf()
            .xmap(ChiseledArmorSlotsStorage::new, ChiseledArmorSlotsStorage::copyItems);

    public static final StreamCodec<RegistryFriendlyByteBuf, ChiseledArmorSlotsStorage> STREAM_CODEC =
            ItemStack.OPTIONAL_STREAM_CODEC
                    .apply(ByteBufCodecs.list(ChiseledArmorSlotsHandler.COUNT_SLOTS_TOTAL))
                    .map(ChiseledArmorSlotsStorage::new, ChiseledArmorSlotsStorage::copyItems);

    public static final AttachmentType<ChiseledArmorSlotsStorage> TYPE =
            AttachmentRegistry.<ChiseledArmorSlotsStorage>builder()
                    .initializer(ChiseledArmorSlotsStorage::new)
                    .persistent(CODEC)
                    .copyOnDeath()
                    .syncWith(STREAM_CODEC, AttachmentSyncPredicate.all())
                    .buildAndRegister(ExtraBitManipulation.id("chiseled_armor_slots"));

    private final NonNullList<ItemStack> items = NonNullList.withSize(
            ChiseledArmorSlotsHandler.COUNT_SLOTS_TOTAL, ItemStack.EMPTY);

    public ChiseledArmorSlotsStorage() {}

    private ChiseledArmorSlotsStorage(List<ItemStack> items) {
        int count = Math.min(items.size(), this.items.size());
        for (int slot = 0; slot < count; slot++) {
            ItemStack stack = items.get(slot);
            if (!stack.isEmpty() && ChiseledArmorSlotsHandler.matchesArmorType(slot, stack)) {
                this.items.set(slot, stack.copyWithCount(1));
            }
        }
    }

    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    void setItem(int slot, ItemStack stack) {
        items.set(slot, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
    }

    public ChiseledArmorSlotsStorage withItem(int slot, ItemStack stack) {
        List<ItemStack> copy = copyItems();
        copy.set(slot, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
        return new ChiseledArmorSlotsStorage(copy);
    }

    public ChiseledArmorSlotsStorage copy() {
        return new ChiseledArmorSlotsStorage(copyItems());
    }

    public boolean isEmpty() {
        return items.stream().allMatch(ItemStack::isEmpty);
    }

    private List<ItemStack> copyItems() {
        List<ItemStack> copy = new ArrayList<>(items.size());
        for (ItemStack stack : items) {
            copy.add(stack.copy());
        }
        return copy;
    }
}
