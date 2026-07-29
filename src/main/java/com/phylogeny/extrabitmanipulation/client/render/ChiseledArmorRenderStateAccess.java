package com.phylogeny.extrabitmanipulation.client.render;

import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public interface ChiseledArmorRenderStateAccess
{
	void extrabitmanipulation$captureArmor(LivingEntity entity);

	LivingEntity extrabitmanipulation$getArmorOwner();

	ItemStack extrabitmanipulation$getEquipment(EquipmentSlot slot);

	List<ItemStack> extrabitmanipulation$getVanityArmor();

	ModelPartConcealer extrabitmanipulation$getModelPartConcealer();
}
