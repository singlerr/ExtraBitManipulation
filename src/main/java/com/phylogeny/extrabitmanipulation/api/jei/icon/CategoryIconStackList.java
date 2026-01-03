package com.phylogeny.extrabitmanipulation.api.jei.icon;

import java.util.List;
import mezz.jei.api.helpers.IGuiHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * CategoryIconStackList - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * 아이템 스택 리스트 기반 카테고리 아이콘
 */
public class CategoryIconStackList extends CategoryIconBase {

	private final List<ItemStack> stacks;
	private final IGuiHelper guiHelper;

	public CategoryIconStackList(IGuiHelper guiHelper, List<ItemStack> stacks, int width, int height) {
		super(width, height);
		this.guiHelper = guiHelper;
		this.stacks = stacks;
	}

	@Override
	public void draw(GuiGraphics guiGraphics, int xOffset, int yOffset) {
		if (stacks != null && !stacks.isEmpty()) {
			int index = (int) ((System.currentTimeMillis() / 1000) % stacks.size());
			ItemStack stack = stacks.get(index);
			guiGraphics.renderItem(stack, xOffset, yOffset);
		}
	}
}