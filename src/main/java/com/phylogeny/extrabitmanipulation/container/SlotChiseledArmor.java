package com.phylogeny.extrabitmanipulation.container;

import com.phylogeny.extrabitmanipulation.armor.capability.IChiseledArmorSlotsHandler;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public final class SlotChiseledArmor extends Slot {
    private final IChiseledArmorSlotsHandler armorSlots;
    private final int armorSlot;
    private boolean disabled;

    public SlotChiseledArmor(
            IChiseledArmorSlotsHandler armorSlots, int index, int xPosition, int yPosition) {
        super(armorSlots, index, xPosition, yPosition);
        this.armorSlots = armorSlots;
        this.armorSlot = index;
    }

    public void setDisabled(boolean disabled) {
        this.disabled = disabled;
    }

    @Override
    public boolean hasItem() {
        return !disabled && super.hasItem();
    }

    @Override
    public boolean mayPlace(ItemStack stack) {
        return !disabled && armorSlots.isItemValid(armorSlot, stack);
    }

    @Override
    public boolean mayPickup(Player player) {
        return !disabled && super.mayPickup(player);
    }

    @Override
    public boolean isActive() {
        return !disabled;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public Identifier getNoItemIcon() {
        return switch (armorSlot % 4) {
            case 0 -> InventoryMenu.EMPTY_ARMOR_SLOT_HELMET;
            case 1 -> InventoryMenu.EMPTY_ARMOR_SLOT_CHESTPLATE;
            case 2 -> InventoryMenu.EMPTY_ARMOR_SLOT_LEGGINGS;
            default -> InventoryMenu.EMPTY_ARMOR_SLOT_BOOTS;
        };
    }
}
