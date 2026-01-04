package com.phylogeny.extrabitmanipulation.component;

import java.util.Collection;

import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.network.payload.ArmorPayloads;

import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * ChiseledArmorComponent implementation
 * 
 * Logic ported from ChiseledArmorSlotsHandler
 */
public class ChiseledArmorComponentImpl extends SimpleContainer implements ChiseledArmorComponent {

    public static final int COUNT_TYPES = 4;
    public static final int COUNT_SETS = 4;
    public static final int COUNT_SLOTS_TOTAL = COUNT_TYPES * COUNT_SETS;

    private boolean[] syncedSlots;
    private boolean[] hasArmorSet;
    private boolean[] hasArmorType;
    private boolean hasArmor;
    private ModelPartConcealer modelPartConcealer;

    public ChiseledArmorComponentImpl() {
        super(COUNT_SLOTS_TOTAL);
        syncedSlots = new boolean[COUNT_SLOTS_TOTAL];
        hasArmorSet = new boolean[COUNT_SETS];
        hasArmorType = new boolean[COUNT_TYPES];
    }

    @Override
    public int getSlots() {
        return getContainerSize();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return getItem(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        setItem(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty() || !isItemValid(slot, stack)) {
            return stack;
        }

        ItemStack existing = getItem(slot);
        if (!existing.isEmpty()) {
            return stack; // Can't stack
        }

        if (!simulate) {
            setStackInSlot(slot, stack.copy());
        }
        return ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        if (amount <= 0) {
            return ItemStack.EMPTY;
        }

        ItemStack existing = getItem(slot);
        if (existing.isEmpty()) {
            return ItemStack.EMPTY;
        }

        int toExtract = Math.min(amount, existing.getMaxStackSize());
        if (existing.getCount() < toExtract) {
            toExtract = existing.getCount(); // Should be 1 typically
        }

        ItemStack result = existing.copy();
        result.setCount(toExtract);

        if (!simulate) {
            ItemStack remaining = existing.copy();
            remaining.shrink(toExtract);
            if (remaining.isEmpty()) {
                setStackInSlot(slot, ItemStack.EMPTY);
            } else {
                setStackInSlot(slot, remaining);
            }
        }
        return result;
    }

    @Override
    public int getSlotLimit(int slot) {
        return 1;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return ItemStackHelper.isChiseledArmorStack(stack)
                && ((ItemChiseledArmor) stack.getItem()).armorType.ordinal() == slot % COUNT_TYPES
                && ItemStackHelper.isChiseledArmorNotEmpty(stack);
    }

    @Override
    public void syncAllSlots(Player player) {
        if (player.level().isClientSide)
            return;

        for (int i = 0; i < COUNT_SLOTS_TOTAL; i++) {
            if (!syncedSlots[i]) {
                ItemStack stack = getItem(i);
                ArmorPayloads.SyncArmorSlotPayload payload = new ArmorPayloads.SyncArmorSlotPayload(player.getUUID(),
                        stack, i);

                // Send to tracking players
                Collection<ServerPlayer> tracking = PlayerLookup.tracking(player);
                for (ServerPlayer tracker : tracking) {
                    ServerPlayNetworking.send(tracker, payload);
                }
                // Send to self if server player
                if (player instanceof ServerPlayer serverPlayer) {
                    ServerPlayNetworking.send(serverPlayer, payload);
                }

                syncedSlots[i] = true;
            }
        }
    }

    @Override
    public void markAllSlotsDirty() {
        syncedSlots = new boolean[COUNT_SLOTS_TOTAL];
    }

    @Override
    public void markSlotDirty(int index) {
        if (index >= 0 && index < COUNT_SLOTS_TOTAL) {
            syncedSlots[index] = false;
        }
    }

    @Override
    public void onContentsChanged(int slot) {
        markSlotDirty(slot);

        // Armor set check
        int setIndex = slot / COUNT_TYPES;
        hasArmorSet[setIndex] = false;
        int start = setIndex * COUNT_TYPES;
        for (int i = start; i < start + COUNT_TYPES; i++) {
            if (!getItem(i).isEmpty()) {
                hasArmorSet[setIndex] = true;
                break;
            }
        }

        // Total armor check
        hasArmor = false;
        for (boolean setHasArmor : hasArmorSet) {
            if (setHasArmor) {
                hasArmor = true;
                break;
            }
        }

        // Armor type check
        int typeIndex = slot % COUNT_TYPES;
        hasArmorType[typeIndex] = !getItem(typeIndex).isEmpty();

        // ModelPartConcealer update
        ModelPartConcealer newConcealer = new ModelPartConcealer();
        for (int i = 0; i < COUNT_SLOTS_TOTAL && !newConcealer.isFull(); i++) {
            ItemStack stack = getItem(i);
            CompoundTag nbt = stack.getTag();
            if (nbt != null) {
                newConcealer.merge(ModelPartConcealer.loadFromNBT(nbt));
            }
        }
        this.modelPartConcealer = !newConcealer.isEmpty() ? newConcealer : null;
    }

    // Overriding SimpleContainer's setItem to hook logic
    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= COUNT_SLOTS_TOTAL)
            return;
        super.setItem(slot, stack);
        onContentsChanged(slot);
    }

    // Also hook removeItem etc if needed, but SimpleContainer usually calls
    // setChanged/setItem
    // SimpleContainer.removeItem calls setItem, so we are good.

    @Override
    public boolean hasArmor() {
        return hasArmor;
    }

    @Override
    public boolean hasArmorSet(int indexSet) {
        return indexSet >= 0 && indexSet < COUNT_SETS && hasArmorSet[indexSet];
    }

    @Override
    public boolean hasArmorType(int indexType) {
        return indexType >= 0 && indexType < COUNT_TYPES && hasArmorType[indexType];
    }

    @Override
    public ModelPartConcealer getAndApplyModelPartConcealer(HumanoidModel<?> model) {
        return modelPartConcealer == null ? null : modelPartConcealer.copy().applyToModel(model);
    }

    @Override
    public Container asContainer() {
        return this;
    }

    @Override
    public com.phylogeny.extrabitmanipulation.armor.capability.IChiseledArmorSlotsHandler getHandler() {
        // Component 자체가 IChiseledArmorSlotsHandler와 유사한 기능을 제공
        // 직접 반환 (ChiseledArmorComponentImpl이 IChiseledArmorSlotsHandler를 구현하도록 변경 가능)
        // 여기서는 간단히 래핑 객체를 반환
        final ChiseledArmorComponentImpl self = this;
        return new com.phylogeny.extrabitmanipulation.armor.capability.IChiseledArmorSlotsHandler() {
            @Override public int getSlots() { return self.getSlots(); }
            @Override public ItemStack getStackInSlot(int slot) { return self.getStackInSlot(slot); }
            @Override public void setStackInSlot(int slot, ItemStack stack) { self.setStackInSlot(slot, stack); }
            @Override public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) { return self.insertItem(slot, stack, simulate); }
            @Override public ItemStack extractItem(int slot, int amount, boolean simulate) { return self.extractItem(slot, amount, simulate); }
            @Override public int getSlotLimit(int slot) { return self.getSlotLimit(slot); }
            @Override public boolean isItemValid(int slot, ItemStack stack) { return self.isItemValid(slot, stack); }
            @Override public void syncAllSlots(Player player) { self.syncAllSlots(player); }
            @Override public void markAllSlotsDirty() { self.markAllSlotsDirty(); }
            @Override public void markSlotDirty(int index) { self.markSlotDirty(index); }
            @Override public void onContentsChanged(int slot) { self.onContentsChanged(slot); }
            @Override public boolean hasArmor() { return self.hasArmor(); }
            @Override public boolean hasArmorSet(int indexSet) { return self.hasArmorSet(indexSet); }
            @Override public boolean hasArmorType(int indexType) { return self.hasArmorType(indexType); }
            @Override public ModelPartConcealer getAndApplyModelPartConcealer(HumanoidModel<?> model) { return self.getAndApplyModelPartConcealer(model); }
        };
    }

    // ========== Component / NBT ==========

    @Override
    public void readFromNbt(CompoundTag nbt) {
        ListTag stackList = nbt.getList("Stacks", Tag.TAG_COMPOUND);
        for (int i = 0; i < Math.min(stackList.size(), COUNT_SLOTS_TOTAL); i++) {
            super.setItem(i, ItemStack.of(stackList.getCompound(i)));
        }
        // Update state after load
        for (int i = 0; i < COUNT_SLOTS_TOTAL; i++) {
            onContentsChanged(i);
        }
    }

    @Override
    public void writeToNbt(CompoundTag nbt) {
        ListTag stackList = new ListTag();
        for (int i = 0; i < COUNT_SLOTS_TOTAL; i++) {
            CompoundTag stackTag = new CompoundTag();
            getItem(i).save(stackTag);
            stackList.add(stackTag);
        }
        nbt.put("Stacks", stackList);
    }

    // Helper statics from original handler (moved here or utility?)
    // findNextArmorSetIndex and setHasArmor were static in Handler
    // They rely on Client logic mostly. I'll keep them here as statics for now,
    // adapting usage.

    public static int findNextArmorSetIndex(int startIndex) {
        int indexNext = startIndex;
        do {
            indexNext = (indexNext + 1) % (COUNT_TYPES + 1);
            if (setHasArmor(indexNext)) {
                return indexNext;
            }
        } while (indexNext != startIndex);
        return -1;
    }

    public static boolean setHasArmor(int index) {
        // Warning: accessing ClientHelper (client-only)
        if (FabricLoader.getInstance().getEnvironmentType() != EnvType.CLIENT)
            return false;

        Player player = ClientHelper.getPlayer();
        if (player == null)
            return false;

        for (ArmorType armorType : ArmorType.values()) {
            if (ItemStackHelper.isChiseledArmorStack(ItemStackHelper.getChiseledArmorStack(player, armorType.ordinal(), index))) {
                return true;
            }
        }
        return false;
    }
}
