package com.phylogeny.extrabitmanipulation.api.jei.shape;

import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeCategoryBase;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

/**
 * ShapeInfoRecipeCategory - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public class ShapeInfoRecipeCategory extends InfoRecipeCategoryBase<ShapeInfoRecipe> {

	public static final ResourceLocation UID = new ResourceLocation(ExtraBitManipulation.MOD_ID, "shape_info");

	public ShapeInfoRecipeCategory(IGuiHelper guiHelper) {
		super(guiHelper, UID, "jei.extrabitmanipulation.category.shapes",
				new ItemStack(ItemsExtraBitManipulation.SCULPTING_LOOP), 160, 100, ShapeInfoRecipe.class);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, ShapeInfoRecipe recipe, IFocusGroup focuses) {
		// Info recipes don't have actual ingredients, just display information
	}
}