package com.phylogeny.extrabitmanipulation.config;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.validation.ValidatedField;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Imports the six Forge 1.12.2 .cfg files once, leaving the originals untouched. */
final class LegacyConfigurationMigrator
{
	private static final Logger LOGGER = LoggerFactory.getLogger(LegacyConfigurationMigrator.class);
	private static final Pattern SCALAR = Pattern.compile("^([BIDS]):(.+?)=(.*)$");
	private static final Pattern LIST = Pattern.compile("^S:(.+?)\\s*<$");
	private static final String LEGACY_DIRECTORY = Reference.MOD_NAME.replace(" ", "");

	private LegacyConfigurationMigrator()
	{
	}

	static boolean destinationExists(Path configDir, String name)
	{
		return Files.exists(configDir.resolve(Reference.MOD_ID).resolve(name + ".toml"));
	}

	static boolean migrateClient(Path configDir, boolean destinationExisted, ClientConfiguration config)
	{
		return migrate(configDir, "client", destinationExisted, config, values ->
		{
			ClientConfiguration.Modeling modeling = config.modeling;
			set(values, ConfigHandlerExtraBitManipulation.MODELING_TOOL_SETTINGS, "Save States By ID", modeling.saveStatesById);
			migrateReplacement(values, ConfigHandlerExtraBitManipulation.UNCHISELABLE_BLOCK_STATES, modeling.unchiselableBlockStates);
			migrateReplacement(values, ConfigHandlerExtraBitManipulation.INSUFFICIENT_BITS, modeling.insufficientBits);
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_MODEL, "Area Mode", modeling.areaMode,
					new String[]{"Centered", "Corner", "Drawn"}, new int[]{0, 1, 2});
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_MODEL, "Chunk-Snap Mode", modeling.chunkSnapMode,
					new String[]{"Off", "Snap-to-Chunk XZ", "Snap-to-Chunk XYZ"}, new int[]{0, 1, 2});
			migrateBooleanTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_MODEL, "Open Gui Upon Read", modeling.openGuiUponRead);

			ClientConfiguration.Armor armor = config.armor;
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_ARMOR, "Mode", armor.mode,
					new String[]{"Template Creation", "Block Collection"}, new int[]{0, 1});
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_ARMOR, "Scale", armor.scale,
					new String[]{"1:1", "1:2", "1:4"}, new int[]{0, 1, 2});
			migrateBooleanTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_ARMOR, "Target Bits", armor.targetBits);
			set(values, ConfigHandlerExtraBitManipulation.ARMOR_SETTINGS, "Exit To Main Inventory From Slots GUI", armor.exitToMainInventoryFromSlotsGui);
			setEnum(values, ConfigHandlerExtraBitManipulation.ARMOR_SETTINGS, "Render Default Armor Model", armor.defaultArmorModel);
			setEnum(values, ConfigHandlerExtraBitManipulation.ARMOR_SETTINGS, "Rendered Armor Stack Models", armor.armorStackModel);
			setEnum(values, ConfigHandlerExtraBitManipulation.ARMOR_SETTINGS, "Show Armor Slots Inventory Button", armor.slotsButtonVisibility);
			set(values, ConfigHandlerExtraBitManipulation.ARMOR_SETTINGS, "Z-Fighting Buffer Scale - Global", armor.zFightingBufferScaleGlobal);
			set(values, ConfigHandlerExtraBitManipulation.ARMOR_SETTINGS, "Z-Fighting Buffer Scale - Leg & Foot", armor.zFightingBufferScaleLegAndFoot);
			set(values, ConfigHandlerExtraBitManipulation.ARMOR_SETTINGS, "Z-Fighting Buffer Translation - Feet", armor.zFightingBufferTranslationFeet);

			ClientConfiguration.Sculpting sculpting = config.sculpting;
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Max Semi-Diameter", sculpting.maxSemiDiameter);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Max Wall Thickness", sculpting.maxWallThickness);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Display Name Diameter", sculpting.displayNameDiameter);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Display Name Meter Units", sculpting.displayNameMeterUnits);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Semi-Diameter Padding", sculpting.semiDiameterPadding);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "One Bit Type Inversion Requirement", sculpting.oneBitTypeInversionRequirement);
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Sculpting Mode", sculpting.mode,
					new String[]{"Local", "Global", "Drawn"}, new int[]{0, 1, 2});
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Direction", sculpting.direction,
					new String[]{"Down", "Up", "North", "South", "West", "East"}, new int[]{0, 1, 2, 3, 4, 5});
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Shape (curved)", sculpting.curvedShape,
					new String[]{"Sphere", "Cylinder", "Cone"}, new int[]{0, 1, 2});
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Shape (flat/straight)", sculpting.flatShape,
					new String[]{"Cube", "Square Pyramid"}, new int[]{3, 6});
			migrateBooleanTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Target Bit Grid Vertexes", sculpting.targetBitGridVertices);
			migrateBooleanTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Hollow Shapes (wire)", sculpting.hollowWireShape);
			migrateBooleanTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Hollow Shapes (spade)", sculpting.hollowSpadeShape);
			migrateBooleanTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Open Ends", sculpting.openEnds);
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Semi-Diameter", sculpting.semiDiameter, null, null);
			migrateIntTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Wall Thickness", sculpting.wallThickness, null, null);
			migrateStringTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Bit Type - Filter (wire)", sculpting.wireFilterBit);
			migrateStringTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Bit Type - Addition (spade)", sculpting.spadeAdditionBit);
			migrateBooleanTool(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT, "Offset Shape for Placement", sculpting.offsetShapeForPlacement);

			ClientConfiguration.Overlays overlays = config.overlays;
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Disable Overlay Rendering", overlays.disableRendering);
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Rotation Period", overlays.rotationPeriod);
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Mirror Oscillation Period", overlays.mirrorPeriod);
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Mirror Oscillation Amplitude", overlays.mirrorAmplitude);
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Translation Scale Period", overlays.translationScalePeriod);
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Arrow Movement Distance", overlays.translationDistance);
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Arrow Spacing", overlays.translationOffsetDistance);
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Arrow Fade Distance", overlays.translationFadeDistance);
			set(values, ConfigHandlerExtraBitManipulation.RENDER_OVERLAYS, "Arrow Movement Period", overlays.translationMovementPeriod);

			migrateShape(values, "Bit Removal Bounding Box", config.shapes.bitRemovalBoundingBox);
			migrateShape(values, "Bit Addition Bounding Box", config.shapes.bitAdditionBoundingBox);
			migrateShape(values, "Bit Removal Enveloped Shape", config.shapes.bitRemovalEnvelopedShape);
			migrateShape(values, "Bit Addition Enveloped Shape", config.shapes.bitAdditionEnvelopedShape);
		});
	}

	static boolean migrateServer(Path configDir, boolean destinationExisted, ServerConfiguration config)
	{
		return migrate(configDir, "server", destinationExisted, config, values ->
		{
			ServerConfiguration.Sculpting sculpting = config.sculpting;
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Place Bits In Inventory", sculpting.placeBitsInInventory);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Drop Bits In Block Space", sculpting.dropBitsInBlockSpace);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Bit Spawn Box Contraction", sculpting.bitSpawnBoxContraction);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Drop Bits Per Block", sculpting.dropBitsPerBlock);
			set(values, ConfigHandlerExtraBitManipulation.SCULPTING_WRENCH_SETTINGS, "Drop Bits As Full Chiseled Blocks", sculpting.dropBitsAsFullChiseledBlocks);

			ServerConfiguration.ThrownBits thrown = config.thrownBits;
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Enabled", thrown.enabled);
			setEnum(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Bit Bag Thrown Bit Selection", thrown.bitBagSelection);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Initial Velocity", thrown.initialVelocity);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Initial Velocity From Bit Bag", thrown.initialVelocityFromBitBag);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Inaccuracy", thrown.inaccuracy);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Inaccuracy From Bit Bag", thrown.inaccuracyFromBitBag);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Damage Inflicted", thrown.damageInflicted);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Damage Inflicted On Blazes", thrown.damageInflictedOnBlazes);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Disable Inflicted Damage", thrown.disableInflictedDamage);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Disable Inflicted Blaze Damage", thrown.disableInflictedBlazeDamage);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Entity Burn Time", thrown.entityBurnTime);
		});
	}

	static boolean migrateCommon(Path configDir, boolean destinationExisted, CommonConfiguration config)
	{
		return migrate(configDir, "common", destinationExisted, config, values ->
		{
			migrateItemProperty(values, "Bit Wrench", config.itemProperties.bitWrench);
			migrateItemProperty(values, "Curved Sculpting Wire", config.itemProperties.curvedSculptingWire);
			migrateItemProperty(values, "Straight Sculpting Wire", config.itemProperties.straightSculptingWire);
			migrateItemProperty(values, "Curved Sculpting Spade", config.itemProperties.curvedSculptingSpade);
			migrateItemProperty(values, "Flat Sculpting Spade", config.itemProperties.flatSculptingSpade);
			migrateItemProperty(values, "Modeling Tool", config.itemProperties.modelingTool);
			set(values, ConfigHandlerExtraBitManipulation.RECIPES_DISABLE, "Disable Diamond Nugget Ore Dict",
					config.recipes.disableDiamondNuggetOreDictionary);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Disable Ignite Entities", config.thrownLiquidBits.disableIgniteEntities);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Disable Ignite Blocks", config.thrownLiquidBits.disableIgniteBlocks);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Disable Extinguish Entities", config.thrownLiquidBits.disableExtinguishEntities);
			set(values, ConfigHandlerExtraBitManipulation.THROWN_BIT_PROPERTIES, "Disable Extinguish Blocks", config.thrownLiquidBits.disableExtinguishBlocks);
		});
	}

	static boolean migrateModelingData(Path configDir, boolean destinationExisted, ModelingDataConfiguration config)
	{
		return migrate(configDir, "modeling_data", destinationExisted, config, values ->
		{
			set(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_MODEL, "Area Mode", config.areaMode);
			set(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_MODEL, "Chunk-Snap Mode", config.chunkSnapMode);
			set(values, ConfigHandlerExtraBitManipulation.DATA_CATAGORY_MODEL, "Open Gui Upon Read", config.openGuiUponRead);
			set(values, ConfigHandlerExtraBitManipulation.MODELING_TOOL_MANUAL_MAPPINGS,
					ConfigHandlerExtraBitManipulation.BLOCK_TO_BIT_MAP, config.blockToBitMap);
			set(values, ConfigHandlerExtraBitManipulation.MODELING_TOOL_MANUAL_MAPPINGS,
					ConfigHandlerExtraBitManipulation.STATE_TO_BIT_MAP, config.stateToBitMap);
		});
	}

	static boolean migrateSculptingData(Path configDir, boolean destinationExisted, SculptingDataConfiguration config)
	{
		return migrate(configDir, "sculpting_data", destinationExisted, config, values ->
		{
			String category = ConfigHandlerExtraBitManipulation.DATA_CATAGORY_SCULPT;
			set(values, category, "Sculpting Mode", config.mode);
			set(values, category, "Direction", config.direction);
			set(values, category, "Shape (curved)", config.curvedShape);
			setFlatShape(values, category, "Shape (flat/straight)", config.flatShape);
			set(values, category, "Target Bit Grid Vertexes", config.targetBitGridVertices);
			set(values, category, "Hollow Shapes (wire)", config.hollowWireShape);
			set(values, category, "Hollow Shapes (spade)", config.hollowSpadeShape);
			set(values, category, "Open Ends", config.openEnds);
			set(values, category, "Semi-Diameter", config.semiDiameter);
			set(values, category, "Wall Thickness", config.wallThickness);
			set(values, category, "Bit Type - Filter (wire)", config.wireFilterBit);
			set(values, category, "Bit Type - Addition (spade)", config.spadeAdditionBit);
			set(values, category, "Offset Shape for Placement", config.offsetShapeForPlacement);
		});
	}

	static boolean migrateArmorData(Path configDir, boolean destinationExisted, ArmorDataConfiguration config)
	{
		return migrate(configDir, "armor_data", destinationExisted, config, values ->
		{
			String category = ConfigHandlerExtraBitManipulation.DATA_CATAGORY_ARMOR;
			set(values, category, "Mode", config.mode);
			set(values, category, "Scale", config.scale);
			set(values, category, "Helmet Moving Part", config.helmetMovingPart);
			set(values, category, "Chestplate Moving Part", config.chestplateMovingPart);
			set(values, category, "Leggings Moving Part", config.leggingsMovingPart);
			set(values, category, "Boots Moving Part", config.bootsMovingPart);
			set(values, category, "Target Bits", config.targetBits);
			set(values, category, "Selected Tab Index", config.selectedTabIndex);
			set(values, category, "Selected Set Tab Index", config.selectedSetTabIndex);
			set(values, category, "Translation In Pixels", config.translationInPixels);
			set(values, category, "Full Illumination", config.fullIllumination);
			set(values, category, "Look At Cursor", config.lookAtCursor);
			setFirst(values, category, new String[]{"Armor Button X Position With Baubles Loaded", "Armor Button X Position"}, config.armorButtonX);
			setFirst(values, category, new String[]{"Armor Button Y Position With Baubles Loaded", "Armor Button Y Position"}, config.armorButtonY);
		});
	}

	private static boolean migrate(Path configDir, String name, boolean destinationExisted, Config config,
			Consumer<LegacyValues> importer)
	{
		Path legacyFile = configDir.resolve(LEGACY_DIRECTORY).resolve(name + ".cfg");
		if (destinationExisted || !Files.isRegularFile(legacyFile))
			return false;

		try
		{
			LegacyValues values = parse(Files.readAllLines(legacyFile));
			importer.accept(values);
			if (values.applied == 0)
				return false;
			config.save();
			LOGGER.info("Imported legacy configuration from {}; the original file was kept", legacyFile);
			return true;
		}
		catch (IOException | RuntimeException error)
		{
			LOGGER.warn("Unable to import legacy configuration from {}; the original file was kept", legacyFile, error);
			return false;
		}
	}

	private static LegacyValues parse(List<String> lines)
	{
		LegacyValues values = new LegacyValues();
		String category = "general";
		for (int i = 0; i < lines.size(); i++)
		{
			String line = lines.get(i).trim();
			if (line.isEmpty() || line.startsWith("#"))
				continue;
			if (line.endsWith("{"))
			{
				category = unquote(line.substring(0, line.length() - 1).trim());
				continue;
			}
			if (line.equals("}"))
			{
				category = "general";
				continue;
			}

			Matcher list = LIST.matcher(line);
			if (list.matches())
			{
				List<String> entries = new ArrayList<>();
				while (++i < lines.size())
				{
					String entry = lines.get(i).trim();
					if (entry.equals(">"))
						break;
					if (!entry.isEmpty() && !entry.startsWith("#"))
						entries.add(unescape(entry));
				}
				values.lists.put(key(category, unquote(list.group(1).trim())), entries);
				continue;
			}

			Matcher scalar = SCALAR.matcher(line);
			if (scalar.matches())
				values.scalars.put(key(category, unquote(scalar.group(2).trim())), unescape(scalar.group(3).trim()));
		}
		return values;
	}

	private static void migrateReplacement(LegacyValues values, String category, ConfigSections.ReplacementBits settings)
	{
		set(values, category, "Default Replacement Bit", settings.defaultReplacementBit);
		set(values, category, "1st Check: Use Default Replacement Bit", settings.useDefaultReplacementBit);
		set(values, category, "2nd Check: Use Any Bit As Replacement", settings.useAnyBitsAsReplacements);
		set(values, category, "3rd Check: Use Air As Replacement", settings.useAirAsReplacement);
	}

	private static void migrateBooleanTool(LegacyValues values, String category, String name,
			ConfigSections.BooleanToolSetting setting)
	{
		migrateToolFlags(values, category, name, setting.perTool, setting.displayInChat);
		set(values, ConfigHandlerExtraBitManipulation.BIT_TOOL_DEFAULT_VALUES + " " + category, name, setting.defaultValue);
	}

	private static void migrateIntTool(LegacyValues values, String category, String name,
			ConfigSections.IntToolSetting setting, String[] choices, int[] choiceValues)
	{
		migrateToolFlags(values, category, name, setting.perTool, setting.displayInChat);
		String defaults = ConfigHandlerExtraBitManipulation.BIT_TOOL_DEFAULT_VALUES + " " + category;
		if (choices == null)
			set(values, defaults, name, setting.defaultValue);
		else
			setChoice(values, defaults, name, setting.defaultValue, choices, choiceValues);
	}

	private static void migrateStringTool(LegacyValues values, String category, String name,
			ConfigSections.StringToolSetting setting)
	{
		migrateToolFlags(values, category, name, setting.perTool, setting.displayInChat);
		set(values, ConfigHandlerExtraBitManipulation.BIT_TOOL_DEFAULT_VALUES + " " + category, name, setting.defaultValue);
	}

	private static void migrateToolFlags(LegacyValues values, String category, String name,
			ValidatedBoolean perTool, ValidatedBoolean displayInChat)
	{
		set(values, ConfigHandlerExtraBitManipulation.BIT_TOOL_PER_TOOL_OR_PER_CLIENT + " " + category, name, perTool);
		set(values, ConfigHandlerExtraBitManipulation.BIT_TOOL_DISPLAY_IN_CHAT + " " + category, name, displayInChat);
	}

	private static void migrateItemProperty(LegacyValues values, String title, ConfigSections.ItemProperty property)
	{
		String category = title + " Properties";
		set(values, category, "Takes Damage", property.takesDamage);
		set(values, category, "Max Damage", property.maxDamage);
	}

	private static void migrateShape(LegacyValues values, String category, ConfigSections.ShapeRender shape)
	{
		String name = category.substring(category.lastIndexOf(' ') + 1);
		set(values, category, "Render Outer " + name, shape.renderOuterShape);
		set(values, category, "Render Inner " + name, shape.renderInnerShape);
		set(values, category, "Alpha Outer " + name, shape.outerShapeAlpha);
		set(values, category, "Alpha Inner " + name, shape.innerShapeAlpha);
		set(values, category, "Color - Red", shape.red);
		set(values, category, "Color - Green", shape.green);
		set(values, category, "Color - Blue", shape.blue);
		set(values, category, "Line Width", shape.lineWidth);
	}

	private static void set(LegacyValues values, String category, String name, ValidatedBoolean field)
	{
		String raw = values.scalar(category, name);
		if (raw == null || !(raw.equalsIgnoreCase("true") || raw.equalsIgnoreCase("false")))
			return;
		set(values, field, Boolean.parseBoolean(raw));
	}

	private static void set(LegacyValues values, String category, String name, ValidatedInt field)
	{
		String raw = values.scalar(category, name);
		if (raw == null)
			return;
		try
		{
			set(values, field, Integer.parseInt(raw));
		}
		catch (NumberFormatException ignored)
		{
		}
	}

	private static void set(LegacyValues values, String category, String name, ValidatedFloat field)
	{
		String raw = values.scalar(category, name);
		if (raw == null)
			return;
		try
		{
			set(values, field, Float.parseFloat(raw));
		}
		catch (NumberFormatException ignored)
		{
		}
	}

	private static void set(LegacyValues values, String category, String name, ValidatedDouble field)
	{
		String raw = values.scalar(category, name);
		if (raw == null)
			return;
		try
		{
			set(values, field, Double.parseDouble(raw));
		}
		catch (NumberFormatException ignored)
		{
		}
	}

	private static void set(LegacyValues values, String category, String name, ValidatedString field)
	{
		String raw = values.scalar(category, name);
		if (raw != null)
			set(values, field, raw);
	}

	private static void set(LegacyValues values, String category, String name, ValidatedList<String> field)
	{
		List<String> raw = values.list(category, name);
		if (raw != null)
			set(values, field, raw);
	}

	private static <T> void set(LegacyValues values, ValidatedField<T> field, T value)
	{
		field.validateAndSet(value);
		values.applied++;
	}

	private static void setChoice(LegacyValues values, String category, String name, ValidatedInt field,
			String[] choices, int[] choiceValues)
	{
		String raw = values.scalar(category, name);
		if (raw == null)
			return;
		for (int i = 0; i < choices.length; i++)
		{
			if (choices[i].equalsIgnoreCase(raw))
			{
				set(values, field, choiceValues[i]);
				return;
			}
		}
	}

	private static void setFlatShape(LegacyValues values, String category, String name, ValidatedInt field)
	{
		String raw = values.scalar(category, name);
		if (raw == null)
			return;
		try
		{
			int value = Integer.parseInt(raw);
			set(values, field, value == 1 || value == 4 || value == 6 ? 6 : 3);
		}
		catch (NumberFormatException ignored)
		{
		}
	}

	private static <E extends Enum<E>> void setEnum(LegacyValues values, String category, String name,
			ValidatedEnum<E> field)
	{
		String raw = values.scalar(category, name);
		if (raw == null)
			return;
		for (E value : field.get().getDeclaringClass().getEnumConstants())
		{
			if (value.name().equalsIgnoreCase(raw) || enumTitle(value).equalsIgnoreCase(raw))
			{
				set(values, field, value);
				return;
			}
		}
	}

	private static String enumTitle(Enum<?> value)
	{
		StringBuilder title = new StringBuilder();
		for (String part : value.name().split("_"))
		{
			if (!title.isEmpty())
				title.append(' ');
			title.append(part.charAt(0)).append(part.substring(1).toLowerCase(Locale.ROOT));
		}
		return title.toString().replace("Ebm", "EBM").replace("Cnb", "C&B");
	}

	private static void setFirst(LegacyValues values, String category, String[] names, ValidatedInt field)
	{
		for (String name : names)
		{
			if (values.scalar(category, name) != null)
			{
				set(values, category, name, field);
				return;
			}
		}
	}

	private static String key(String category, String name)
	{
		return category.trim().toLowerCase(Locale.ROOT) + '\u0000' + name.trim().toLowerCase(Locale.ROOT);
	}

	private static String unquote(String value)
	{
		return value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")
				? unescape(value.substring(1, value.length() - 1)) : value;
	}

	private static String unescape(String value)
	{
		return value.replace("\\\"", "\"").replace("\\\\", "\\");
	}

	private static final class LegacyValues
	{
		private final Map<String, String> scalars = new HashMap<>();
		private final Map<String, List<String>> lists = new HashMap<>();
		private int applied;

		private String scalar(String category, String name)
		{
			return scalars.get(key(category, name));
		}

		private List<String> list(String category, String name)
		{
			return lists.get(key(category, name));
		}
	}

	public static void main(String[] args)
	{
		LegacyValues values = parse(List.of("\"Test Category\" {", "B:\"Flag\"=true", "S:Entries <", "one", "two", ">", "}"));
		assert "true".equals(values.scalar("Test Category", "Flag"));
		assert values.list("Test Category", "Entries").equals(List.of("one", "two"));
	}
}
