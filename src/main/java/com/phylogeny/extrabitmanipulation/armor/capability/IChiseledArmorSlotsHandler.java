package com.phylogeny.extrabitmanipulation.armor.capability;

import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;

public interface IChiseledArmorSlotsHandler extends Container {
    ContainerStorage transferStorage();

    boolean isItemValid(int slot, ItemStack stack);

    boolean hasArmor();

    boolean hasArmorSet(int indexSet);

    boolean hasArmorType(int indexType);

    ModelPartConcealer getModelPartConcealer();
}
