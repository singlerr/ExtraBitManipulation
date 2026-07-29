package com.phylogeny.extrabitmanipulation.api.jei.armor;

import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeCategoryBase;
import com.phylogeny.extrabitmanipulation.api.jei.JeiInfoMetadata;
import com.phylogeny.extrabitmanipulation.api.jei.icon.CategoryIconStackList;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import java.util.List;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class ChiseledArmorInfoRecipeCategory extends InfoRecipeCategoryBase<ChiseledArmorInfoRecipe>
{
	public static final String NAME = JeiInfoMetadata.CHISELED_ARMOR.path();
	public static final IRecipeType<ChiseledArmorInfoRecipe> TYPE =
			IRecipeType.create(Reference.MOD_ID, NAME, ChiseledArmorInfoRecipe.class);
	public static final Identifier UID = TYPE.getUid();

	public ChiseledArmorInfoRecipeCategory(List<ItemStack> stacks)
	{
		super(TYPE, new CategoryIconStackList(16, 16, stacks), JeiInfoMetadata.CHISELED_ARMOR, 186, 125);
	}

	@Override
	protected int getSlotPosX()
	{
		return 60;
	}
}
