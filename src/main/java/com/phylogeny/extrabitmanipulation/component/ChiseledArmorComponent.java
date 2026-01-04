package com.phylogeny.extrabitmanipulation.component;

import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import dev.onyxstudios.cca.api.v3.component.Component;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * Cardinal Component for chiseled armor slots
 * 
 * Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public interface ChiseledArmorComponent extends Component {

    // ========== 상수 ==========
    int COUNT_TYPES = 4; // helmet, chestplate, leggings, boots

    // ========== 기본 슬롯 조작 ==========
    int getSlots();

    ItemStack getStackInSlot(int slot);

    void setStackInSlot(int slot, ItemStack stack);

    ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

    ItemStack extractItem(int slot, int amount, boolean simulate);

    int getSlotLimit(int slot);

    boolean isItemValid(int slot, ItemStack stack);

    // ========== 상태 확인 ==========
    boolean hasArmor();

    boolean hasArmorSet(int indexSet);

    boolean hasArmorType(int indexType);

    // ========== 동기화 및 갱신 ==========
    void syncAllSlots(Player player);

    void markAllSlotsDirty();

    void markSlotDirty(int index);

    void onContentsChanged(int slot);

    // ========== 기능 ==========
    ModelPartConcealer getAndApplyModelPartConcealer(HumanoidModel<?> model);

    Container asContainer();

    // ========== Handler 호환성 ==========
    /**
     * IChiseledArmorSlotsHandler 인터페이스로 반환 (호환성)
     * Component 자체가 핸들러 역할을 하므로 null 반환 또는 어댑터 사용
     */
    com.phylogeny.extrabitmanipulation.armor.capability.IChiseledArmorSlotsHandler getHandler();

    // ========== Component 메서드 ==========
    @Override
    void readFromNbt(CompoundTag tag);

    @Override
    void writeToNbt(CompoundTag tag);
}
