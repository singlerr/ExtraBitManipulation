package com.phylogeny.extrabitmanipulation.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phylogeny.extrabitmanipulation.client.render.ChiseledArmorRenderStateAccess;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import java.util.List;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.HumanoidArmorLayer;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HumanoidArmorLayer.class)
abstract class HumanoidArmorLayerMixin
{
	@Inject(
			method = "submit(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;ILnet/minecraft/client/renderer/entity/state/HumanoidRenderState;FF)V",
			at = @At("HEAD"))
	private void extrabitmanipulation$hideDefaultArmor(PoseStack poseStack, SubmitNodeCollector collector,
			int packedLight, HumanoidRenderState state, float yRot, float xRot, CallbackInfo callback)
	{
		ChiseledArmorRenderStateAccess access = (ChiseledArmorRenderStateAccess) state;
		List<ItemStack> vanityArmor = access.extrabitmanipulation$getVanityArmor();
		if (shouldHide(state.headEquipment, ArmorType.HELMET, vanityArmor))
			state.headEquipment = ItemStack.EMPTY;
		if (shouldHide(state.chestEquipment, ArmorType.CHESTPLATE, vanityArmor))
			state.chestEquipment = ItemStack.EMPTY;
		if (shouldHide(state.legsEquipment, ArmorType.LEGGINGS, vanityArmor))
			state.legsEquipment = ItemStack.EMPTY;
		if (shouldHide(state.feetEquipment, ArmorType.BOOTS, vanityArmor))
			state.feetEquipment = ItemStack.EMPTY;
	}

	private static boolean shouldHide(ItemStack equipped, ArmorType armorType, List<ItemStack> vanityArmor)
	{
		if (armorType.ordinal() < vanityArmor.size() && !vanityArmor.get(armorType.ordinal()).isEmpty())
			return true;
		return equipped.getItem() instanceof ItemChiseledArmor armor && armor.armorType == armorType;
	}
}
