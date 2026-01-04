package com.phylogeny.extrabitmanipulation.api.jei.model;

import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeCategoryBase;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

/**
 * ModelInfoRecipeCategory - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public class ModelInfoRecipeCategory extends InfoRecipeCategoryBase<ModelInfoRecipe> {

	public static final ResourceLocation UID = new ResourceLocation(ExtraBitManipulation.MOD_ID, "model_info");

	public ModelInfoRecipeCategory(IGuiHelper guiHelper) {
		super(guiHelper, UID, "jei.extrabitmanipulation.category.modeling",
				new ItemStack(ItemsExtraBitManipulation.MODELING_TOOL), 160, 80, ModelInfoRecipe.class);
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, ModelInfoRecipe recipe, IFocusGroup focuses) {
		// Info recipes don't have actual ingredients, just display information
	}
}