package com.phylogeny.extrabitmanipulation.api.jei.shape;

import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeCategoryBase;
import com.phylogeny.extrabitmanipulation.api.jei.JeiInfoMetadata;
import com.phylogeny.extrabitmanipulation.api.jei.icon.CategoryIconList;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.resources.Identifier;

public final class ShapeInfoRecipeCategory extends InfoRecipeCategoryBase<ShapeInfoRecipe>
{
	public static final String NAME = JeiInfoMetadata.SHAPE.path();
	public static final IRecipeType<ShapeInfoRecipe> TYPE = IRecipeType.create(Reference.MOD_ID, NAME, ShapeInfoRecipe.class);
	public static final Identifier UID = TYPE.getUid();

	public ShapeInfoRecipeCategory()
	{
		super(TYPE, new CategoryIconList(16, 16, 218, 218, "textures/jei/graphics/", ShapeInfoRecipe.GRAPHIC_NAMES),
				JeiInfoMetadata.SHAPE, 160, 125);
	}
}
