package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.block.BlockBodyPartTemplate;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * BlocksExtraBitManipulation - Fabric 1.20.4 (Mojang Official Mappings)
 */
public class BlocksExtraBitManipulation {
	public static Block BODY_PART_TEMPLATE;

	public static void register() {
		BODY_PART_TEMPLATE = register("bodypart_template", new BlockBodyPartTemplate());
	}

	private static Block register(String name, Block block) {
		return Registry.register(BuiltInRegistries.BLOCK, new ResourceLocation(ExtraBitManipulation.MOD_ID, name),
				block);
	}
}