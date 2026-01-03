package com.phylogeny.extrabitmanipulation.api.jei.icon;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * CategoryIconResourceBase - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * 리소스 텍스처 기반 카테고리 아이콘
 */
public class CategoryIconResourceBase extends CategoryIconBase {

	protected final ResourceLocation texture;
	protected final int u;
	protected final int v;
	protected final int textureWidth;
	protected final int textureHeight;

	public CategoryIconResourceBase(ResourceLocation texture, int width, int height,
			int u, int v, int textureWidth, int textureHeight) {
		super(width, height);
		this.texture = texture;
		this.u = u;
		this.v = v;
		this.textureWidth = textureWidth;
		this.textureHeight = textureHeight;
	}

	@Override
	public void draw(GuiGraphics guiGraphics, int xOffset, int yOffset) {
		guiGraphics.blit(texture, xOffset, yOffset, u, v, width, height, textureWidth, textureHeight);
	}
}