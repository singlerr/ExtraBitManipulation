package com.phylogeny.extrabitmanipulation.api.jei;

import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * InfoRecipeCategoryBase - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * JEI 정보 레시피 카테고리의 기본 클래스
 */
public abstract class InfoRecipeCategoryBase<T extends InfoRecipeBase> implements IRecipeCategory<T> {

	protected final IGuiHelper guiHelper;
	protected final IDrawable background;
	protected final IDrawable icon;
	protected final Component title;
	protected final ResourceLocation uid;
	protected final RecipeType<T> recipeType;

	public InfoRecipeCategoryBase(IGuiHelper guiHelper, ResourceLocation uid, String titleKey,
			ItemStack iconStack, int width, int height, Class<T> recipeClass) {
		this.guiHelper = guiHelper;
		this.uid = uid;
		this.title = Component.translatable(titleKey);
		this.background = guiHelper.createBlankDrawable(width, height);
		this.icon = guiHelper.createDrawableIngredient(
				mezz.jei.api.constants.VanillaTypes.ITEM_STACK, iconStack);
		this.recipeType = RecipeType.create(uid.getNamespace(), uid.getPath(), recipeClass);
	}

	@Override
	public RecipeType<T> getRecipeType() {
		return recipeType;
	}

	@Override
	public Component getTitle() {
		return title;
	}

	@Override
	public IDrawable getBackground() {
		return background;
	}

	@Override
	public IDrawable getIcon() {
		return icon;
	}

	@Override
	public void draw(T recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX,
			double mouseY) {
		recipe.draw(guiGraphics);
	}
}