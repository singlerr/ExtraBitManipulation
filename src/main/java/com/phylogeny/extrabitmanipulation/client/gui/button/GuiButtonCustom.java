package com.phylogeny.extrabitmanipulation.client.gui.button;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;

/**
 * Custom styled button - Ported to Fabric 1.20.4 Mojang mappings
 */
public class GuiButtonCustom extends GuiButtonBase {
	protected float textOffsetX, textOffsetY;

	public GuiButtonCustom(int buttonId, int x, int y, int widthIn, int heightIn, String text, String hoverText) {
		super(buttonId, x, y, widthIn, heightIn, text, hoverText);
	}

	public void setTextOffsetX(float textOffsetX) {
		this.textOffsetX = textOffsetX;
	}

	public void setTextOffsetY(float textOffsetY) {
		this.textOffsetY = textOffsetY;
	}

	/**
	 * Draws the custom rectangle for this button. Subclasses override to provide custom rendering.
	 * @param guiGraphics The GuiGraphics context for rendering
	 */
	protected void drawCustomRect(GuiGraphics guiGraphics) {
		// Default: no custom rendering
	}

	@Override
	public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		if (!visible)
			return;

		super.renderWidget(guiGraphics, mouseX, mouseY, partialTicks);
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		drawCustomRect(guiGraphics);

		int colorText = -1;
		if (!active) {
			colorText = 10526880;
		} else if (isHovered) {
			colorText = 16777120;
		}

		Minecraft mc = Minecraft.getInstance();
		guiGraphics.pose().pushPose();
		guiGraphics.pose().translate(textOffsetX, textOffsetY, 0);
		String displayText = getMessage().getString();
		guiGraphics.drawString(mc.font, displayText,
				getX() + width / 2 - mc.font.width(displayText) / 2,
				getY() + (height - 8) / 2, colorText);
		guiGraphics.pose().popPose();
	}

}