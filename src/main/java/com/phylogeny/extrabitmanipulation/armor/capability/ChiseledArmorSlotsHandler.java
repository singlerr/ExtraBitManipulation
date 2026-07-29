package com.phylogeny.extrabitmanipulation.armor.capability;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.lookup.v1.entity.EntityApiLookup;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.Container;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

public final class ChiseledArmorSlotsHandler implements IChiseledArmorSlotsHandler {
    public static final int COUNT_TYPES = 4;
    public static final int COUNT_SETS = 4;
    public static final int COUNT_SLOTS_TOTAL = COUNT_TYPES * COUNT_SETS;
    public static final EntityApiLookup<ContainerStorage, Void> TRANSFER_STORAGE = EntityApiLookup.get(
            ExtraBitManipulation.id("chiseled_armor_slots"), ContainerStorage.class, Void.class);
    private static final AttachmentType<TransferContainer> TRANSFER_CONTAINER =
            AttachmentRegistry.<TransferContainer>builder()
                    .initializer(TransferContainer::new)
                    .buildAndRegister(ExtraBitManipulation.id("chiseled_armor_transfer"));

    private final Player owner;

    private ChiseledArmorSlotsHandler(Player owner) {
        this.owner = owner;
    }

    public static ChiseledArmorSlotsHandler get(Player player) {
        player.getAttachedOrCreate(ChiseledArmorSlotsStorage.TYPE);
        return new ChiseledArmorSlotsHandler(player);
    }

    public static void registerTransferApi() {
        TRANSFER_STORAGE.registerForType(
                (player, context) -> ChiseledArmorSlotsHandler.get(player).transferStorage(), EntityTypes.PLAYER);
    }

    public static boolean isItemValidForSlot(int slot, ItemStack stack) {
        return matchesArmorType(slot, stack) && ItemStackHelper.isChiseledArmorNotEmpty(stack);
    }

    static boolean matchesArmorType(int slot, ItemStack stack) {
        return stack.getItem() instanceof ItemChiseledArmor armor
                && matchesArmorType(slot, armor.armorType);
    }

    static boolean matchesArmorType(int slot, ArmorType armorType) {
        return SlotRules.matches(slot, armorType);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return isItemValidForSlot(slot, stack);
    }

    @Override
    public ContainerStorage transferStorage() {
        TransferContainer container = owner.getAttachedOrCreate(TRANSFER_CONTAINER);
        container.bind(owner);
        return container.transferStorage();
    }

    @Override
    public int getContainerSize() {
        return COUNT_SLOTS_TOTAL;
    }

    @Override
    public boolean isEmpty() {
        return storage().isEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return storage().getItem(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }
        return removeItemNoUpdate(slot);
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        ItemStack stack = getItem(slot);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        setItem(slot, ItemStack.EMPTY);
        return stack;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !isItemValid(slot, stack)) {
            return;
        }
        owner.setAttached(ChiseledArmorSlotsStorage.TYPE, storage().withItem(slot, stack));
    }

    public void setEditedItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && !matchesArmorType(slot, stack)) {
            return;
        }
        owner.setAttached(ChiseledArmorSlotsStorage.TYPE, storage().withItem(slot, stack));
    }

    @Override
    public void setChanged() {
        owner.setAttached(ChiseledArmorSlotsStorage.TYPE, storage().copy());
    }

    @Override
    public boolean stillValid(Player player) {
        return player == owner;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return isItemValid(slot, stack);
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public int getMaxStackSize(ItemStack stack) {
        return 1;
    }

    @Override
    public void clearContent() {
        if (!isEmpty()) {
            owner.setAttached(ChiseledArmorSlotsStorage.TYPE, new ChiseledArmorSlotsStorage());
        }
    }

    @Override
    public boolean hasArmor() {
        return !isEmpty();
    }

    @Override
    public boolean hasArmorSet(int indexSet) {
        int start = indexSet * COUNT_TYPES;
        for (int slot = start; slot < start + COUNT_TYPES; slot++) {
            if (!getItem(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasArmorType(int indexType) {
        for (int indexSet = 0; indexSet < COUNT_SETS; indexSet++) {
            if (!getItem(indexSet * COUNT_TYPES + indexType).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public ModelPartConcealer getModelPartConcealer() {
        ModelPartConcealer combined = new ModelPartConcealer();
        for (int slot = 0; slot < COUNT_SLOTS_TOTAL && !combined.isFull(); slot++) {
            CustomData customData = getItem(slot).get(DataComponents.CUSTOM_DATA);
            if (customData != null) {
                combined.merge(ModelPartConcealer.loadFromNBT(customData.copyTag()));
            }
        }
        return combined.isEmpty() ? null : combined;
    }

    @Environment(EnvType.CLIENT)
    public static int findNextArmorSetIndex(int startIndex) {
        int indexNext = startIndex;
        do {
            indexNext = (indexNext + 1) % (COUNT_SETS + 1);
            if (setHasArmor(indexNext)) {
                return indexNext;
            }
        } while (indexNext != startIndex);
        return -1;
    }

    @Environment(EnvType.CLIENT)
    public static boolean setHasArmor(int index) {
        Player player = Minecraft.getInstance().player;
        if (player == null) {
            return false;
        }
        for (ArmorType armorType : ArmorType.values()) {
            if (ItemStackHelper.isChiseledArmorStack(
                    ItemStackHelper.getChiseledArmorStack(player, armorType, index))) {
                return true;
            }
        }
        return false;
    }

    private ChiseledArmorSlotsStorage storage() {
        return owner.getAttachedOrCreate(ChiseledArmorSlotsStorage.TYPE);
    }

    static final class SlotRules {
        private SlotRules() {}

        static boolean matches(int slot, ArmorType armorType) {
            return slot >= 0 && slot < COUNT_SLOTS_TOTAL
                    && armorType.ordinal() == slot % COUNT_TYPES;
        }
    }

    static final class TransferContainer implements Container {
        private final ContainerStorage transferStorage = ContainerStorage.of(this, null);
        private Player owner;
        private ChiseledArmorSlotsStorage sourceAttachment;
        private ChiseledArmorSlotsStorage working;

        void bind(Player owner) {
            this.owner = owner;
            refresh();
        }

        ContainerStorage transferStorage() {
            return transferStorage;
        }

        @Override
        public int getContainerSize() {
            return COUNT_SLOTS_TOTAL;
        }

        @Override
        public boolean isEmpty() {
            refresh();
            return working.isEmpty();
        }

        @Override
        public ItemStack getItem(int slot) {
            refresh();
            return working.getItem(slot);
        }

        @Override
        public ItemStack removeItem(int slot, int amount) {
            if (amount <= 0) {
                return ItemStack.EMPTY;
            }
            ItemStack stack = getItem(slot);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            ItemStack removed = stack.split(amount);
            setItem(slot, stack);
            return removed;
        }

        @Override
        public ItemStack removeItemNoUpdate(int slot) {
            ItemStack stack = getItem(slot);
            if (stack.isEmpty()) {
                return ItemStack.EMPTY;
            }
            setItem(slot, ItemStack.EMPTY);
            return stack;
        }

        @Override
        public void setItem(int slot, ItemStack stack) {
            refresh();
            if (stack.isEmpty() || matchesArmorType(slot, stack)) {
                working.setItem(slot, stack);
            }
        }

        @Override
        public void setChanged() {
            ChiseledArmorSlotsStorage published = working.copy();
            owner.setAttached(ChiseledArmorSlotsStorage.TYPE, published);
            sourceAttachment = published;
            working = published.copy();
        }

        @Override
        public boolean stillValid(Player player) {
            return player == owner;
        }

        @Override
        public boolean canPlaceItem(int slot, ItemStack stack) {
            return isItemValidForSlot(slot, stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        @Override
        public int getMaxStackSize(ItemStack stack) {
            return 1;
        }

        @Override
        public void clearContent() {
            refresh();
            for (int slot = 0; slot < COUNT_SLOTS_TOTAL; slot++) {
                working.setItem(slot, ItemStack.EMPTY);
            }
        }

        private void refresh() {
            ChiseledArmorSlotsStorage attached = owner.getAttachedOrCreate(ChiseledArmorSlotsStorage.TYPE);
            if (attached != sourceAttachment) {
                sourceAttachment = attached;
                working = attached.copy();
            }
        }
    }
}
