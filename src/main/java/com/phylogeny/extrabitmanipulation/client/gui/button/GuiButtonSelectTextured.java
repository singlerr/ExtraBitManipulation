package com.phylogeny.extrabitmanipulation.client.gui.button;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.client.GuiHelper;

/**
 * Textured selectable button - Ported to Fabric 1.20.4 Mojang mappings
 */
public class GuiButtonSelectTextured extends GuiButtonSelect {
	private ResourceLocation texture;
	private float rightOffsetX;
	private boolean shiftRight;
	private static int scaleFactor;

	public GuiButtonSelectTextured(int buttonId, int x, int y, int width, int height, String text,
			String hoverText, int colorFirst, int colorSecond, ResourceLocation texture) {
		super(buttonId, x, y, width, height, text, hoverText, colorFirst, colorSecond);
		this.texture = texture;
		scaleFactor = GuiHelper.getScaleFactorInt();
	}

	public void setRightOffsetX(float textureOffsetX, boolean shiftRight) {
		this.rightOffsetX = textureOffsetX;
		this.shiftRight = shiftRight;
	}

	private void shiftRight(GuiGraphics guiGraphics) {
		if (shiftRight)
			guiGraphics.pose().translate(rightOffsetX, 0, 0);
	}

	@Override
	protected void drawCustomRect(GuiGraphics guiGraphics) {
		guiGraphics.pose().pushPose();
		shiftRight(guiGraphics);
		// Draw selection rectangle
		guiGraphics.fill(getX(), getY(), (int)(getX() + width + rightOffsetX), getY() + height,
				selected ? colorFirst : colorSecond);
		guiGraphics.pose().popPose();
	}

	@Override
	public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.renderWidget(guiGraphics, mouseX, mouseY, partialTicks);
		if (!visible)
			return;

		guiGraphics.pose().pushPose();
		RenderSystem.setShaderTexture(0, texture);
		if (isHovered)
			RenderSystem.setShaderColor(1, 1, 160 / 255.0F, 1);
		else
			RenderSystem.setShaderColor(1, 1, 1, 1);

		shiftRight(guiGraphics);
		double iconX = getX();
		double iconY = getY();
		double iconWidth = width + rightOffsetX;
		double iconHeight = height;
		if (scaleFactor == 3) {
			iconX += iconWidth / 6.0F;
			iconY += iconHeight / 6.0F;
			iconWidth /= 1.5F;
			iconHeight /= 1.5F;
		}
		GuiHelper.drawTexturedRect(guiGraphics, iconX, iconY, iconX + iconWidth, iconY + iconHeight);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		guiGraphics.pose().popPose();
	}

}