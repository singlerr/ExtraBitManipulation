package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.*;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorMovingPart;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;

/**
 * ItemsExtraBitManipulation - Fabric 1.20.4 (Mojang Official Mappings)
 */
public class ItemsExtraBitManipulation {
	// 기본 아이템
	public static Item DIAMOND_NUGGET;
	public static Item BIT_WRENCH;
	public static Item SCULPTING_LOOP;
	public static Item SCULPTING_SQUARE;
	public static Item SCULPTING_SPADE_CURVED;
	public static Item SCULPTING_SPADE_SQUARED;
	public static Item MODELING_TOOL;

	// 도구 헤드
	public static Item MODELING_TOOL_HEAD;
	public static Item BIT_WRENCH_HEAD;
	public static Item SCULPTING_LOOP_HEAD;
	public static Item SCULPTING_SQUARE_HEAD;
	public static Item SCULPTING_SPADE_CURVED_HEAD;
	public static Item SCULPTING_SPADE_SQUARED_HEAD;

	// 치즐드 갑옷
	public static Item chiseledHelmetDiamond;
	public static Item chiseledChestplateDiamond;
	public static Item chiseledLeggingsDiamond;
	public static Item chiseledBootsDiamond;

	public static void register() {
		ExtraBitManipulation.LOGGER.info("Registering items");

		// 기본 아이템
		DIAMOND_NUGGET = register("diamond_nugget", new ItemExtraBitManipulationBase());

		// 도구들
		BIT_WRENCH = register("bit_wrench", new ItemBitWrench());
		SCULPTING_LOOP = register("sculpting_loop", new ItemSculptingTool(true, true));
		SCULPTING_SQUARE = register("sculpting_square", new ItemSculptingTool(false, true));
		SCULPTING_SPADE_CURVED = register("sculpting_spade_curved", new ItemSculptingTool(true, false));
		SCULPTING_SPADE_SQUARED = register("sculpting_spade_squared", new ItemSculptingTool(false, false));
		MODELING_TOOL = register("modeling_tool", new ItemModelingTool());

		// 도구 헤드 (장식용 아이템)
		MODELING_TOOL_HEAD = register("modeling_tool_head", new ItemExtraBitManipulationBase());
		BIT_WRENCH_HEAD = register("bit_wrench_head", new ItemExtraBitManipulationBase());
		SCULPTING_LOOP_HEAD = register("sculpting_loop_head", new ItemExtraBitManipulationBase());
		SCULPTING_SQUARE_HEAD = register("sculpting_square_head", new ItemExtraBitManipulationBase());
		SCULPTING_SPADE_CURVED_HEAD = register("sculpting_spade_curved_head", new ItemExtraBitManipulationBase());
		SCULPTING_SPADE_SQUARED_HEAD = register("sculpting_spade_squared_head", new ItemExtraBitManipulationBase());

		// 치즐드 갑옷 (Diamond)
		chiseledHelmetDiamond = register("chiseled_helmet", new ItemChiseledArmor("chiseled_helmet",
				ArmorMaterials.DIAMOND, ArmorType.HELMET,
				ArmorMovingPart.HEAD));
		
		chiseledChestplateDiamond = register("chiseled_chestplate", new ItemChiseledArmor("chiseled_chestplate",
				ArmorMaterials.DIAMOND, ArmorType.CHESTPLATE,
				ArmorMovingPart.TORSO, ArmorMovingPart.ARM_RIGHT, ArmorMovingPart.ARM_LEFT));
		
		chiseledLeggingsDiamond = register("chiseled_leggings", new ItemChiseledArmor("chiseled_leggings",
				ArmorMaterials.DIAMOND, ArmorType.LEGGINGS,
				ArmorMovingPart.PELVIS, ArmorMovingPart.LEG_RIGHT, ArmorMovingPart.LEG_LEFT));
		
		chiseledBootsDiamond = register("chiseled_boots", new ItemChiseledArmor("chiseled_boots",
				ArmorMaterials.DIAMOND, ArmorType.BOOTS,
				ArmorMovingPart.FOOT_RIGHT, ArmorMovingPart.FOOT_LEFT));

		// 블록 아이템
		Registry.register(BuiltInRegistries.ITEM,
				new ResourceLocation(ExtraBitManipulation.MOD_ID, "bodypart_template"),
				new BlockItem(BlocksExtraBitManipulation.BODY_PART_TEMPLATE, new Item.Properties()));

		ExtraBitManipulation.LOGGER.info("Items registered");
	}

	private static Item register(String name, Item item) {
		return Registry.register(BuiltInRegistries.ITEM, new ResourceLocation(ExtraBitManipulation.MOD_ID, name), item);
	}
}