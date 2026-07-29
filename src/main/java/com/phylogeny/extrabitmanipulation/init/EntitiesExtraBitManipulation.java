package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricEntityType;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class EntitiesExtraBitManipulation
{
	public static EntityType<EntityBit> entityBit;

	private EntitiesExtraBitManipulation() {}

	@SuppressWarnings("unchecked")
	public static void register()
	{
		Identifier id = ExtraBitManipulation.id("entity_bit");
		ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, id);
		EntityType.Builder<EntityBit> builder = EntityType.Builder.<EntityBit>of(EntityBit::new, MobCategory.MISC)
						.sized(Utility.PIXEL_F, Utility.PIXEL_F)
						.clientTrackingRange(4)
						.updateInterval(3);
		((FabricEntityType.Builder<EntityBit>) (Object) builder).alwaysUpdateVelocity(false);
		entityBit = Registry.register(BuiltInRegistries.ENTITY_TYPE, id, builder.build(key));
	}
}
