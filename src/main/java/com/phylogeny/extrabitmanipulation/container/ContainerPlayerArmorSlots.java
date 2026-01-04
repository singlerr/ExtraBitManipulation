package com.phylogeny.extrabitmanipulation.container;

import com.phylogeny.extrabitmanipulation.component.ChiseledArmorComponent;
import com.phylogeny.extrabitmanipulation.component.ModComponents;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * ContainerPlayerArmorSlots - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 플레이어 갑옷 슬롯 + Chiseled Armor 슬롯 컨테이너
 */
public class ContainerPlayerArmorSlots extends AbstractContainerMenu {

	public static final int COUNT_SETS = 4;
	public static final int COUNT_TYPES = 4;

	private final Player player;
	private final ChiseledArmorComponent armorComponent;

	public ContainerPlayerArmorSlots(@Nullable MenuType<?> menuType, int containerId, Player player) {
		super(menuType, containerId);
		this.player = player;
		this.armorComponent = ModComponents.CHISELED_ARMOR.getNullable(player);

		Inventory inventory = player.getInventory();

		// 메인 인벤토리 슬롯 (9-35)
		for (int row = 0; row < 3; ++row) {
			for (int col = 0; col < 9; ++col) {
				addSlot(new Slot(inventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}

		// 핫바 슬롯 (0-8)
		for (int i = 0; i < 9; ++i) {
			addSlot(new Slot(inventory, i, 8 + i * 18, 142));
		}

		// 갑옷 슬롯 (36-39)
		for (int i = 0; i < 4; ++i) {
			final EquipmentSlot equipmentSlot = EquipmentSlot.values()[5 - i];
			addSlot(new Slot(inventory, 36 + (3 - i), 8, 8 + i * 18) {
				@Override
				public int getMaxStackSize() {
					return 1;
				}

				@Override
				public boolean mayPlace(ItemStack stack) {
					return Mob.getEquipmentSlotForItem(stack) == equipmentSlot;
				}
			});
		}

		// Chiseled Armor 슬롯
		if (armorComponent != null) {
			SimpleContainer armorContainer = new SimpleContainer(COUNT_SETS * COUNT_TYPES);
			for (int set = 0; set < COUNT_SETS; set++) {
				for (int type = 0; type < COUNT_TYPES; type++) {
					int slotIndex = set * COUNT_TYPES + type;
					int x = 77 + 18 * set + (set == 0 ? 0 : 21);
					int y = 8 + type * 18;
					addSlot(new SlotChiseledArmor(armorContainer, armorComponent, slotIndex, x, y));
				}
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

		if (slot == null || !slot.hasItem()) {
			return result;
		}

		ItemStack slotStack = slot.getItem();
		result = slotStack.copy();

		int inventoryStart = 0;
		int inventoryEnd = 36;
		int armorStart = 36;
		int armorEnd = 40;
		int chiseledArmorStart = 40;
		int chiseledArmorEnd = 40 + COUNT_SETS * COUNT_TYPES;

		if (index >= inventoryStart && index < armorEnd) {
			// 인벤토리/갑옷에서 -> Chiseled Armor 슬롯으로
			if (armorComponent != null && isValidArmorItem(slotStack)) {
				if (!moveItemStackTo(slotStack, chiseledArmorStart, chiseledArmorEnd, false)) {
					return ItemStack.EMPTY;
				}
			}
		} else if (index >= chiseledArmorStart && index < chiseledArmorEnd) {
			// Chiseled Armor에서 -> 인벤토리로
			if (!moveItemStackTo(slotStack, inventoryStart, inventoryEnd, false)) {
				return ItemStack.EMPTY;
			}
		}

		if (slotStack.isEmpty()) {
			slot.set(ItemStack.EMPTY);
		} else {
			slot.setChanged();
		}

		slot.onTake(player, slotStack);
		return result;
	}

	/**
	 * 유효한 갑옷 아이템인지 확인 - ChiseledArmor 아이템만 허용
	 */
	private boolean isValidArmorItem(ItemStack stack) {
		if (stack.isEmpty()) {
			return false;
		}
		// ChiseledArmor 아이템인지 확인
		return stack.getItem() instanceof com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
	}

	/**
	 * 비활성화된 슬롯 (크래프팅 슬롯 대체용)
	 */
	public static class SlotNull extends Slot {

		public SlotNull() {
			super(new SimpleContainer(1), 0, -10000, -10000);
		}

		@Override
		public boolean mayPickup(Player player) {
			return false;
		}

		@Override
		public boolean isActive() {
			return false;
		}

		@Override
		public boolean mayPlace(ItemStack stack) {
			return false;
		}
	}
}