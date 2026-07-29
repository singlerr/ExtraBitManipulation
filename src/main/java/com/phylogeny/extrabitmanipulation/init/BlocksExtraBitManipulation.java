package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.block.BlockBodyPartTemplate;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class BlocksExtraBitManipulation
{
	public static Block bodyPartTemplate;

	private BlocksExtraBitManipulation() {}

	public static void register()
	{
		Identifier id = ExtraBitManipulation.id("bodypart_template");
		BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
				.mapColor(MapColor.DIRT)
				.strength(0.2F)
				.setId(ResourceKey.create(Registries.BLOCK, id));
		bodyPartTemplate = Registry.register(BuiltInRegistries.BLOCK, id,
				new BlockBodyPartTemplate("bodypart_template", properties));
	}
}
