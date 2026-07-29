package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.config.ConfigProperty;
import com.phylogeny.extrabitmanipulation.config.ConfigShapeRender;
import com.phylogeny.extrabitmanipulation.config.ConfigShapeRenderPair;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.item.ItemBodyPartTemplate;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorMovingPart;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.item.ItemExtraBitManipulationBase;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.equipment.ArmorMaterials;

public final class ItemsExtraBitManipulation
{
	public static Item diamondNugget, bitWrench, sculptingLoop, sculptingSquare, sculptingSpadeCurved, sculptingSpadeSquared, modelingTool,
						modelingToolHead, bitWrenchHead, sculptingLoopHead, sculptingSquareHead, sculptingSpadeCurvedHead,
						sculptingSpadeSquaredHead, chiseledHelmetDiamond, chiseledChestplateDiamond, chiseledLeggingsDiamond, chiseledBootsDiamond,
						chiseledHelmetIron, chiseledChestplateIron, chiseledLeggingsIron, chiseledBootsIron, bodyPartTemplate;

	private ItemsExtraBitManipulation() {}

	public static void register()
	{
		chiseledHelmetDiamond = new ItemChiseledArmor("chiseled_helmet", ArmorMaterials.DIAMOND, ArmorType.HELMET, ArmorMovingPart.HEAD);
		chiseledChestplateDiamond = new ItemChiseledArmor("chiseled_chestplate", ArmorMaterials.DIAMOND, ArmorType.CHESTPLATE,
				ArmorMovingPart.TORSO, ArmorMovingPart.ARM_RIGHT, ArmorMovingPart.ARM_LEFT);
		chiseledLeggingsDiamond = new ItemChiseledArmor("chiseled_leggings", ArmorMaterials.DIAMOND, ArmorType.LEGGINGS,
				ArmorMovingPart.PELVIS, ArmorMovingPart.LEG_RIGHT, ArmorMovingPart.LEG_LEFT);
		chiseledBootsDiamond = new ItemChiseledArmor("chiseled_boots", ArmorMaterials.DIAMOND,
				ArmorType.BOOTS, ArmorMovingPart.FOOT_RIGHT, ArmorMovingPart.FOOT_LEFT);
		chiseledHelmetIron = new ItemChiseledArmor("chiseled_helmet_iron", ArmorMaterials.IRON, ArmorType.HELMET, ArmorMovingPart.HEAD);
		chiseledChestplateIron = new ItemChiseledArmor("chiseled_chestplate_iron", ArmorMaterials.IRON, ArmorType.CHESTPLATE,
				ArmorMovingPart.TORSO, ArmorMovingPart.ARM_RIGHT, ArmorMovingPart.ARM_LEFT);
		chiseledLeggingsIron = new ItemChiseledArmor("chiseled_leggings_iron", ArmorMaterials.IRON, ArmorType.LEGGINGS,
				ArmorMovingPart.PELVIS, ArmorMovingPart.LEG_RIGHT, ArmorMovingPart.LEG_LEFT);
		chiseledBootsIron = new ItemChiseledArmor("chiseled_boots_iron", ArmorMaterials.IRON,
				ArmorType.BOOTS, ArmorMovingPart.FOOT_RIGHT, ArmorMovingPart.FOOT_LEFT);
		diamondNugget = new ItemExtraBitManipulationBase("diamond_nugget");
		bitWrench = new ItemBitWrench("bit_wrench");
		sculptingLoop = new ItemSculptingTool(true, true, "sculpting_loop");
		sculptingSquare = new ItemSculptingTool(false, true, "sculpting_square");
		sculptingSpadeCurved = new ItemSculptingTool(true, false, "sculpting_spade_curved");
		sculptingSpadeSquared = new ItemSculptingTool(false, false, "sculpting_spade_squared");
		modelingTool = new ItemModelingTool("modeling_tool");
		modelingToolHead = new ItemExtraBitManipulationBase("modeling_tool_head");
		bitWrenchHead = new ItemExtraBitManipulationBase("bit_wrench_head");
		sculptingLoopHead = new ItemExtraBitManipulationBase("sculpting_loop_head");
		sculptingSquareHead = new ItemExtraBitManipulationBase("sculpting_square_head");
		sculptingSpadeCurvedHead = new ItemExtraBitManipulationBase("sculpting_spade_curved_head");
		sculptingSpadeSquaredHead = new ItemExtraBitManipulationBase("sculpting_spade_squared_head");

		initBitToolProperties(bitWrench, "Bit Wrench");
		initBitToolProperties(sculptingLoop, "Curved Sculpting Wire");
		initBitToolProperties(sculptingSquare, "Straight Sculpting Wire");
		initBitToolProperties(sculptingSpadeCurved, "Curved Sculpting Spade");
		initBitToolProperties(sculptingSpadeSquared, "Flat Sculpting Spade");
		initBitToolProperties(modelingTool, "Modeling Tool");

		diamondNugget = register("diamond_nugget", diamondNugget);
		bitWrench = register("bit_wrench", bitWrench);
		sculptingLoop = register("sculpting_loop", sculptingLoop);
		sculptingSquare = register("sculpting_square", sculptingSquare);
		sculptingSpadeCurved = register("sculpting_spade_curved", sculptingSpadeCurved);
		sculptingSpadeSquared = register("sculpting_spade_squared", sculptingSpadeSquared);
		modelingTool = register("modeling_tool", modelingTool);
		modelingToolHead = register("modeling_tool_head", modelingToolHead);
		bitWrenchHead = register("bit_wrench_head", bitWrenchHead);
		sculptingLoopHead = register("sculpting_loop_head", sculptingLoopHead);
		sculptingSquareHead = register("sculpting_square_head", sculptingSquareHead);
		sculptingSpadeCurvedHead = register("sculpting_spade_curved_head", sculptingSpadeCurvedHead);
		sculptingSpadeSquaredHead = register("sculpting_spade_squared_head", sculptingSpadeSquaredHead);
		chiseledHelmetDiamond = register("chiseled_helmet", chiseledHelmetDiamond);
		chiseledChestplateDiamond = register("chiseled_chestplate", chiseledChestplateDiamond);
		chiseledLeggingsDiamond = register("chiseled_leggings", chiseledLeggingsDiamond);
		chiseledBootsDiamond = register("chiseled_boots", chiseledBootsDiamond);
		chiseledHelmetIron = register("chiseled_helmet_iron", chiseledHelmetIron);
		chiseledChestplateIron = register("chiseled_chestplate_iron", chiseledChestplateIron);
		chiseledLeggingsIron = register("chiseled_leggings_iron", chiseledLeggingsIron);
		chiseledBootsIron = register("chiseled_boots_iron", chiseledBootsIron);

		BlockItem bodyPartItem = new ItemBodyPartTemplate(BlocksExtraBitManipulation.bodyPartTemplate, properties("bodypart_template"));
		bodyPartItem.registerBlocks(Item.BY_BLOCK, bodyPartItem);
		bodyPartTemplate = register("bodypart_template", bodyPartItem);
	}

	public static List<Item> creativeTabItems()
	{
		return List.of(diamondNugget, bitWrench, sculptingLoop, sculptingSquare, sculptingSpadeCurved, sculptingSpadeSquared,
				modelingTool, modelingToolHead, bitWrenchHead, sculptingLoopHead, sculptingSquareHead, sculptingSpadeCurvedHead,
				sculptingSpadeSquaredHead, chiseledHelmetDiamond, chiseledChestplateDiamond, chiseledLeggingsDiamond,
				chiseledBootsDiamond, chiseledHelmetIron, chiseledChestplateIron, chiseledLeggingsIron, chiseledBootsIron,
				bodyPartTemplate);
	}

	private static void initBitToolProperties(Item item, String itemTitle)
	{
		boolean isSculptingTool = item instanceof ItemSculptingTool;
		Configs.itemPropertyMap.put(item,
				new ConfigProperty(itemTitle, true, isSculptingTool ? 2000000 : (item instanceof ItemBitWrench ? 5000 : 1000)));
		if (isSculptingTool)
		{
			ItemSculptingTool itemTool = (ItemSculptingTool) item;
			ConfigShapeRender boundingBox = itemTool.removeBits() ? Configs.itemShapes[0] : Configs.itemShapes[1];
			Configs.itemShapeMap.put(item,
					new ConfigShapeRenderPair(boundingBox, itemTool.removeBits() ? Configs.itemShapes[2] : Configs.itemShapes[3]));
		}
	}

	private static Item register(String name, Item item)
	{
		return Registry.register(BuiltInRegistries.ITEM, ExtraBitManipulation.id(name), item);
	}

	public static Item.Properties properties(String name)
	{
		Identifier id = ExtraBitManipulation.id(name);
		return new Item.Properties().setId(ResourceKey.create(Registries.ITEM, id));
	}
}
