package com.phylogeny.extrabitmanipulation.api.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jspecify.annotations.Nullable;

public abstract class InfoRecipeCategoryBase<T extends InfoRecipeBase> implements IRecipeCategory<T>
{
	private final IRecipeType<T> recipeType;
	private final IDrawable icon;
	private final Component title;
	private final int width;
	private final int height;

	protected InfoRecipeCategoryBase(IRecipeType<T> recipeType, IDrawable icon, JeiInfoMetadata.InfoType infoType,
			int width, int height)
	{
		this.recipeType = recipeType;
		this.icon = icon;
		this.title = Component.translatable(InfoRecipeBase.translationKey("category." + infoType.path()));
		this.width = width;
		this.height = height;
	}

	@Override
	public final IRecipeType<T> getRecipeType()
	{
		return recipeType;
	}

	@Override
	public final Component getTitle()
	{
		return title;
	}

	@Override
	public final int getWidth()
	{
		return width;
	}

	@Override
	public final int getHeight()
	{
		return height;
	}

	@Override
	public final IDrawable getIcon()
	{
		return icon;
	}

	@Override
	public final void setRecipe(IRecipeLayoutBuilder builder, T recipe, IFocusGroup focuses)
	{
		builder.addInputSlot(getSlotPosX() + 1, 1)
				.setStandardSlotBackground()
				.addItemStacks(recipe.itemStacks());
		builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT)
				.addItemStacks(recipe.itemStacks());
	}

	protected int getSlotPosX()
	{
		return 47;
	}

	@Override
	public final void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor graphics,
			double mouseX, double mouseY)
	{
		recipe.draw(graphics);
	}

	@Override
	public final void getTooltip(ITooltipBuilder tooltip, T recipe, IRecipeSlotsView recipeSlotsView,
			double mouseX, double mouseY)
	{
		if (recipe.isOverImage(mouseX, mouseY))
			tooltip.addAll(recipe.tooltipLines());
	}

	@Override
	public final @Nullable Identifier getIdentifier(T recipe)
	{
		return recipe.identifier();
	}
}
