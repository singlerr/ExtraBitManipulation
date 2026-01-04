package com.phylogeny.extrabitmanipulation.item;

import net.minecraft.world.item.Item;

/**
 * Extra Bit Manipulation 아이템 베이스 클래스
 * 
 * Forge ItemExtraBitManipulationBase를 1.20.4 Fabric으로 포팅
 */
public class ItemExtraBitManipulationBase extends Item {

	public ItemExtraBitManipulationBase(Item.Properties settings) {
		super(settings);
	}

	public ItemExtraBitManipulationBase() {
		this(new Item.Properties());
	}
}
