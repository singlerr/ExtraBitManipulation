package com.phylogeny.extrabitmanipulation.mixin.client;

import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.client.render.ChiseledArmorRenderStateAccess;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ModelMovingPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class PlayerModelMixin
{
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("HEAD"))
	private void extrabitmanipulation$restoreHeadVisibility(AvatarRenderState state, CallbackInfo callback)
	{
		// PlayerModel.setupAnim resets every other concealed part, but not the shared head model.
		((PlayerModel) (Object) this).head.visible = true;
	}

	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
	private void extrabitmanipulation$concealModelParts(AvatarRenderState state, CallbackInfo callback)
	{
		ModelPartConcealer concealer = ((ChiseledArmorRenderStateAccess) state)
				.extrabitmanipulation$getModelPartConcealer();
		if (concealer == null)
			return;

		PlayerModel model = (PlayerModel) (Object) this;
		if (concealer.contains(ModelMovingPart.HEAD, false)) model.head.visible = false;
		if (concealer.contains(ModelMovingPart.BODY, false)) model.body.visible = false;
		if (concealer.contains(ModelMovingPart.ARM_RIGHT, false)) model.rightArm.visible = false;
		if (concealer.contains(ModelMovingPart.ARM_LEFT, false)) model.leftArm.visible = false;
		if (concealer.contains(ModelMovingPart.LEG_RIGHT, false)) model.rightLeg.visible = false;
		if (concealer.contains(ModelMovingPart.LEG_LEFT, false)) model.leftLeg.visible = false;

		if (concealer.contains(ModelMovingPart.HEAD, true)) model.hat.visible = false;
		if (concealer.contains(ModelMovingPart.BODY, true)) model.jacket.visible = false;
		if (concealer.contains(ModelMovingPart.ARM_RIGHT, true)) model.rightSleeve.visible = false;
		if (concealer.contains(ModelMovingPart.ARM_LEFT, true)) model.leftSleeve.visible = false;
		if (concealer.contains(ModelMovingPart.LEG_RIGHT, true)) model.rightPants.visible = false;
		if (concealer.contains(ModelMovingPart.LEG_LEFT, true)) model.leftPants.visible = false;
	}
}
