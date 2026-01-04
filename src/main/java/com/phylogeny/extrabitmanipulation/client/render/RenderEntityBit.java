package com.phylogeny.extrabitmanipulation.client.render;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;

import com.phylogeny.extrabitmanipulation.entity.EntityBit;

public class RenderEntityBit extends EntityRenderer<EntityBit> {

	private final ItemRenderer itemRenderer;

	public RenderEntityBit(EntityRendererProvider.Context context) {
		super(context);
		this.itemRenderer = Minecraft.getInstance().getItemRenderer();
	}

	@Override
	public void render(EntityBit entity, float entityYaw, float partialTicks, PoseStack poseStack,
			MultiBufferSource bufferSource, int packedLight) {
		if (entity.getBitStack() != null && !entity.getBitStack().isEmpty()) {
			poseStack.pushPose();
			// No special outline mode in modern MC - handled differently if needed
			poseStack.translate(0, 0.25, 0);
			poseStack.mulPose(Axis.YP.rotationDegrees(entityYaw));

			itemRenderer.renderStatic(entity.getBitStack(), ItemDisplayContext.GROUND, packedLight,
					OverlayTexture.NO_OVERLAY, poseStack, bufferSource, entity.level(), entity.getId());

			poseStack.popPose();
		}
		super.render(entity, entityYaw, partialTicks, poseStack, bufferSource, packedLight);
	}

	@Override
	@Nullable
	public ResourceLocation getTextureLocation(EntityBit entity) {
		return null;
	}
}