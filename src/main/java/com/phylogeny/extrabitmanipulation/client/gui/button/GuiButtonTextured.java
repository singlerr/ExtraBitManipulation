package com.phylogeny.extrabitmanipulation.client.gui.button;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import com.phylogeny.extrabitmanipulation.client.GuiHelper;
import com.phylogeny.extrabitmanipulation.init.SoundsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.reference.Reference;

/**
 * Textured button class - Ported to Fabric 1.20.4 Mojang mappings
 */
public class GuiButtonTextured extends GuiButtonBase {
	private static final ResourceLocation BOX_CHECKED = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/box_checked.png");
	private static final ResourceLocation BOX_UNCHECKED = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/box_unchecked.png");
	private ResourceLocation selectedTexture, deselectedTexture;

	public GuiButtonTextured(int buttonId, int x, int y, int width, int height, String hoverText,
			ResourceLocation selectedTexture, ResourceLocation deselectedTexture, @Nullable SoundEvent boxCheck,
			@Nullable SoundEvent boxUncheck) {
		super(buttonId, x, y, width, height, "", hoverText, boxCheck, boxUncheck);
		this.selectedTexture = selectedTexture;
		this.deselectedTexture = deselectedTexture;
	}

	@Override
	public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		super.renderWidget(guiGraphics, mouseX, mouseY, partialTicks);
		if (!visible)
			return;

		guiGraphics.pose().pushPose();
		RenderSystem.setShaderColor(1, 1, 1, 1);
		RenderSystem.setShaderTexture(0, selected ? selectedTexture : deselectedTexture);
		int offset = 0;
		if (isHovered)
			offset = 1;

		double yPos = getY() - 0.5;
		GuiHelper.drawTexturedRect(guiGraphics, getX() - offset, yPos - offset, getX() + width + offset,
				yPos + height + offset);
		guiGraphics.pose().popPose();
	}

	public static GuiButtonTextured createCheckBox(int buttonId, int x, int y, int width, int height,
			String hoverText) {
		return new GuiButtonTextured(buttonId, x, y, width, height, hoverText, BOX_CHECKED, BOX_UNCHECKED,
				SoundsExtraBitManipulation.BOX_CHECK, SoundsExtraBitManipulation.BOX_UNCHECK);
	}

}