package com.phylogeny.extrabitmanipulation.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

import java.util.List;

/**
 * ItemBitToolBase - 모든 비트 도구의 기본 클래스
 * 
 * Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public abstract class ItemBitToolBase extends Item {

	public ItemBitToolBase(Properties properties) {
		super(properties.stacksTo(1));
	}

	public ItemBitToolBase() {
		this(new Properties());
	}

	/**
	 * NBT 초기화
	 */
	protected void initialize(ItemStack stack) {
		if (!stack.hasTag()) {
			stack.setTag(new CompoundTag());
		}
	}

	/**
	 * 아이템 손상
	 */
	protected void damageItem(ItemStack stack, Player player) {
		// 기본적으로 손상 없음 (내구도 시스템 비활성화)
	}

	/**
	 * 키 정보 추가 (툴팁용)
	 */
	protected void addKeyInformation(List<Component> tooltip, boolean showAdvanced) {
		// 서브클래스에서 오버라이드
	}
}
