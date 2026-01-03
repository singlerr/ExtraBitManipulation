package com.phylogeny.extrabitmanipulation.container;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * ContainerPlayerInventory - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 플레이어 인벤토리 컨테이너 (Screen Handler)
 */
public class ContainerPlayerInventory extends AbstractContainerMenu {

	protected final Player player;

	public ContainerPlayerInventory(@Nullable MenuType<?> menuType, int containerId, Player player, int startX,
			int startY) {
		super(menuType, containerId);
		this.player = player;

		Inventory inventory = player.getInventory();

		// 핫바 슬롯 (0-8)
		for (int i = 0; i < 9; ++i) {
			addSlot(new Slot(inventory, i, startX + i * 18, startY + 58));
		}

		// 메인 인벤토리 슬롯 (9-35)
		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				addSlot(new Slot(inventory, col + row * 9 + 9, startX + col * 18, startY + row * 18));
			}
		}
	}

	@Override
	public boolean stillValid(Player player) {
		return true;
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);

		if (slot != null && slot.hasItem()) {
			ItemStack slotStack = slot.getItem();
			result = slotStack.copy();

			if (index < 9) {
				// 핫바에서 메인 인벤토리로
				if (!moveItemStackTo(slotStack, 9, 36, false)) {
					return ItemStack.EMPTY;
				}
			} else {
				// 메인 인벤토리에서 핫바로
				if (!moveItemStackTo(slotStack, 0, 9, true)) {
					return ItemStack.EMPTY;
				}
			}

			if (slotStack.isEmpty()) {
				slot.set(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}

		return result;
	}
}