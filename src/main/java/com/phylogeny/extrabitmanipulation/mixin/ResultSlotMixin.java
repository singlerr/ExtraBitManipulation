package com.phylogeny.extrabitmanipulation.mixin;

import com.phylogeny.extrabitmanipulation.recipe.RecipeChiseledArmor;
import net.minecraft.core.NonNullList;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ResultSlot.class)
abstract class ResultSlotMixin
{
	@Shadow @Final private Player player;

	@Inject(method = "getRemainingItems", at = @At("HEAD"))
	private void ebm$beginRecipeRemainder(CraftingInput input, Level level,
			CallbackInfoReturnable<NonNullList<ItemStack>> callback)
	{
		if (level instanceof ServerLevel serverLevel)
			RecipeChiseledArmor.beginCrafting(serverLevel, player instanceof ServerPlayer serverPlayer ? serverPlayer : null);
	}

	@Inject(method = "getRemainingItems", at = @At("RETURN"))
	private void ebm$endRecipeRemainder(CraftingInput input, Level level,
			CallbackInfoReturnable<NonNullList<ItemStack>> callback)
	{
		RecipeChiseledArmor.endCrafting();
	}
}
