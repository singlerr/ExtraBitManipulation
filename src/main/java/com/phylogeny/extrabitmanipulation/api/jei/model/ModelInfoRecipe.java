package com.phylogeny.extrabitmanipulation.api.jei.model;

import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeBase;
import com.phylogeny.extrabitmanipulation.api.jei.JeiInfoMetadata;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.ItemStack;

public final class ModelInfoRecipe extends InfoRecipeBase
{
	public static List<ModelInfoRecipe> create(List<ItemStack> modelingStacks)
	{
		List<ModelInfoRecipe> recipes = new ArrayList<>();
		for (String page : JeiInfoMetadata.MODEL.pages())
			recipes.add(new ModelInfoRecipe(modelingStacks, page));
		return recipes;
	}

	private ModelInfoRecipe(List<ItemStack> modelingStacks, String page)
	{
		super(modelingStacks, JeiInfoMetadata.MODEL, page, 854, 480, 0, 22, 178, 122, "model.tooltip");
	}

	@Override
	public void draw(GuiGraphicsExtractor graphics)
	{
		drawImage(graphics);
		Font font = Minecraft.getInstance().font;
		int x = 69;
		int nameWidth = font.width(name);
		if (nameWidth < 103)
			x += 52 - nameWidth / 2;
		graphics.text(font, name, x, 5, 0xFF000000, false);
	}
}
