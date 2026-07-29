package com.phylogeny.extrabitmanipulation.api.jei;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.jei.armor.ChiseledArmorInfoRecipe;
import com.phylogeny.extrabitmanipulation.api.jei.armor.ChiseledArmorInfoRecipeCategory;
import com.phylogeny.extrabitmanipulation.api.jei.model.ModelInfoRecipe;
import com.phylogeny.extrabitmanipulation.api.jei.model.ModelInfoRecipeCategory;
import com.phylogeny.extrabitmanipulation.api.jei.shape.ShapeInfoRecipe;
import com.phylogeny.extrabitmanipulation.api.jei.shape.ShapeInfoRecipeCategory;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import java.util.ArrayList;
import java.util.List;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.runtime.IJeiRuntime;
import mod.chiselsandbits.registry.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public final class JustEnoughItemsPlugin implements IModPlugin
{
	private static final Identifier PLUGIN_UID = ExtraBitManipulation.id("jei");
	private static final List<IRecipeType<?>> INFO_TYPES = List.of(
			ShapeInfoRecipeCategory.TYPE, ModelInfoRecipeCategory.TYPE, ChiseledArmorInfoRecipeCategory.TYPE);
	private static IJeiRuntime jeiRuntime;

	@Override
	public Identifier getPluginUid()
	{
		return PLUGIN_UID;
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime runtime)
	{
		jeiRuntime = runtime;
	}

	@Override
	public void onRuntimeUnavailable()
	{
		jeiRuntime = null;
	}

	public static void openCategory(String categoryUid)
	{
		for (IRecipeType<?> type : INFO_TYPES)
		{
			Identifier uid = type.getUid();
			if (uid.toString().equals(categoryUid) || (uid.getNamespace() + uid.getPath()).equals(categoryUid))
			{
				openCategory(type);
				return;
			}
		}
	}

	public static void openCategory(IRecipeType<?> recipeType)
	{
		if (jeiRuntime != null)
			jeiRuntime.getRecipesGui().showTypes(List.of(recipeType));
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration)
	{
		registration.addRecipeCategories(
				new ShapeInfoRecipeCategory(),
				new ModelInfoRecipeCategory(),
				new ChiseledArmorInfoRecipeCategory(armorStacks()));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration)
	{
		addDescription(registration, ModItems.ITEM_BLOCK_BIT.get(), "chiselsandbits:block_bit");
		addDescription(registration, List.of(
				ModItems.ITEM_MIRROR_PRINT.get(),
				ModItems.ITEM_MIRROR_PRINT_WRITTEN.get(),
				ModItems.ITEM_NEGATIVE_PRINT.get(),
				ModItems.ITEM_NEGATIVE_PRINT_WRITTEN.get(),
				ModItems.ITEM_POSITIVE_PRINT.get(),
				ModItems.ITEM_POSITIVE_PRINT_WRITTEN.get()), "designs");
		addDescription(registration, ItemsExtraBitManipulation.bitWrench, "bit_wrench");
		ItemStack modelingStack = addDescription(registration, ItemsExtraBitManipulation.modelingTool, "modeling_tool");
		List<ItemStack> sculptingStacks = addDescription(registration, List.of(
				ItemsExtraBitManipulation.sculptingLoop,
				ItemsExtraBitManipulation.sculptingSquare,
				ItemsExtraBitManipulation.sculptingSpadeCurved,
				ItemsExtraBitManipulation.sculptingSpadeSquared), "sculpting");
		List<ItemStack> armorStacks = addDescription(registration, armorItems(), "chiseled_armor");
		ItemStack templateStack = addDescription(registration, ItemsExtraBitManipulation.bodyPartTemplate, "bodypart_template");

		registration.addRecipes(ShapeInfoRecipeCategory.TYPE, ShapeInfoRecipe.create(sculptingStacks));
		registration.addRecipes(ModelInfoRecipeCategory.TYPE, ModelInfoRecipe.create(List.of(modelingStack)));
		List<ItemStack> armorPageStacks = new ArrayList<>(armorStacks);
		armorPageStacks.add(templateStack);
		registration.addRecipes(ChiseledArmorInfoRecipeCategory.TYPE, ChiseledArmorInfoRecipe.create(armorPageStacks));
	}

	private static ItemStack addDescription(IRecipeRegistration registration, Item item, String descriptionId)
	{
		ItemStack stack = item.getDefaultInstance();
		registration.addItemStackInfo(stack, description(descriptionId));
		return stack;
	}

	private static List<ItemStack> addDescription(IRecipeRegistration registration, List<? extends Item> items,
			String descriptionId)
	{
		List<ItemStack> stacks = items.stream().map(Item::getDefaultInstance).toList();
		registration.addItemStackInfo(stacks, description(descriptionId));
		return stacks;
	}

	private static Component description(String descriptionId)
	{
		String id = descriptionId.indexOf(':') >= 0 ? descriptionId : Reference.MOD_ID + ":" + descriptionId;
		return Component.translatable("jei.description." + id);
	}

	private static List<Item> armorItems()
	{
		return List.of(
				ItemsExtraBitManipulation.chiseledHelmetDiamond,
				ItemsExtraBitManipulation.chiseledChestplateDiamond,
				ItemsExtraBitManipulation.chiseledLeggingsDiamond,
				ItemsExtraBitManipulation.chiseledBootsDiamond,
				ItemsExtraBitManipulation.chiseledHelmetIron,
				ItemsExtraBitManipulation.chiseledChestplateIron,
				ItemsExtraBitManipulation.chiseledLeggingsIron,
				ItemsExtraBitManipulation.chiseledBootsIron);
	}

	private static List<ItemStack> armorStacks()
	{
		return armorItems().stream().map(Item::getDefaultInstance).toList();
	}
}
