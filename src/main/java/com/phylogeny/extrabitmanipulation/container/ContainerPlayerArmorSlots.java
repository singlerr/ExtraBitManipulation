package com.phylogeny.extrabitmanipulation.container;

import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.armor.capability.IChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import net.minecraft.resources.Identifier;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ArmorSlot;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class ContainerPlayerArmorSlots extends AbstractContainerMenu {
    public static final int CUSTOM_SLOT_START = 46;

    private final SimpleContainer disabledCrafting = new SimpleContainer(5);
    private final Inventory playerInventory;

    public ContainerPlayerArmorSlots(int containerId, Inventory playerInventory) {
        super(MenusExtraBitManipulation.CHISELED_ARMOR_SLOTS, containerId);
        this.playerInventory = playerInventory;
        Player player = playerInventory.player;

        for (int slot = 0; slot < 5; slot++) {
            addSlot(new DisabledSlot(disabledCrafting, slot));
        }

        addArmorSlot(playerInventory, player, EquipmentSlot.HEAD, 39, 8, 8, InventoryMenu.EMPTY_ARMOR_SLOT_HELMET);
        addArmorSlot(
                playerInventory, player, EquipmentSlot.CHEST, 38, 8, 26, InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE);
        addArmorSlot(
                playerInventory, player, EquipmentSlot.LEGS, 37, 8, 44, InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS);
        addArmorSlot(
                playerInventory, player, EquipmentSlot.FEET, 36, 8, 62, InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS);

        addStandardInventorySlots(playerInventory, 8, 84);
        addSlot(new OffhandSlot(playerInventory, 40, 95, 62, player));

        IChiseledArmorSlotsHandler armorSlots = ChiseledArmorSlotsHandler.get(player);
        for (int set = 0; set < ChiseledArmorSlotsHandler.COUNT_SETS; set++) {
            for (int type = 0; type < ChiseledArmorSlotsHandler.COUNT_TYPES; type++) {
                addSlot(new SlotChiseledArmor(
                        armorSlots,
                        set * ChiseledArmorSlotsHandler.COUNT_TYPES + type,
                        77 + 18 * set + (set == 0 ? 0 : 21),
                        8 + type * 18));
            }
        }
    }

    private void addArmorSlot(
            Inventory inventory,
            Player player,
            EquipmentSlot equipmentSlot,
            int inventorySlot,
            int x,
            int y,
            Identifier emptyIcon) {
        addSlot(new ArmorSlot(inventory, player, equipmentSlot, inventorySlot, x, y, emptyIcon));
    }

    @Override
    public boolean stillValid(Player player) {
        return player == playerInventory.player;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = slots.get(index);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }

        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();
        boolean moved;

        if (index >= CUSTOM_SLOT_START) {
            moved = moveItemStackTo(stack, 9, 45, false);
        } else if (index >= 9 && index < 45) {
            moved = stack.getItem() instanceof ItemChiseledArmor armor
                    && moveToChiseledArmorSlot(stack, armor.armorType.ordinal());
            if (!moved) {
                moved = moveFromPlayerInventory(player, stack, index);
            }
        } else if (index >= 5 && index < 9 || index == 45) {
            moved = moveItemStackTo(stack, 9, 45, false);
        } else {
            return ItemStack.EMPTY;
        }

        if (!moved) {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY, original);
        } else {
            slot.setChanged();
        }
        if (stack.getCount() == original.getCount()) {
            return ItemStack.EMPTY;
        }
        slot.onTake(player, stack);
        return original;
    }

    private boolean moveToChiseledArmorSlot(ItemStack stack, int armorType) {
        for (int set = 0; set < ChiseledArmorSlotsHandler.COUNT_SETS; set++) {
            int target = CUSTOM_SLOT_START + set * ChiseledArmorSlotsHandler.COUNT_TYPES + armorType;
            if (moveItemStackTo(stack, target, target + 1, false)) {
                return true;
            }
        }
        return false;
    }

    private boolean moveFromPlayerInventory(Player player, ItemStack stack, int index) {
        EquipmentSlot equipmentSlot = player.getEquipmentSlotForItem(stack);
        if (equipmentSlot.getType() == EquipmentSlot.Type.HUMANOID_ARMOR) {
            int target = 8 - equipmentSlot.getIndex();
            if (!slots.get(target).hasItem() && moveItemStackTo(stack, target, target + 1, false)) {
                return true;
            }
        } else if (equipmentSlot == EquipmentSlot.OFFHAND
                && !slots.get(45).hasItem()
                && moveItemStackTo(stack, 45, 46, false)) {
            return true;
        }

        return index < 36
                ? moveItemStackTo(stack, 36, 45, false)
                : moveItemStackTo(stack, 9, 36, false);
    }

    private static final class DisabledSlot extends Slot {
        private DisabledSlot(SimpleContainer container, int index) {
            super(container, index, -10000, -10000);
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean isActive() {
            return false;
        }
    }

    private static final class OffhandSlot extends Slot {
        private final Player player;

        private OffhandSlot(Inventory inventory, int inventorySlot, int x, int y, Player player) {
            super(inventory, inventorySlot, x, y);
            this.player = player;
        }

        @Override
        public void setByPlayer(ItemStack stack, ItemStack previousStack) {
            player.onEquipItem(EquipmentSlot.OFFHAND, previousStack, stack);
            super.setByPlayer(stack, previousStack);
        }

        @Override
        public Identifier getNoItemIcon() {
            return InventoryMenu.EMPTY_ARMOR_SLOT_SHIELD;
        }
    }
}
