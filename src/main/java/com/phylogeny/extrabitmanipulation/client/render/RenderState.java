package com.phylogeny.extrabitmanipulation.client.render;

import java.util.List;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.reference.Reference;

public class RenderState {
	private static final ResourceLocation RES_ITEM_GLINT = new ResourceLocation(
			"textures/misc/enchanted_item_glint.png");

	public static void renderStateIntoGUI(GuiGraphics graphics, final BlockState state, int x, int y) {
		BlockModelShaper blockModelShaper = ClientHelper.getBlockModelShapes();
		BakedModel model = blockModelShaper.getBlockModel(state);
		boolean emptyModel;
		try {
			boolean missingModel = isMissingModel(blockModelShaper, model);
			emptyModel = missingModel || model.getQuads(state, null, Minecraft.getInstance().level.random).isEmpty();
			if (!missingModel && emptyModel) {
				for (Direction direction : Direction.values()) {
					if (!model.getQuads(state, direction, Minecraft.getInstance().level.random).isEmpty()) {
						emptyModel = false;
						break;
					}
				}
			}
		} catch (Exception e) {
			emptyModel = true;
		}

		Block block = state.getBlock();
		ItemStack stack = new ItemStack(block);
		if (isNullItem(block, stack))
			stack = ItemStack.EMPTY;

		boolean isVanillaChest = block == Blocks.CHEST || block == Blocks.ENDER_CHEST
				|| block == Blocks.TRAPPED_CHEST;
		if (!stack.isEmpty() && emptyModel) {
			model = getItemModelWithOverrides(stack);
			if (!isVanillaChest && isMissingModel(blockModelShaper, model)) {
				stack = new ItemStack(block);
				if (isNullItem(block, stack))
					stack = ItemStack.EMPTY;

				if (!stack.isEmpty())
					model = getItemModelWithOverrides(stack);
			}
		}
		boolean renderAsTileEntity = !stack.isEmpty() && (model.isCustomRenderer() || isVanillaChest);
		try {
			renderStateModelIntoGUI(graphics, state, model, stack, renderAsTileEntity, x, y, 0, 0, -1);
		} catch (Throwable throwable) {
			CrashReport crashreport = CrashReport.forThrowable(throwable,
					"Rendering block state in " + Reference.MOD_ID + " bit mapping GUI");
			CrashReportCategory crashreportcategory = crashreport.addCategory("Block state being rendered");
			crashreportcategory.setDetail("Block State", () -> String.valueOf(state));
			if (!stack.isEmpty()) {
				final ItemStack stack2 = stack.copy();
				crashreportcategory.setDetail("State's Item Type", () -> String.valueOf(stack2.getItem()));
				crashreportcategory.setDetail("State's Item NBT", () -> String.valueOf(stack2.getTag()));
				crashreportcategory.setDetail("State's Item Foil", () -> String.valueOf(stack2.hasFoil()));
			}
			throw new ReportedException(crashreport);
		}
	}

	public static BakedModel getItemModelWithOverrides(ItemStack stack) {
		return Minecraft.getInstance().getItemRenderer().getModel(stack, null, ClientHelper.getPlayer(), 0);
	}

	private static boolean isNullItem(final Block block, ItemStack stack) {
		return stack.isEmpty() || block == Blocks.BARRIER;
	}

	private static boolean isMissingModel(BlockModelShaper blockModelShaper, BakedModel model) {
		return model.equals(Minecraft.getInstance().getModelManager().getMissingModel());
	}

	public static void renderStateModelIntoGUI(GuiGraphics graphics, BlockState state, BakedModel model,
			ItemStack stack,
			boolean renderAsTileEntity, int x, int y, float angleX, float angleY, float scale) {
		renderStateModelIntoGUI(graphics, state, model, stack, 1.0F, false, renderAsTileEntity, x, y, angleX, angleY,
				scale);
	}

	public static void renderStateModelIntoGUI(GuiGraphics graphics, BlockState state, BakedModel model,
			ItemStack stack,
			float alphaMultiplier, boolean transformForGui, boolean renderAsTileEntity, int x, int y, float angleX,
			float angleY, float scale) {
		Minecraft mc = Minecraft.getInstance();
		PoseStack poseStack = graphics.pose();

		poseStack.pushPose();
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);

		setupGuiTransform(poseStack, x, y, model);
		if (transformForGui) {
			// In 1.20.4, apply transform through the model's transform property
			model.getTransforms().getTransform(ItemDisplayContext.GUI).apply(false, poseStack);
		}

		renderState(graphics, poseStack, state, model, stack, alphaMultiplier, renderAsTileEntity, angleX, angleY,
				scale);

		RenderSystem.disableBlend();
		poseStack.popPose();
	}

	public static void renderState(GuiGraphics graphics, PoseStack poseStack, BlockState state, BakedModel model,
			ItemStack stack, float alphaMultiplier, boolean renderAsTileEntity, float angleX, float angleY,
			float scale) {
		boolean autoScale = scale < 0;
		if (autoScale)
			scale = 1;

		poseStack.pushPose();
		if (autoScale) {
			try {
				float minX = Float.POSITIVE_INFINITY, minY = Float.POSITIVE_INFINITY, minZ = Float.POSITIVE_INFINITY;
				float maxX = Float.NEGATIVE_INFINITY, maxY = Float.NEGATIVE_INFINITY, maxZ = Float.NEGATIVE_INFINITY;

				// Calculate bounds from quads
				for (BakedQuad quad : model.getQuads(state, null, Minecraft.getInstance().level.random)) {
					int[] data = quad.getVertices();
					for (int i = 0; i < 4; i++) {
						int index = i * 8;
						float vx = Float.intBitsToFloat(data[index]);
						float vy = Float.intBitsToFloat(data[index + 1]);
						float vz = Float.intBitsToFloat(data[index + 2]);
						if (vx < minX)
							minX = vx;
						if (vx > maxX)
							maxX = vx;
						if (vy < minY)
							minY = vy;
						if (vy > maxY)
							maxY = vy;
						if (vz < minZ)
							minZ = vz;
						if (vz > maxZ)
							maxZ = vz;
					}
				}
				for (Direction direction : Direction.values()) {
					for (BakedQuad quad : model.getQuads(state, direction, Minecraft.getInstance().level.random)) {
						int[] data = quad.getVertices();
						for (int i = 0; i < 4; i++) {
							int index = i * 8;
							float vx = Float.intBitsToFloat(data[index]);
							float vy = Float.intBitsToFloat(data[index + 1]);
							float vz = Float.intBitsToFloat(data[index + 2]);
							if (vx < minX)
								minX = vx;
							if (vx > maxX)
								maxX = vx;
							if (vy < minY)
								minY = vy;
							if (vy > maxY)
								maxY = vy;
							if (vz < minZ)
								minZ = vz;
							if (vz > maxZ)
								maxZ = vz;
						}
					}
				}
				scale = 1 / Math.max(1.0F, Math.max(maxX - minX, Math.max(maxY - minY, maxZ - minZ)));
			} catch (Exception e) {
			}
			scale *= 0.65F;
		}

		poseStack.scale(scale, scale, scale);
		poseStack.mulPose(Axis.XP.rotationDegrees(angleX));
		poseStack.mulPose(Axis.YP.rotationDegrees(angleY));

		if (renderAsTileEntity) {
			if (autoScale) {
				poseStack.mulPose(Axis.YP.rotationDegrees(45));
				poseStack.mulPose(Axis.XP.rotationDegrees(30));
			}
			poseStack.translate(-0.5F, -0.5F, -0.5F);
			RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
			// Render using block entity renderer - simplified for now
			if (!stack.isEmpty()) {
				Minecraft mc = Minecraft.getInstance();
				MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
				mc.getItemRenderer().renderStatic(stack, ItemDisplayContext.GUI, 15728880, OverlayTexture.NO_OVERLAY,
						poseStack, bufferSource, null, 0);
				bufferSource.endBatch();
			}
		} else {
			if (autoScale) {
				poseStack.mulPose(Axis.YP.rotationDegrees(225));
				poseStack.mulPose(Axis.XP.rotationDegrees(30));
			}
			poseStack.translate(-0.5F, -0.5F, -0.5F);
			renderModel(graphics, poseStack, state, model, -1, alphaMultiplier, stack);
			if (!stack.isEmpty() && stack.hasFoil()) {
				// Foil effect rendering - simplified
			}
		}
		poseStack.popPose();
	}

	private static void setupGuiTransform(PoseStack poseStack, int x, int y, BakedModel model) {
		poseStack.translate(x + 6, y + 2, 100.0F + 400);
		poseStack.translate(8.0F, 8.0F, 0.0F);
		poseStack.scale(1.0F, -1.0F, 1.0F);
		poseStack.scale(16.0F, 16.0F, 16.0F);
		if (model.usesBlockLight()) {
			Lighting.setupFor3DItems();
		} else {
			Lighting.setupForFlatItems();
		}
	}

	private static void renderModel(GuiGraphics graphics, PoseStack poseStack, BlockState state, BakedModel model,
			int color, float alphaMultiplier, ItemStack stack) {
		Minecraft mc = Minecraft.getInstance();
		MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
		VertexConsumer buffer = bufferSource.getBuffer(RenderType.cutout());

		try {
			for (Direction direction : Direction.values()) {
				renderQuads(poseStack, buffer, model.getQuads(state, direction, mc.level.random), color,
						alphaMultiplier,
						stack);
			}
			renderQuads(poseStack, buffer, model.getQuads(state, null, mc.level.random), color, alphaMultiplier, stack);
		} catch (Exception e) {
		} finally {
			bufferSource.endBatch();
		}
	}

	private static void renderQuads(PoseStack poseStack, VertexConsumer buffer, List<BakedQuad> quads, int color,
			float alphaMultiplier, ItemStack stack) {
		boolean flag = color == -1 && !stack.isEmpty();
		for (BakedQuad quad : quads) {
			int colorQuad = color;
			if (flag && quad.isTinted()) {
				// Use ClientHelper to get item color (default white if not available)
				colorQuad = ClientHelper.getItemColor(stack, quad.getTintIndex());
				colorQuad = colorQuad | 0xFF000000;
			}
			if (alphaMultiplier < 1) {
				int alpha = (int) ((color == -1 ? 255 : (colorQuad >> 24) & 0xFF) * alphaMultiplier);
				colorQuad = (alpha << 24) | (colorQuad & 0x00FFFFFF);
			}

			float r = ((colorQuad >> 16) & 0xFF) / 255.0F;
			float g = ((colorQuad >> 8) & 0xFF) / 255.0F;
			float b = (colorQuad & 0xFF) / 255.0F;

			// In 1.20.4, putBulkData signature: (Pose, BakedQuad, float, float, float, int, int)
			buffer.putBulkData(poseStack.last(), quad, r, g, b, 15728880, OverlayTexture.NO_OVERLAY);
		}
	}
}