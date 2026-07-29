package com.phylogeny.extrabitmanipulation.api.jei.model;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeCategoryBase;
import com.phylogeny.extrabitmanipulation.api.jei.JeiInfoMetadata;
import com.phylogeny.extrabitmanipulation.api.jei.icon.CategoryIcon;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.resources.Identifier;

public final class ModelInfoRecipeCategory extends InfoRecipeCategoryBase<ModelInfoRecipe>
{
	public static final String NAME = JeiInfoMetadata.MODEL.path();
	public static final IRecipeType<ModelInfoRecipe> TYPE = IRecipeType.create(Reference.MOD_ID, NAME, ModelInfoRecipe.class);
	public static final Identifier UID = TYPE.getUid();

	public ModelInfoRecipeCategory()
	{
		super(TYPE, new CategoryIcon(16, 16, 367, 367,
				ExtraBitManipulation.id("textures/jei/graphics/village_model.png")), JeiInfoMetadata.MODEL, 178, 125);
	}
}
