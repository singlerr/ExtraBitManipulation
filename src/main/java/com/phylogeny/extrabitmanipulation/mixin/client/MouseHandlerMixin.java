package com.phylogeny.extrabitmanipulation.mixin.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.phylogeny.extrabitmanipulation.client.ClientEventHandler;
import com.phylogeny.extrabitmanipulation.client.GuiHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Supplies the cancellable in-game mouse callback that Fabric API does not expose. */
@Mixin(MouseHandler.class)
public abstract class MouseHandlerMixin
{
	@Inject(method = "onButton(JLnet/minecraft/client/input/MouseButtonInfo;I)V",
			at = @At("HEAD"), cancellable = true)
	private void extrabitmanipulation$onButton(long window, MouseButtonInfo button,
			int action, CallbackInfo callback)
	{
		if (ClientEventHandler.handleMouseButton(button.button(), action != InputConstants.RELEASE))
			callback.cancel();
	}

	@Inject(method = "onScroll(JDD)V", at = @At("HEAD"), cancellable = true)
	private void extrabitmanipulation$onScroll(long window, double horizontal,
			double vertical, CallbackInfo callback)
	{
		if (Minecraft.getInstance().gui.screen() != null)
		{
			GuiHelper.recordScroll(vertical);
			return;
		}
		if (ClientEventHandler.handleMouseScroll(vertical))
			callback.cancel();
	}
}
