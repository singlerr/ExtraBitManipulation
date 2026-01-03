package com.phylogeny.extrabitmanipulation.api.jei.armor;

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
 * ChiseledArmorInfoRecipe - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public class ChiseledArmorInfoRecipe extends InfoRecipeBase {

	private static final int RECIPE_WIDTH = 160;
	private static final int RECIPE_HEIGHT = 100;

	private final List<String> features;

	public ChiseledArmorInfoRecipe(List<String> features) {
		super(RECIPE_WIDTH, RECIPE_HEIGHT);
		this.features = features;
	}

	@Override
	public void draw(GuiGraphics guiGraphics) {
		guiGraphics.drawString(
				Minecraft.getInstance().font,
				Component.literal("Chiseled Armor").withStyle(ChatFormatting.BOLD),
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

	public static List<ChiseledArmorInfoRecipe> create(IGuiHelper guiHelper, List<ItemStack> armorStacks) {
		List<ChiseledArmorInfoRecipe> recipes = new ArrayList<>();

		List<String> features = new ArrayList<>();
		features.add("Customizable armor appearance");
		features.add("Built from chiseled bits");
		features.add("Body part templates");
		features.add("Multiple armor types");
		features.add("Scalable designs");

		recipes.add(new ChiseledArmorInfoRecipe(features));
		return recipes;
	}
}