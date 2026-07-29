package com.phylogeny.extrabitmanipulation.container;

import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

public class ContainerPlayerInventory extends AbstractContainerMenu {
    protected final Inventory playerInventory;

    public ContainerPlayerInventory(int containerId, Inventory playerInventory) {
        this(MenusExtraBitManipulation.CHISELED_ARMOR, containerId, playerInventory, 57, 148);
    }

    protected ContainerPlayerInventory(
            MenuType<?> menuType, int containerId, Inventory playerInventory, int startX, int startY) {
        super(menuType, containerId);
        this.playerInventory = playerInventory;

        for (int slot = 0; slot < 9; slot++) {
            addSlot(new Slot(playerInventory, slot, startX + slot * 18, startY + 58));
        }
        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 9; column++) {
                addSlot(new Slot(
                        playerInventory,
                        column + row * 9 + 9,
                        startX + column * 18,
                        startY + row * 18));
            }
        }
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
        if (index < 9 ? !moveItemStackTo(stack, 9, 36, false) : !moveItemStackTo(stack, 0, 9, true)) {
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
}
