package com.phylogeny.extrabitmanipulation.api.jei.shape;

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
 * ShapeInfoRecipe - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public class ShapeInfoRecipe extends InfoRecipeBase {

	private static final int RECIPE_WIDTH = 160;
	private static final int RECIPE_HEIGHT = 100;

	private final List<String> shapeNames;
	private final String title;

	public ShapeInfoRecipe(String title, List<String> shapeNames) {
		super(RECIPE_WIDTH, RECIPE_HEIGHT);
		this.title = title;
		this.shapeNames = shapeNames;
	}

	@Override
	public void draw(GuiGraphics guiGraphics) {
		guiGraphics.drawString(
				Minecraft.getInstance().font,
				Component.literal(title).withStyle(ChatFormatting.BOLD),
				5, 5, 0x333333, false);

		int y = 20;
		for (String name : shapeNames) {
			guiGraphics.drawString(
					Minecraft.getInstance().font,
					Component.literal("• " + name),
					10, y, 0x555555, false);
			y += 12;
		}
	}

	public static List<ShapeInfoRecipe> create(IGuiHelper guiHelper, List<ItemStack> sculptingStacks) {
		List<ShapeInfoRecipe> recipes = new ArrayList<>();

		List<String> curvedShapes = new ArrayList<>();
		curvedShapes.add("Sphere");
		curvedShapes.add("Cylinder");
		curvedShapes.add("Cone");
		recipes.add(new ShapeInfoRecipe("Curved Tool Shapes", curvedShapes));

		List<String> flatShapes = new ArrayList<>();
		flatShapes.add("Cube");
		flatShapes.add("Triangular Prism");
		flatShapes.add("Square Pyramid");
		recipes.add(new ShapeInfoRecipe("Flat Tool Shapes", flatShapes));

		return recipes;
	}
}