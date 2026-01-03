package com.phylogeny.extrabitmanipulation.api.jei.model;

import java.util.ArrayList;
import java.util.List;

import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeBase;
import mezz.jei.api.helpers.IGuiHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.ChatFormatting;

/**
 * ModelInfoRecipe - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public class ModelInfoRecipe extends InfoRecipeBase {

	private static final int RECIPE_WIDTH = 160;
	private static final int RECIPE_HEIGHT = 80;

	private final List<String> features;

	public ModelInfoRecipe(List<String> features) {
		super(RECIPE_WIDTH, RECIPE_HEIGHT);
		this.features = features;
	}

	@Override
	public void draw(GuiGraphics guiGraphics) {
		guiGraphics.drawString(
				Minecraft.getInstance().font,
				Component.literal("Modeling Tool").withStyle(ChatFormatting.BOLD),
				5, 5, 0x333333, false);

		int y = 20;
		for (String feature : features) {
			guiGraphics.drawString(
					Minecraft.getInstance().font,
					Component.literal("• " + feature),
					10, y, 0x555555, false);
			y += 12;
		}
	}

	public static List<ModelInfoRecipe> create(IGuiHelper guiHelper, List<ItemStack> modelStacks) {
		List<ModelInfoRecipe> recipes = new ArrayList<>();

		List<String> features = new ArrayList<>();
		features.add("Copy bit patterns");
		features.add("Paste to new locations");
		features.add("Area selection modes");
		features.add("Snap to grid options");

		recipes.add(new ModelInfoRecipe(features));
		return recipes;
	}
}