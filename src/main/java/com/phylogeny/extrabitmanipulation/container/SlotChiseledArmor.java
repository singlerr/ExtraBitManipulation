package com.phylogeny.extrabitmanipulation.container;

import com.phylogeny.extrabitmanipulation.component.ChiseledArmorComponent;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * SlotChiseledArmor - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Chiseled Armor 전용 슬롯
 */
public class SlotChiseledArmor extends Slot {

	private final int slotIndex;
	private final ChiseledArmorComponent armorComponent;
	private boolean disabled;

	public SlotChiseledArmor(Container container, ChiseledArmorComponent armorComponent, int index, int x, int y) {
		super(container, index, x, y);
		this.slotIndex = index;
		this.armorComponent = armorComponent;
	}

	public void setDisabled(boolean disabled) {
		this.disabled = disabled;
	}

	public boolean isDisabled() {
		return disabled;
	}

	@Override
	public boolean hasItem() {
		return disabled ? false : super.hasItem();
	}

	@Override
	public void setChanged() {
		super.setChanged();
		if (armorComponent != null) {
			armorComponent.markSlotDirty(slotIndex);
		}
	}

	@Override
	public boolean mayPlace(ItemStack stack) {
		if (disabled) {
			return false;
		}
		// Chiseled Armor 아이템만 허용
		return super.mayPlace(stack);
	}
}