package com.phylogeny.extrabitmanipulation.mixin.client;

import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.client.render.ChiseledArmorRenderStateAccess;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
abstract class LivingEntityRenderStateMixin implements ChiseledArmorRenderStateAccess
{
	@Unique private LivingEntity extrabitmanipulation$armorOwner;
	@Unique private ItemStack extrabitmanipulation$headEquipment = ItemStack.EMPTY;
	@Unique private ItemStack extrabitmanipulation$chestEquipment = ItemStack.EMPTY;
	@Unique private ItemStack extrabitmanipulation$legsEquipment = ItemStack.EMPTY;
	@Unique private ItemStack extrabitmanipulation$feetEquipment = ItemStack.EMPTY;
	@Unique private List<ItemStack> extrabitmanipulation$vanityArmor = List.of();
	@Unique private ModelPartConcealer extrabitmanipulation$modelPartConcealer;

	@Override
	public void extrabitmanipulation$captureArmor(LivingEntity entity)
	{
		extrabitmanipulation$armorOwner = entity;
		extrabitmanipulation$headEquipment = entity.getItemBySlot(EquipmentSlot.HEAD).copy();
		extrabitmanipulation$chestEquipment = entity.getItemBySlot(EquipmentSlot.CHEST).copy();
		extrabitmanipulation$legsEquipment = entity.getItemBySlot(EquipmentSlot.LEGS).copy();
		extrabitmanipulation$feetEquipment = entity.getItemBySlot(EquipmentSlot.FEET).copy();

		if (!(entity instanceof Player player))
		{
			extrabitmanipulation$vanityArmor = List.of();
			extrabitmanipulation$modelPartConcealer = null;
			return;
		}

		ChiseledArmorSlotsHandler slots = ChiseledArmorSlotsHandler.get(player);
		List<ItemStack> vanityArmor = new ArrayList<>(slots.getContainerSize());
		for (int slot = 0; slot < slots.getContainerSize(); slot++)
			vanityArmor.add(slots.getItem(slot).copy());
		extrabitmanipulation$vanityArmor = List.copyOf(vanityArmor);
		extrabitmanipulation$modelPartConcealer = slots.getModelPartConcealer();
	}

	@Override
	public LivingEntity extrabitmanipulation$getArmorOwner()
	{
		return extrabitmanipulation$armorOwner;
	}

	@Override
	public ItemStack extrabitmanipulation$getEquipment(EquipmentSlot slot)
	{
		return switch (slot)
		{
			case HEAD -> extrabitmanipulation$headEquipment;
			case CHEST -> extrabitmanipulation$chestEquipment;
			case LEGS -> extrabitmanipulation$legsEquipment;
			case FEET -> extrabitmanipulation$feetEquipment;
			default -> ItemStack.EMPTY;
		};
	}

	@Override
	public List<ItemStack> extrabitmanipulation$getVanityArmor()
	{
		return extrabitmanipulation$vanityArmor;
	}

	@Override
	public ModelPartConcealer extrabitmanipulation$getModelPartConcealer()
	{
		return extrabitmanipulation$modelPartConcealer;
	}
}
