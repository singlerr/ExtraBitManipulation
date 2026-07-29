package com.phylogeny.extrabitmanipulation.config;

import java.nio.file.Path;
import java.util.Arrays;

import com.phylogeny.extrabitmanipulation.helper.LogHelper;
import com.phylogeny.extrabitmanipulation.reference.BaublesReferences;
import com.phylogeny.extrabitmanipulation.reference.ChiselsAndBitsReferences;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;
import me.fzzyhmstrs.fzzy_config.api.RegisterType;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.level.block.state.BlockState;

public class ConfigHandlerExtraBitManipulation
{
	public static ClientConfiguration configFileClient;
	public static ServerConfiguration configFileServer;
	public static CommonConfiguration configFileCommon;
	public static ModelingDataConfiguration modelingMapConfigFile;
	public static SculptingDataConfiguration sculptingConfigFile;
	public static ArmorDataConfiguration chiseledArmorConfigFile;
	private static boolean registered;
	private static boolean tagsLoaded;
	private static boolean applying;
	public static final String ARMOR_SETTINGS = "Chiseled Armor Settings";
	public static final String SCULPTING_WRENCH_SETTINGS = "Sculpting & Wrech Settings";
	public static final String UNCHISELABLE_BLOCK_STATES = "Unchiselable Block States";
	public static final String INSUFFICIENT_BITS = "Insufficient Bits";
	public static final String MODELING_TOOL_SETTINGS = "Modeling Tool Settings";
	public static final String MODELING_TOOL_MANUAL_MAPPINGS = "Modeling Tool Manual Mappings";
	public static final String BLOCK_TO_BIT_MAP = "Block To Bit Map";
	public static final String STATE_TO_BIT_MAP = "State To Bit Map";
	public static final String DATA_CATAGORY_SCULPT = "Sculpting Tool";
	public static final String DATA_CATAGORY_MODEL = "Modeling Tool";
	public static final String DATA_CATAGORY_ARMOR = "Chiseled Armor";
	public static final String BIT_TOOL_DEFAULT_VALUES = "Default Values";
	public static final String BIT_TOOL_PER_TOOL_OR_PER_CLIENT = "Per Tool or Per Client";
	public static final String BIT_TOOL_DISPLAY_IN_CHAT = "Display In Chat";
	public static final String RENDER_OVERLAYS = "Bit Wrench Overlays";
	public static final String RECIPES_DISABLE = "Recipe Disable";
	public static final String THROWN_BIT_PROPERTIES = "Thrown Bit Properties";
	public static final String[] BLOCK_TO_BIT_MAP_DEFAULT_VALUES = new String[]
	{
		ChiselsAndBitsReferences.MOD_ID + ":bittank-minecraft:log",
		"minecraft:acacia_door-minecraft:planks:4",
		"minecraft:acacia_fence_gate-minecraft:planks:4",
		"minecraft:acacia_fence-minecraft:planks:4",
		"minecraft:acacia_stairs-minecraft:planks:4",
		"minecraft:activator_rail-minecraft:redstone_block",
		"minecraft:anvil-minecraft:wool:7",
		"minecraft:barrier-minecraft:air",
		"minecraft:beacon-minecraft:diamond_block",
		"minecraft:bed-minecraft:wool:14",
		"minecraft:bedrock-minecraft:cobblestone",
		"minecraft:beetroots-minecraft:wool:5",
		"minecraft:birch_door-minecraft:planks:2",
		"minecraft:birch_fence_gate-minecraft:planks:2",
		"minecraft:birch_fence-minecraft:planks:2",
		"minecraft:birch_stairs-minecraft:planks:2",
		"minecraft:brewing_stand-minecraft:wool:7",
		"minecraft:brick_block-minecraft:stained_hardened_clay:6",
		"minecraft:brick_stairs-minecraft:stained_hardened_clay:6",
		"minecraft:brown_mushroom-minecraft:brown_mushroom_block:0",
		"minecraft:cactus-minecraft:wool:13",
		"minecraft:cake-minecraft:stained_hardened_clay:1",
		"minecraft:carpet-minecraft:air",
		"minecraft:carrots-minecraft:wool:5",
		"minecraft:cauldron-minecraft:wool:7",
		"minecraft:chain_command_block-minecraft:stained_hardened_clay:5",
		"minecraft:chest-minecraft:stained_hardened_clay:4",
		"minecraft:chorus_flower-minecraft:stained_hardened_clay:10",
		"minecraft:chorus_plant-minecraft:stained_hardened_clay:10",
		"minecraft:coal_ore-minecraft:coal_block",
		"minecraft:cobblestone_wall-minecraft:cobblestone",
		"minecraft:cocoa-minecraft:stained_hardened_clay:5",
		"minecraft:command_block-minecraft:hardened_clay",
		"minecraft:crafting_table-minecraft:planks:3",
		"minecraft:dark_oak_door-minecraft:planks:5",
		"minecraft:dark_oak_fence_gate-minecraft:planks:5",
		"minecraft:dark_oak_fence-minecraft:planks:5",
		"minecraft:dark_oak_stairs-minecraft:planks:5",
		"minecraft:daylight_detector_inverted-minecraft:planks:5",
		"minecraft:daylight_detector-minecraft:planks:5",
		"minecraft:deadbush-minecraft:air",
		"minecraft:detector_rail-minecraft:red_nether_brick",
		"minecraft:diamond_ore-minecraft:diamond_block",
		"minecraft:dispenser-minecraft:wool:7",
		"minecraft:double_plant-minecraft:air",
		"minecraft:double_stone_slab2-minecraft:red_sandstone",
		"minecraft:double_stone_slab-minecraft:stonebrick",
		"minecraft:double_wooden_slab-minecraft:planks",
		"minecraft:dragon_egg-minecraft:obsidian",
		"minecraft:dropper-minecraft:wool:7",
		"minecraft:emerald_ore-minecraft:emerald_block",
		"minecraft:enchanting_table-minecraft:obsidian",
		"minecraft:end_gateway-minecraft:obsidian",
		"minecraft:end_portal_frame-minecraft:end_stone",
		"minecraft:end_portal-minecraft:obsidian",
		"minecraft:end_rod-minecraft:quartz_block",
		"minecraft:ender_chest-minecraft:obsidian",
		"minecraft:farmland-minecraft:dirt",
		"minecraft:fence_gate-minecraft:planks",
		"minecraft:fence-minecraft:planks",
		"minecraft:fire-minecraft:air",
		"minecraft:flower_pot-minecraft:hardened_clay",
		"minecraft:flowing_lava-minecraft:lava",
		"minecraft:flowing_water-minecraft:water",
		"minecraft:frosted_ice-minecraft:ice",
		"minecraft:furnace-minecraft:wool:7",
		"minecraft:glass_pane-minecraft:air",
		"minecraft:glass-minecraft:air",
		"minecraft:gold_ore-minecraft:gold_block",
		"minecraft:golden_rail-minecraft:gold_block",
		"minecraft:grass_path-minecraft:brown_mushroom_block:0",
		"minecraft:hay_block-minecraft:stained_hardened_clay:4",
		"minecraft:heavy_weighted_pressure_plate-minecraft:air",
		"minecraft:hopper-minecraft:wool:7",
		"minecraft:iron_bars-minecraft:air",
		"minecraft:iron_door-minecraft:iron_block",
		"minecraft:iron_ore-minecraft:stained_hardened_clay",
		"minecraft:iron_trapdoor-minecraft:iron_block",
		"minecraft:jukebox-minecraft:hardened_clay",
		"minecraft:jungle_door-minecraft:planks:3",
		"minecraft:jungle_fence_gate-minecraft:planks:3",
		"minecraft:jungle_fence-minecraft:planks:3",
		"minecraft:jungle_stairs-minecraft:planks:3",
		"minecraft:ladder-minecraft:air",
		"minecraft:lapis_ore-minecraft:lapis_block",
		"minecraft:leaves2-minecraft:wool:13",
		"minecraft:leaves-minecraft:wool:13",
		"minecraft:lever-minecraft:stone",
		"minecraft:light_weighted_pressure_plate-minecraft:air",
		"minecraft:lit_furnace-minecraft:wool:7",
		"minecraft:lit_pumpkin-minecraft:wool:1",
		"minecraft:lit_redstone_lamp-minecraft:stained_hardened_clay:12",
		"minecraft:lit_redstone_ore-minecraft:redstone_block",
		"minecraft:magma-minecraft:lava",
		"minecraft:melon_stem-minecraft:wool:5",
		"minecraft:mob_spawner-minecraft:stained_hardened_clay:9",
		"minecraft:mossy_cobblestone-minecraft:wool:13",
		"minecraft:mycelium-minecraft:stained_hardened_clay:3",
		"minecraft:nether_brick_fence-minecraft:nether_brick",
		"minecraft:nether_brick_stairs-minecraft:nether_brick",
		"minecraft:nether_wart-minecraft:wool:14",
		"minecraft:noteblock-minecraft:hardened_clay",
		"minecraft:oak_stairs-minecraft:planks",
		"minecraft:observer-minecraft:wool:7",
		"minecraft:piston_extension-minecraft:planks",
		"minecraft:piston_head-minecraft:planks",
		"minecraft:piston-minecraft:wool:7",
		"minecraft:portal-minecraft:stained_glass:10",
		"minecraft:potatoes-minecraft:wool:5",
		"minecraft:powered_comparator-minecraft:stonebrick",
		"minecraft:powered_repeater-minecraft:stonebrick",
		"minecraft:pumpkin_stem-minecraft:wool:5",
		"minecraft:pumpkin-minecraft:wool:1",
		"minecraft:purpur_double_slab-minecraft:purpur_block",
		"minecraft:purpur_slab-minecraft:purpur_block",
		"minecraft:purpur_stairs-minecraft:purpur_block",
		"minecraft:quartz_ore-minecraft:quartz_block",
		"minecraft:quartz_stairs-minecraft:quartz_block",
		"minecraft:rail-minecraft:iron_block",
		"minecraft:red_flower-minecraft:wool:14",
		"minecraft:red_mushroom_block-minecraft:redstone_block",
		"minecraft:red_mushroom-minecraft:wool:14",
		"minecraft:red_sandstone_stairs-minecraft:red_sandstone",
		"minecraft:redstone_lamp-minecraft:stained_hardened_clay:12",
		"minecraft:redstone_ore-minecraft:redstone_block",
		"minecraft:redstone_torch-minecraft:redstone_block",
		"minecraft:redstone_wire-minecraft:redstone_block",
		"minecraft:reeds-minecraft:stained_hardened_clay:5",
		"minecraft:repeating_command_block-minecraft:stained_hardened_clay:11",
		"minecraft:sandstone_stairs-minecraft:sandstone",
		"minecraft:sapling-minecraft:wool:13",
		"minecraft:sea_lantern-minecraft:quartz_block",
		"minecraft:skull-minecraft:air",
		"minecraft:snow_layer-minecraft:air",
		"minecraft:soul_sand-minecraft:wool:12",
		"minecraft:spruce_door-minecraft:planks:1",
		"minecraft:spruce_fence_gate-minecraft:planks:1",
		"minecraft:spruce_fence-minecraft:planks:1",
		"minecraft:spruce_stairs-minecraft:planks:1",
		"minecraft:stained_glass_pane-minecraft:air",
		"minecraft:standing_banner-minecraft:planks",
		"minecraft:standing_sign-minecraft:planks",
		"minecraft:sticky_piston-minecraft:wool:7",
		"minecraft:stone_brick_stairs-minecraft:stonebrick",
		"minecraft:stone_button-minecraft:stone",
		"minecraft:stone_pressure_plate-minecraft:air",
		"minecraft:stone_slab2-minecraft:red_sandstone",
		"minecraft:stone_slab-minecraft:stonebrick",
		"minecraft:stone_stairs-minecraft:cobblestone",
		"minecraft:structure_block-minecraft:stained_hardened_clay:11",
		"minecraft:structure_void-minecraft:air",
		"minecraft:tallgrass-minecraft:air",
		"minecraft:tnt-minecraft:wool:14",
		"minecraft:torch-minecraft:glowstone",
		"minecraft:trapdoor-minecraft:planks",
		"minecraft:trapped_chest-minecraft:stained_hardened_clay:4",
		"minecraft:tripwire_hook-minecraft:planks",
		"minecraft:tripwire-minecraft:wool",
		"minecraft:unlit_redstone_torch-minecraft:redstone_block",
		"minecraft:unpowered_comparator-minecraft:stonebrick",
		"minecraft:unpowered_repeater-minecraft:stonebrick",
		"minecraft:vine-minecraft:wool:13",
		"minecraft:wall_banner-minecraft:planks",
		"minecraft:wall_sign-minecraft:planks",
		"minecraft:waterlily-minecraft:stained_hardened_clay:5",
		"minecraft:web-minecraft:wool",
		"minecraft:wheat-minecraft:wool:5",
		"minecraft:wooden_button-minecraft:planks",
		"minecraft:wooden_door-minecraft:planks",
		"minecraft:wooden_pressure_plate-minecraft:air",
		"minecraft:wooden_slab-minecraft:planks",
		"minecraft:yellow_flower-minecraft:wool:4",
		"minecraft:cyan_shulker_box-minecraft:wool:9",
		"minecraft:end_rod-minecraft:quartz_block",
		//Shulker Boxes
		"minecraft:black_shulker_box-minecraft:wool:15",
		"minecraft:blue_shulker_box-minecraft:wool:11",
		"minecraft:silver_shulker_box-minecraft:wool:8",
		"minecraft:brown_shulker_box-minecraft:wool:12",
		"minecraft:green_shulker_box-minecraft:wool:13",
		"minecraft:yellow_shulker_box-minecraft:wool:4",
		"minecraft:white_shulker_box-minecraft:wool",
		"minecraft:gray_shulker_box-minecraft:wool:7",
		"minecraft:orange_shulker_box-minecraft:wool:1",
		"minecraft:lime_shulker_box-minecraft:wool:5",
		"minecraft:light_blue_shulker_box-minecraft:wool:3",
		"minecraft:red_shulker_box-minecraft:wool:14",
		"minecraft:pink_shulker_box-minecraft:wool:6",
		"minecraft:magenta_shulker_box-minecraft:wool:2"
	};
	public static final String[] STATE_TO_BIT_MAP_DEFAULT_VALUES = new String[]
	{
		"minecraft:cobblestone_wall:1-minecraft:mossy_cobblestone",
		"minecraft:cocoa:10-minecraft:stained_hardened_clay:1",
		"minecraft:cocoa:11-minecraft:stained_hardened_clay:1",
		"minecraft:cocoa:4-minecraft:hardened_clay",
		"minecraft:cocoa:5-minecraft:hardened_clay",
		"minecraft:cocoa:6-minecraft:hardened_clay",
		"minecraft:cocoa:7-minecraft:hardened_clay",
		"minecraft:cocoa:8-minecraft:stained_hardened_clay:1",
		"minecraft:cocoa:9-minecraft:stained_hardened_clay:1",
		"minecraft:double_stone_slab:10-minecraft:planks",
		"minecraft:double_stone_slab:11-minecraft:cobblestone",
		"minecraft:double_stone_slab:12-minecraft:stained_hardened_clay:6",
		"minecraft:double_stone_slab:14-minecraft:nether_brick",
		"minecraft:double_stone_slab:15-minecraft:quartz_block",
		"minecraft:double_stone_slab:1-minecraft:sandstone",
		"minecraft:double_stone_slab:2-minecraft:planks",
		"minecraft:double_stone_slab:3-minecraft:cobblestone",
		"minecraft:double_stone_slab:4-minecraft:stained_hardened_clay:6",
		"minecraft:double_stone_slab:6-minecraft:nether_brick",
		"minecraft:double_stone_slab:7-minecraft:quartz_block",
		"minecraft:double_stone_slab:9-minecraft:sandstone",
		"minecraft:double_wooden_slab:1-minecraft:planks:1",
		"minecraft:double_wooden_slab:2-minecraft:planks:2",
		"minecraft:double_wooden_slab:3-minecraft:planks:3",
		"minecraft:double_wooden_slab:4-minecraft:planks:4",
		"minecraft:double_wooden_slab:5-minecraft:planks:5",
		"minecraft:red_flower:1-minecraft:wool:3",
		"minecraft:red_flower:2-minecraft:wool:10",
		"minecraft:red_flower:3-minecraft:snow",
		"minecraft:red_flower:4-minecraft:wool:14",
		"minecraft:red_flower:5-minecraft:wool:1",
		"minecraft:red_flower:6-minecraft:snow",
		"minecraft:red_flower:7-minecraft:wool:6",
		"minecraft:red_flower:8-minecraft:snow",
		"minecraft:stone_slab:10-minecraft:planks",
		"minecraft:stone_slab:11-minecraft:cobblestone",
		"minecraft:stone_slab:12-minecraft:stained_hardened_clay:6",
		"minecraft:stone_slab:14-minecraft:nether_brick",
		"minecraft:stone_slab:15-minecraft:quartz_block",
		"minecraft:stone_slab:1-minecraft:sandstone",
		"minecraft:stone_slab:2-minecraft:planks",
		"minecraft:stone_slab:3-minecraft:cobblestone",
		"minecraft:stone_slab:4-minecraft:stained_hardened_clay:6",
		"minecraft:stone_slab:6-minecraft:nether_brick",
		"minecraft:stone_slab:7-minecraft:quartz_block",
		"minecraft:stone_slab:9-minecraft:sandstone",
		"minecraft:wheat:7-minecraft:melon_block",
		"minecraft:wooden_slab:10-minecraft:planks:2",
		"minecraft:wooden_slab:11-minecraft:planks:3",
		"minecraft:wooden_slab:12-minecraft:planks:4",
		"minecraft:wooden_slab:13-minecraft:planks:5",
		"minecraft:wooden_slab:1-minecraft:planks:1",
		"minecraft:wooden_slab:2-minecraft:planks:2",
		"minecraft:wooden_slab:3-minecraft:planks:3",
		"minecraft:wooden_slab:4-minecraft:planks:4",
		"minecraft:wooden_slab:5-minecraft:planks:5",
		"minecraft:wooden_slab:9-minecraft:planks:1"
	};
	
	public static void register()
	{
		if (registered)
			return;

		FabricLoader loader = FabricLoader.getInstance();
		BaublesReferences.isLoaded = loader.isModLoaded(BaublesReferences.MOD_ID);
		Path configDir = loader.getConfigDir();
		boolean client = loader.getEnvironmentType() == EnvType.CLIENT;

		boolean clientExisted = LegacyConfigurationMigrator.destinationExists(configDir, "client");
		boolean modelingExisted = LegacyConfigurationMigrator.destinationExists(configDir, "modeling_data");
		boolean sculptingExisted = LegacyConfigurationMigrator.destinationExists(configDir, "sculpting_data");
		boolean armorExisted = LegacyConfigurationMigrator.destinationExists(configDir, "armor_data");
		boolean commonExisted = LegacyConfigurationMigrator.destinationExists(configDir, "common");
		boolean serverExisted = LegacyConfigurationMigrator.destinationExists(configDir, "server");

		if (client)
		{
			configFileClient = ConfigApiJava.registerAndLoadConfig(ClientConfiguration::new, RegisterType.CLIENT);
			modelingMapConfigFile = ConfigApiJava.registerAndLoadConfig(ModelingDataConfiguration::new, RegisterType.CLIENT);
			sculptingConfigFile = ConfigApiJava.registerAndLoadConfig(SculptingDataConfiguration::new, RegisterType.CLIENT);
			chiseledArmorConfigFile = ConfigApiJava.registerAndLoadConfig(ArmorDataConfiguration::new, RegisterType.CLIENT);
			LegacyConfigurationMigrator.migrateClient(configDir, clientExisted, configFileClient);
			LegacyConfigurationMigrator.migrateModelingData(configDir, modelingExisted, modelingMapConfigFile);
			LegacyConfigurationMigrator.migrateSculptingData(configDir, sculptingExisted, sculptingConfigFile);
			LegacyConfigurationMigrator.migrateArmorData(configDir, armorExisted, chiseledArmorConfigFile);
		}
		else
		{
			configFileClient = new ClientConfiguration();
			modelingMapConfigFile = new ModelingDataConfiguration();
			sculptingConfigFile = new SculptingDataConfiguration();
			chiseledArmorConfigFile = new ArmorDataConfiguration();
		}

		configFileCommon = ConfigApiJava.registerAndLoadConfig(CommonConfiguration::new, RegisterType.BOTH);
		configFileServer = ConfigApiJava.registerAndLoadConfig(ServerConfiguration::new, RegisterType.BOTH);
		LegacyConfigurationMigrator.migrateCommon(configDir, commonExisted, configFileCommon);
		LegacyConfigurationMigrator.migrateServer(configDir, serverExisted, configFileServer);

		registered = true;
		CommonLifecycleEvents.TAGS_LOADED.register((registries, clientEnvironment) ->
		{
			tagsLoaded = true;
			reload();
		});
	}

	static void reload()
	{
		if (!registered || !tagsLoaded || applying)
			return;

		applying = true;
		try
		{
			applyConfigs();
		}
		catch (RuntimeException error)
		{
			LogHelper.getLogger().error("Configurations failed to update.", error);
		}
		finally
		{
			applying = false;
		}
	}

	private static void applyConfigs()
	{
		ClientConfiguration.Modeling modeling = configFileClient.modeling;
		Configs.saveStatesById = modeling.saveStatesById.get();
		Configs.replacementBitsUnchiselable = replacementBits(modeling.unchiselableBlockStates);
		Configs.replacementBitsInsufficient = replacementBits(modeling.insufficientBits);
		Configs.modelAreaMode = intSetting("Area Mode", modeling.areaMode, modelingMapConfigFile.areaMode);
		Configs.modelSnapMode = intSetting("Chunk-Snap Mode", modeling.chunkSnapMode, modelingMapConfigFile.chunkSnapMode);
		Configs.modelGuiOpen = booleanSetting("Open Gui Upon Read", modeling.openGuiUponRead, modelingMapConfigFile.openGuiUponRead);
		Configs.modelBlockToBitMapEntryStrings = modelingMapConfigFile.blockToBitMap.toArray(String[]::new);
		Configs.modelStateToBitMapEntryStrings = modelingMapConfigFile.stateToBitMap.toArray(String[]::new);

		ClientConfiguration.Armor armor = configFileClient.armor;
		Configs.armorMode = intSetting("Mode", armor.mode, chiseledArmorConfigFile.mode);
		Configs.armorScale = intSetting("Scale", armor.scale, chiseledArmorConfigFile.scale);
		Configs.armorMovingPartHelmet = intSetting("Helmet Moving Part", true, true, 0, chiseledArmorConfigFile.helmetMovingPart);
		Configs.armorMovingPartChestplate = intSetting("Chestplate Moving Part", true, true, 0, chiseledArmorConfigFile.chestplateMovingPart);
		Configs.armorMovingPartLeggings = intSetting("Leggings Moving Part", true, true, 0, chiseledArmorConfigFile.leggingsMovingPart);
		Configs.armorMovingPartBoots = intSetting("Boots Moving Part", true, true, 0, chiseledArmorConfigFile.bootsMovingPart);
		Configs.armorTabIndex = intSetting("Selected Tab Index", false, false, 0, chiseledArmorConfigFile.selectedTabIndex);
		Configs.armorSetTabIndex = intSetting("Selected Set Tab Index", false, false, 0, chiseledArmorConfigFile.selectedSetTabIndex);
		Configs.armorPixelTranslation = booleanSetting("Translation In Pixels", false, false, true, chiseledArmorConfigFile.translationInPixels);
		Configs.armorFullIllumination = booleanSetting("Full Illumination", false, false, false, chiseledArmorConfigFile.fullIllumination);
		Configs.armorLookAtCursor = booleanSetting("Look At Cursor", false, false, true, chiseledArmorConfigFile.lookAtCursor);
		Configs.armorTargetBits = booleanSetting("Target Bits", armor.targetBits, chiseledArmorConfigFile.targetBits);
		Configs.armorSlotsGuiExitToMainInventory = armor.exitToMainInventoryFromSlotsGui.get();
		Configs.armorModelRenderMode = armor.defaultArmorModel.get();
		Configs.armorStackModelRenderMode = armor.armorStackModel.get();
		Configs.armorButtonVisibiltyMode = armor.slotsButtonVisibility.get();
		int armorButtonXDefault = BaublesReferences.isLoaded ? 30 : 62;
		int armorButtonX = BaublesReferences.isLoaded && chiseledArmorConfigFile.armorButtonX.isDefault()
				? armorButtonXDefault : chiseledArmorConfigFile.armorButtonX.get();
		Configs.armorButtonX = new ConfigBitToolSettingInt("Armor Button X Position", false, false, armorButtonXDefault, armorButtonX);
		Configs.armorButtonY = intSetting("Armor Button Y Position", false, false, 8, chiseledArmorConfigFile.armorButtonY);
		Configs.armorZFightingBufferScale = Utility.PIXEL_F * armor.zFightingBufferScaleGlobal.get();
		Configs.armorZFightingBufferScaleRightLegOrFoot = Utility.PIXEL_F * armor.zFightingBufferScaleLegAndFoot.get();
		Configs.armorZFightingBufferTranslationFeet = Utility.PIXEL_F * armor.zFightingBufferTranslationFeet.get();

		ClientConfiguration.Sculpting sculpting = configFileClient.sculpting;
		Configs.maxSemiDiameter = sculpting.maxSemiDiameter.get();
		Configs.maxWallThickness = sculpting.maxWallThickness.get();
		Configs.displayNameDiameter = sculpting.displayNameDiameter.get();
		Configs.displayNameUseMeterUnits = sculpting.displayNameMeterUnits.get();
		Configs.semiDiameterPadding = sculpting.semiDiameterPadding.get();
		Configs.oneBitTypeInversionRequirement = sculpting.oneBitTypeInversionRequirement.get();
		Configs.sculptMode = intSetting("Sculpting Mode", sculpting.mode, sculptingConfigFile.mode);
		Configs.sculptDirection = intSetting("Direction", sculpting.direction, sculptingConfigFile.direction);
		Configs.sculptShapeTypeCurved = intSetting("Shape (curved)", sculpting.curvedShape, sculptingConfigFile.curvedShape);
		Configs.sculptShapeTypeFlat = new ConfigBitToolSettingInt("Shape (flat/straight)",
				sculpting.flatShape.perTool.get(), sculpting.flatShape.displayInChat.get(),
				flatShape(sculpting.flatShape.defaultValue.get()), flatShape(sculptingConfigFile.flatShape.get()));
		Configs.sculptTargetBitGridVertexes = booleanSetting("Target Bit Grid Vertexes",
				sculpting.targetBitGridVertices, sculptingConfigFile.targetBitGridVertices);
		Configs.sculptHollowShapeWire = booleanSetting("Hollow Shapes (wire)",
				sculpting.hollowWireShape, sculptingConfigFile.hollowWireShape);
		Configs.sculptHollowShapeSpade = booleanSetting("Hollow Shapes (spade)",
				sculpting.hollowSpadeShape, sculptingConfigFile.hollowSpadeShape);
		Configs.sculptOpenEnds = booleanSetting("Open Ends", sculpting.openEnds, sculptingConfigFile.openEnds);
		Configs.sculptSemiDiameter = intSetting("Semi-Diameter", sculpting.semiDiameter, sculptingConfigFile.semiDiameter);
		Configs.sculptWallThickness = intSetting("Wall Thickness", sculpting.wallThickness, sculptingConfigFile.wallThickness);
		Configs.sculptSetBitWire = bitSetting("Bit Type - Filter (wire)", sculpting.wireFilterBit, sculptingConfigFile.wireFilterBit);
		Configs.sculptSetBitSpade = bitSetting("Bit Type - Addition (spade)", sculpting.spadeAdditionBit, sculptingConfigFile.spadeAdditionBit);
		Configs.sculptOffsetShape = booleanSetting("Offset Shape for Placement",
				sculpting.offsetShapeForPlacement, sculptingConfigFile.offsetShapeForPlacement);

		ServerConfiguration.Sculpting serverSculpting = configFileServer.sculpting;
		Configs.placeBitsInInventory = serverSculpting.placeBitsInInventory.get();
		Configs.dropBitsInBlockspace = serverSculpting.dropBitsInBlockSpace.get();
		Configs.bitSpawnBoxContraction = serverSculpting.bitSpawnBoxContraction.get();
		Configs.dropBitsPerBlock = serverSculpting.dropBitsPerBlock.get();
		Configs.dropBitsAsFullChiseledBlocks = serverSculpting.dropBitsAsFullChiseledBlocks.get();

		for (ConfigNamed named : Configs.itemPropertyMap.values())
		{
			if (named instanceof ConfigProperty property)
			{
				ConfigSections.ItemProperty values = configFileCommon.itemProperty(property.getTitle());
				if (values != null)
					property.apply(values.takesDamage.get(), values.maxDamage.get());
			}
		}

		Configs.disableDiamondNuggetOreDict = configFileCommon.recipes.disableDiamondNuggetOreDictionary.get();
		Configs.disableIgniteEntities = configFileCommon.thrownLiquidBits.disableIgniteEntities.get();
		Configs.disableIgniteBlocks = configFileCommon.thrownLiquidBits.disableIgniteBlocks.get();
		Configs.disableExtinguishEntities = configFileCommon.thrownLiquidBits.disableExtinguishEntities.get();
		Configs.disableExtinguishBlocks = configFileCommon.thrownLiquidBits.disableExtinguishBlocks.get();

		ServerConfiguration.ThrownBits thrownBits = configFileServer.thrownBits;
		Configs.thrownBitsEnabled = thrownBits.enabled.get();
		Configs.bitBagBitSelectionMode = thrownBits.bitBagSelection.get();
		Configs.thrownBitVelocity = thrownBits.initialVelocity.get();
		Configs.thrownBitVelocityBitBag = thrownBits.initialVelocityFromBitBag.get();
		Configs.thrownBitInaccuracy = thrownBits.inaccuracy.get();
		Configs.thrownBitInaccuracyBitBag = thrownBits.inaccuracyFromBitBag.get();
		Configs.thrownBitDamage = thrownBits.damageInflicted.get();
		Configs.thrownWaterBitBlazeDamage = thrownBits.damageInflictedOnBlazes.get();
		Configs.thrownBitDamageDisable = thrownBits.disableInflictedDamage.get();
		Configs.thrownWaterBitBlazeDamageDisable = thrownBits.disableInflictedBlazeDamage.get();
		Configs.thrownLavaBitBurnTime = thrownBits.entityBurnTime.get();

		ClientConfiguration.Overlays overlays = configFileClient.overlays;
		Configs.disableOverlays = overlays.disableRendering.get();
		Configs.rotationPeriod = overlays.rotationPeriod.get();
		Configs.mirrorPeriod = overlays.mirrorPeriod.get();
		Configs.mirrorAmplitude = overlays.mirrorAmplitude.get();
		Configs.translationScalePeriod = overlays.translationScalePeriod.get();
		Configs.translationDistance = overlays.translationDistance.get();
		Configs.translationOffsetDistance = overlays.translationOffsetDistance.get();
		Configs.translationFadeDistance = overlays.translationFadeDistance.get();
		Configs.translationMovementPeriod = overlays.translationMovementPeriod.get();

		applyShape(Configs.itemShapes[0], configFileClient.shapes.bitRemovalBoundingBox);
		applyShape(Configs.itemShapes[1], configFileClient.shapes.bitAdditionBoundingBox);
		applyShape(Configs.itemShapes[2], configFileClient.shapes.bitRemovalEnvelopedShape);
		applyShape(Configs.itemShapes[3], configFileClient.shapes.bitAdditionEnvelopedShape);
		Configs.initModelingBitMaps();
	}

	public static void setIntSetting(ConfigBitToolSettingInt setting, int value)
	{
		ValidatedInt target;
		ExtraBitManipulationConfig owner;
		if (setting == Configs.modelAreaMode) { target = modelingMapConfigFile.areaMode; owner = modelingMapConfigFile; }
		else if (setting == Configs.modelSnapMode) { target = modelingMapConfigFile.chunkSnapMode; owner = modelingMapConfigFile; }
		else if (setting == Configs.sculptMode) { target = sculptingConfigFile.mode; owner = sculptingConfigFile; }
		else if (setting == Configs.sculptDirection) { target = sculptingConfigFile.direction; owner = sculptingConfigFile; }
		else if (setting == Configs.sculptShapeTypeCurved) { target = sculptingConfigFile.curvedShape; owner = sculptingConfigFile; }
		else if (setting == Configs.sculptShapeTypeFlat) { target = sculptingConfigFile.flatShape; owner = sculptingConfigFile; value = flatShape(value); }
		else if (setting == Configs.sculptSemiDiameter) { target = sculptingConfigFile.semiDiameter; owner = sculptingConfigFile; }
		else if (setting == Configs.sculptWallThickness) { target = sculptingConfigFile.wallThickness; owner = sculptingConfigFile; }
		else if (setting == Configs.armorMode) { target = chiseledArmorConfigFile.mode; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorScale) { target = chiseledArmorConfigFile.scale; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorMovingPartHelmet) { target = chiseledArmorConfigFile.helmetMovingPart; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorMovingPartChestplate) { target = chiseledArmorConfigFile.chestplateMovingPart; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorMovingPartLeggings) { target = chiseledArmorConfigFile.leggingsMovingPart; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorMovingPartBoots) { target = chiseledArmorConfigFile.bootsMovingPart; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorTabIndex) { target = chiseledArmorConfigFile.selectedTabIndex; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorSetTabIndex) { target = chiseledArmorConfigFile.selectedSetTabIndex; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorButtonX) { target = chiseledArmorConfigFile.armorButtonX; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorButtonY) { target = chiseledArmorConfigFile.armorButtonY; owner = chiseledArmorConfigFile; }
		else throw new IllegalArgumentException("Unknown integer config setting: " + setting.getTitle());
		target.validateAndSet(value);
		saveAndReload(owner);
	}

	public static void setBooleanSetting(ConfigBitToolSettingBoolean setting, boolean value)
	{
		ValidatedBoolean target;
		ExtraBitManipulationConfig owner;
		if (setting == Configs.modelGuiOpen) { target = modelingMapConfigFile.openGuiUponRead; owner = modelingMapConfigFile; }
		else if (setting == Configs.sculptTargetBitGridVertexes) { target = sculptingConfigFile.targetBitGridVertices; owner = sculptingConfigFile; }
		else if (setting == Configs.sculptHollowShapeWire) { target = sculptingConfigFile.hollowWireShape; owner = sculptingConfigFile; }
		else if (setting == Configs.sculptHollowShapeSpade) { target = sculptingConfigFile.hollowSpadeShape; owner = sculptingConfigFile; }
		else if (setting == Configs.sculptOpenEnds) { target = sculptingConfigFile.openEnds; owner = sculptingConfigFile; }
		else if (setting == Configs.sculptOffsetShape) { target = sculptingConfigFile.offsetShapeForPlacement; owner = sculptingConfigFile; }
		else if (setting == Configs.armorTargetBits) { target = chiseledArmorConfigFile.targetBits; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorPixelTranslation) { target = chiseledArmorConfigFile.translationInPixels; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorFullIllumination) { target = chiseledArmorConfigFile.fullIllumination; owner = chiseledArmorConfigFile; }
		else if (setting == Configs.armorLookAtCursor) { target = chiseledArmorConfigFile.lookAtCursor; owner = chiseledArmorConfigFile; }
		else throw new IllegalArgumentException("Unknown boolean config setting: " + setting.getTitle());
		target.validateAndSet(value);
		saveAndReload(owner);
	}

	public static void setBitStackSetting(ConfigBitStack setting, BlockState state)
	{
		setBitStackSetting(setting, LegacyBlockStateMigration.toConfigString(state));
	}

	public static void setBitStackSetting(ConfigBitStack setting, String state)
	{
		ValidatedString target;
		if (setting == Configs.sculptSetBitWire)
			target = sculptingConfigFile.wireFilterBit;
		else if (setting == Configs.sculptSetBitSpade)
			target = sculptingConfigFile.spadeAdditionBit;
		else
			throw new IllegalArgumentException("Unknown bit-stack config setting: " + setting.getTitle());
		target.validateAndSet(state == null || state.isBlank() ? "minecraft:air" : state);
		saveAndReload(sculptingConfigFile);
	}

	public static void setModelingMappings(boolean stateMap, String[] entries)
	{
		(stateMap ? modelingMapConfigFile.stateToBitMap : modelingMapConfigFile.blockToBitMap)
				.validateAndSet(Arrays.asList(entries.clone()));
		saveAndReload(modelingMapConfigFile);
	}

	public static void setArmorButtonPosition(int x, int y)
	{
		chiseledArmorConfigFile.armorButtonX.validateAndSet(x);
		chiseledArmorConfigFile.armorButtonY.validateAndSet(y);
		saveAndReload(chiseledArmorConfigFile);
	}

	private static void saveAndReload(ExtraBitManipulationConfig config)
	{
		config.save();
		reload();
	}

	private static ConfigReplacementBits replacementBits(ConfigSections.ReplacementBits settings)
	{
		String state = settings.defaultReplacementBit.get();
		ConfigBitStack bit = new ConfigBitStack("", false, false, state, "minecraft:redstone_block", state);
		bit.init();
		return new ConfigReplacementBits(bit, settings.useDefaultReplacementBit.get(),
				settings.useAnyBitsAsReplacements.get(), settings.useAirAsReplacement.get());
	}

	private static ConfigBitToolSettingInt intSetting(String name, ConfigSections.IntToolSetting settings, ValidatedInt current)
	{
		return intSetting(name, settings.perTool.get(), settings.displayInChat.get(), settings.defaultValue.get(), current);
	}

	private static ConfigBitToolSettingInt intSetting(String name, boolean perTool, boolean displayInChat,
			int defaultValue, ValidatedInt current)
	{
		return new ConfigBitToolSettingInt(name, perTool, displayInChat, defaultValue, current.get());
	}

	private static ConfigBitToolSettingBoolean booleanSetting(String name,
			ConfigSections.BooleanToolSetting settings, ValidatedBoolean current)
	{
		return booleanSetting(name, settings.perTool.get(), settings.displayInChat.get(), settings.defaultValue.get(), current);
	}

	private static ConfigBitToolSettingBoolean booleanSetting(String name, boolean perTool, boolean displayInChat,
			boolean defaultValue, ValidatedBoolean current)
	{
		return new ConfigBitToolSettingBoolean(name, perTool, displayInChat, defaultValue, current.get());
	}

	private static ConfigBitStack bitSetting(String name, ConfigSections.StringToolSetting settings, ValidatedString current)
	{
		ConfigBitStack bit = new ConfigBitStack(name, settings.perTool.get(), settings.displayInChat.get(),
				settings.defaultValue.get(), "minecraft:air", current.get());
		bit.init();
		return bit;
	}

	private static void applyShape(ConfigShapeRender target, ConfigSections.ShapeRender settings)
	{
		target.apply(settings.renderOuterShape.get(), settings.renderInnerShape.get(),
				settings.outerShapeAlpha.get(), settings.innerShapeAlpha.get(), settings.red.get(),
				settings.green.get(), settings.blue.get(), settings.lineWidth.get());
	}

	private static int flatShape(int value)
	{
		return value == 6 ? 6 : 3;
	}
}
