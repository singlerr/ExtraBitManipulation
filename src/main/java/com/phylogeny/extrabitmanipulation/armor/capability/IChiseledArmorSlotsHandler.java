package com.phylogeny.extrabitmanipulation.armor.capability;

import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * IChiseledArmorSlotsHandler - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Chiseled Armor 슬롯 핸들러 인터페이스
 */
public interface IChiseledArmorSlotsHandler {

	/**
	 * 슬롯 수
	 */
	int getSlots();

	/**
	 * 슬롯의 아이템 가져오기
	 */
	ItemStack getStackInSlot(int slot);

	/**
	 * 슬롯에 아이템 설정
	 */
	void setStackInSlot(int slot, ItemStack stack);

	/**
	 * 아이템 삽입
	 */
	ItemStack insertItem(int slot, ItemStack stack, boolean simulate);

	/**
	 * 아이템 추출
	 */
	ItemStack extractItem(int slot, int amount, boolean simulate);

	/**
	 * 슬롯 최대 용량
	 */
	int getSlotLimit(int slot);

	/**
	 * 아이템이 슬롯에 유효한지
	 */
	boolean isItemValid(int slot, ItemStack stack);

	/**
	 * 모든 슬롯 동기화
	 */
	void syncAllSlots(Player player);

	/**
	 * 모든 슬롯 변경됨으로 표시
	 */
	void markAllSlotsDirty();

	/**
	 * 특정 슬롯 변경됨으로 표시
	 */
	void markSlotDirty(int index);

	/**
	 * 슬롯 내용 변경 처리
	 */
	void onContentsChanged(int slot);

	/**
	 * 갑옷 보유 여부
	 */
	boolean hasArmor();

	/**
	 * 특정 세트 인덱스에 갑옷 보유 여부
	 */
	boolean hasArmorSet(int indexSet);

	/**
	 * 특정 타입에 갑옷 보유 여부
	 */
	boolean hasArmorType(int indexType);

	/**
	 * 모델 파트 숨김 처리 및 적용
	 */
	ModelPartConcealer getAndApplyModelPartConcealer(HumanoidModel<?> model);
}