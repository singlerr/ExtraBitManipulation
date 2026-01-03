package com.phylogeny.extrabitmanipulation.component;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;

/**
 * ChiseledArmorComponent 구현
 * 
 * Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public class ChiseledArmorComponentImpl implements ChiseledArmorComponent {

    private static final int SLOT_COUNT = 8; // 갑옷 슬롯 개수
    private final SimpleContainer container;
    private boolean[] dirtySlots;

    public ChiseledArmorComponentImpl() {
        this.container = new SimpleContainer(SLOT_COUNT);
        this.dirtySlots = new boolean[SLOT_COUNT];
    }

    @Override
    public void syncAllSlots(Player player) {
        // TODO: 네트워킹 패킷으로 클라이언트와 동기화
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (dirtySlots[i]) {
                // 패킷 전송
                dirtySlots[i] = false;
            }
        }
    }

    @Override
    public void markAllSlotsDirty() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            dirtySlots[i] = true;
        }
    }

    @Override
    public void markSlotDirty(int index) {
        if (index >= 0 && index < SLOT_COUNT) {
            dirtySlots[index] = true;
        }
    }

    @Override
    public void onContentsChanged(int slot) {
        markSlotDirty(slot);
    }

    @Override
    public boolean hasArmor() {
        for (int i = 0; i < SLOT_COUNT; i++) {
            if (!container.getItem(i).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean hasArmorSet(int indexSet) {
        // TODO: 실제 갑옷 세트 로직 구현
        return false;
    }

    @Override
    public boolean hasArmorType(int indexType) {
        // TODO: 실제 갑옷 타입 로직 구현
        return false;
    }

    @Override
    public int getSlots() {
        return SLOT_COUNT;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return container.getItem(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        container.setItem(slot, stack);
        markSlotDirty(slot);
    }

    @Override
    public Container asContainer() {
        return container;
    }

    @Override
    public void readFromNbt(CompoundTag tag) {
        ListTag listTag = tag.getList("Items", 10);
        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag itemTag = listTag.getCompound(i);
            int slot = itemTag.getByte("Slot") & 255;
            if (slot >= 0 && slot < SLOT_COUNT) {
                container.setItem(slot, ItemStack.of(itemTag));
            }
        }
    }

    @Override
    public void writeToNbt(CompoundTag tag) {
        ListTag listTag = new ListTag();
        for (int i = 0; i < SLOT_COUNT; i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag itemTag = new CompoundTag();
                itemTag.putByte("Slot", (byte) i);
                stack.save(itemTag);
                listTag.add(itemTag);
            }
        }
        tag.put("Items", listTag);
    }
}
