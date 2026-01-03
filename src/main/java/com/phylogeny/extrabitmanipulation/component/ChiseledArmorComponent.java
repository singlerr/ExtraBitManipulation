package com.phylogeny.extrabitmanipulation.component;

import dev.onyxstudios.cca.api.v3.component.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

/**
 * Cardinal Component for chiseled armor slots
 * 
 * Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public interface ChiseledArmorComponent extends Component {

    /**
     * 모든 슬롯을 플레이어와 동기화
     */
    void syncAllSlots(Player player);

    /**
     * 모든 슬롯을 dirty로 표시
     */
    void markAllSlotsDirty();

    /**
     * 특정 슬롯을 dirty로 표시
     */
    void markSlotDirty(int index);

    /**
     * 슬롯 내용 변경 시 호출
     */
    void onContentsChanged(int slot);

    /**
     * 갑옷 착용 여부
     */
    boolean hasArmor();

    /**
     * 특정 세트의 갑옷 착용 여부
     */
    boolean hasArmorSet(int indexSet);

    /**
     * 특정 타입의 갑옷 착용 여부
     */
    boolean hasArmorType(int indexType);

    /**
     * 슬롯 개수 가져오기
     */
    int getSlots();

    /**
     * 슬롯에서 아이템 가져오기
     */
    ItemStack getStackInSlot(int slot);

    /**
     * 슬롯에 아이템 설정
     */
    void setStackInSlot(int slot, ItemStack stack);

    /**
     * Container로 변환 (GUI용)
     */
    Container asContainer();

    // Component 인터페이스 기본 메서드
    @Override
    void readFromNbt(CompoundTag tag);

    @Override
    void writeToNbt(CompoundTag tag);
}
