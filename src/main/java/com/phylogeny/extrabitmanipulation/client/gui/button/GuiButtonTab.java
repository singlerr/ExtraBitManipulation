package com.phylogeny.extrabitmanipulation.client.gui.button;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.client.render.RenderState;

/**
 * Tab button class - Ported to Fabric 1.20.4 Mojang mappings
 */
public class GuiButtonTab extends GuiButtonBase {
	private ItemStack iconStack = ItemStack.EMPTY;
	private float u, v;
	private boolean isLeft;
	private int uWidth, vHeight, uOriginTab, vOriginTab, textureSize, offsetUp;
	private ResourceLocation texture;
	private BakedModel[] iconModels;

	public GuiButtonTab(int buttonId, int x, int y, int width, int height, String hoverText, boolean isLeft,
			int uOriginTab, int vOriginTab, int uSelectedOffset, int textureSize, ResourceLocation texture,
			BakedModel... iconModels) {
		this(buttonId, x, y, width, height, hoverText, isLeft, 0, 0, 0, 0, uOriginTab, vOriginTab, uSelectedOffset,
				textureSize, texture, iconModels);
	}

	public GuiButtonTab(int buttonId, int x, int y, int width, int height, String hoverText, boolean isLeft,
			ItemStack iconStack, int uOriginTab, int vOriginTab, int uSelectedOffset, int textureSize,
			ResourceLocation texture) {
		this(buttonId, x, y, width, height, hoverText, isLeft, iconStack, 0, 0, 0, 0, uOriginTab, vOriginTab,
				uSelectedOffset, textureSize, texture);
	}

	public GuiButtonTab(int buttonId, int x, int y, int width, int height, String hoverText, boolean isLeft, float u,
			float v, int uWidth, int vHeight, int uOriginTab, int vOriginTab, int uSelectedOffset, int textureSize,
			ResourceLocation texture, BakedModel... iconModels) {
		this(buttonId, x, y, width, height, hoverText, isLeft, ItemStack.EMPTY, u, v, uWidth, vHeight, uOriginTab,
				vOriginTab, uSelectedOffset, textureSize, texture);
		this.iconModels = iconModels;
	}

	public GuiButtonTab(int buttonId, int x, int y, int width, int height, String hoverText, boolean isLeft,
			ItemStack iconStack, float u, float v, int uWidth, int vHeight, int uOriginTab, int vOriginTab,
			int offsetUp, int textureSize, ResourceLocation texture) {
		super(buttonId, x, y, width, height, "", hoverText);
		this.u = u;
		this.v = v;
		this.uWidth = uWidth;
		this.vHeight = vHeight;
		this.isLeft = isLeft;
		this.iconStack = iconStack;
		this.uOriginTab = uOriginTab;
		this.vOriginTab = vOriginTab;
		this.offsetUp = offsetUp;
		this.textureSize = textureSize;
		this.texture = texture;
		setSilent(true);
	}

	@Override
	public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		if (!visible)
			return;

		super.renderWidget(guiGraphics, mouseX, mouseY, partialTicks);
		RenderSystem.setShaderTexture(0, texture);
		float color = active ? 1.0F : 0.5F;
		RenderSystem.setShaderColor(color, color, color, 1.0F);
		int w = 29;
		int h = 26;
		int xPos = getX();
		int uPos = uOriginTab;
		if (selected && active) {
			uPos += 25;
			xPos += isLeft ? -2 : -3;
		} else {
			w -= 5;
		}
		// Draw tab background using blit
		guiGraphics.blit(texture, xPos, getY() - offsetUp, uPos, vOriginTab, w, h + offsetUp);
		
		if (uWidth > 0 && vHeight > 0) {
			// Draw icon texture if specified
			guiGraphics.blit(texture, getX() + 4 + getOffsetX(), getY() + 4, (int)u, (int)v, uWidth, vHeight);
		}
		String displayText = getMessage().getString();
		if (!displayText.isEmpty()) {
			int textColor = active ? 4210752 : 13027014;
			guiGraphics.drawString(Minecraft.getInstance().font, displayText,
					xPos + w / 2 - 1 - Minecraft.getInstance().font.width(displayText) / 2,
					getY() + (h - 8) / 2 + 1, textColor, false);
		}
		RenderSystem.setShaderColor(1, 1, 1, 1);
	}

	private int getOffsetX() {
		return selected ? -2 : 0;
	}

	public ItemStack getIconStack() {
		return iconStack;
	}

	public void setIconStack(ItemStack iconStack) {
		this.iconStack = iconStack;
	}

	public void renderIconStack(GuiGraphics guiGraphics) {
		if (iconStack.isEmpty() && iconModels == null)
			return;

		int xPos = getX() + 5 + getOffsetX();
		int yPos = getY() + 5;
		float alphaMultiplier = active ? 1.0F : 0.5F;

		// Item rendering using GuiGraphics
		if (iconModels == null) {
			if (active) {
				guiGraphics.renderItem(iconStack, xPos, yPos);
			} else {
				// Render with reduced alpha for inactive state
				guiGraphics.pose().pushPose();
				RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, alphaMultiplier);
				guiGraphics.renderItem(iconStack, xPos, yPos);
				RenderSystem.setShaderColor(1.0f, 1.0f, 1.0f, 1.0f);
				guiGraphics.pose().popPose();
			}
		} else {
			// Custom model rendering - render first model's item if available
			// For now, just render the icon stack as fallback
			if (!iconStack.isEmpty()) {
				guiGraphics.renderItem(iconStack, xPos, yPos);
			}
		}
	}

}