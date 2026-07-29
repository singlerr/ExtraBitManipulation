package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.recipe.RecipeChiseledArmor;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.fabric.api.resource.ResourcePackActivationType;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;

public final class RecipesExtraBitManipulation
{
	private RecipesExtraBitManipulation() {}

	public static void register()
	{
		Registry.register(BuiltInRegistries.RECIPE_SERIALIZER,
				ExtraBitManipulation.id("chiseled_armor"), RecipeChiseledArmor.serializer());

		if (!Configs.disableDiamondNuggetOreDict && !ResourceManagerHelper.registerBuiltinResourcePack(
				ExtraBitManipulation.id("diamond_nugget_tag"),
				FabricLoader.getInstance().getModContainer(Reference.MOD_ID).orElseThrow(),
				ResourcePackActivationType.ALWAYS_ENABLED))
			throw new IllegalStateException("Could not register the diamond nugget compatibility tag");
	}
}
