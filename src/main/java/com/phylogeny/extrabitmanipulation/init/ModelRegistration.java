package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.armor.ChiseledArmorStackHandeler;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ModelRegistration
{
	private ModelRegistration() {}

	public static void initialize(ModelLoadingPlugin.Context context)
	{
		ChiseledArmorStackHandeler.clearModelMap();
		context.modifyItemModelAfterBake().register((fallback, modifierContext) ->
		{
			if (!(BuiltInRegistries.ITEM.getValue(modifierContext.itemId()) instanceof ItemChiseledArmor)
					|| !(modifierContext.sourceModel() instanceof CuboidItemModelWrapper.Unbaked sourceModel))
				return fallback;

			ModelBaker baker = modifierContext.bakingContext().blockModelBaker();
			ResolvedModel resolvedModel = baker.getModel(sourceModel.model());
			TextureSlots textureSlots = resolvedModel.getTopTextureSlots();
			ModelRenderProperties properties = ModelRenderProperties.fromResolvedModel(baker, resolvedModel, textureSlots);
			return new ChiseledArmorStackHandeler(fallback, properties, modifierContext.transformation());
		});
	}

	public enum ArmorModelRenderMode
	{
		IF_EMPTY,
		NEVER,
		ALWAYS
	}
}
