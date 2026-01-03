package com.phylogeny.extrabitmanipulation.container;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * ContainerHeldItem - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 현재 들고 있는 아이템을 보호하는 컨테이너
 */
public class ContainerHeldItem extends ContainerPlayerInventory {

	private final int heldSlot;

	public ContainerHeldItem(@Nullable MenuType<?> menuType, int containerId, Player player, int startX, int startY) {
		super(menuType, containerId, player, startX, startY);
		this.heldSlot = player.getInventory().selected;
	}

	@Override
	public void clicked(int slotId, int button, ClickType clickType, Player player) {
		// 현재 들고 있는 슬롯은 클릭 방지
		if (slotId == heldSlot) {
			return;
		}
		super.clicked(slotId, button, clickType, player);
	}
}