package com.phylogeny.extrabitmanipulation.container;

import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ContainerHeldItem extends ContainerPlayerInventory {
    private final int heldSlot;
    private final Item heldItem;

    public ContainerHeldItem(int containerId, Inventory playerInventory) {
        super(MenusExtraBitManipulation.BIT_MAPPING, containerId, playerInventory, 60, 137);
        heldSlot = playerInventory.getSelectedSlot();
        heldItem = playerInventory.getItem(heldSlot).getItem();
    }

    @Override
    public void clicked(int slotId, int button, ContainerInput input, Player player) {
        boolean swapsHeldSlot = input == ContainerInput.SWAP && button == heldSlot;
        if (slotId != heldSlot && !swapsHeldSlot && input != ContainerInput.PICKUP_ALL) {
            super.clicked(slotId, button, input, player);
        }
    }

    @Override
    public boolean stillValid(Player player) {
        ItemStack stack = getHeldStack();
        return super.stillValid(player)
                && playerInventory.getSelectedSlot() == heldSlot
                && !stack.isEmpty()
                && stack.getItem() == heldItem;
    }

    public ItemStack getHeldStack() {
        return playerInventory.getItem(heldSlot);
    }

    public static ItemStack getOpenHeldStack(Player player) {
        return player.containerMenu instanceof ContainerHeldItem menu && menu.stillValid(player)
                ? menu.getHeldStack()
                : ItemStack.EMPTY;
    }
}
