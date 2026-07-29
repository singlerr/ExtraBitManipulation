package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.armor.ChiseledArmorStackHandeler;
import com.phylogeny.extrabitmanipulation.armor.LayerChiseledArmor;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.nbt.CompoundTag;

public final class RenderLayersExtraBitManipulation
{
	private static boolean initialized;

	private RenderLayersExtraBitManipulation() {}

	public static void initLayers()
	{
		if (initialized)
			return;
		initialized = true;
		LivingEntityRenderLayerRegistrationCallback.EVENT.register(
				(type, renderer, helper, context) -> register(renderer, helper, context));
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void register(LivingEntityRenderer renderer,
			LivingEntityRenderLayerRegistrationCallback.RegistrationHelper helper,
			EntityRendererProvider.Context context)
	{
		helper.register(new LayerChiseledArmor(renderer, context.getItemModelResolver()));
	}

	public static void clearRenderMaps()
	{
		ChiseledArmorStackHandeler.clearModelMap();
	}

	public static void removeFromRenderMaps(CompoundTag nbt)
	{
		ChiseledArmorStackHandeler.removeFromModelMap(nbt);
	}

	public static void forceUpdateModels(boolean playerModel)
	{
		clearRenderMaps();
	}
}
