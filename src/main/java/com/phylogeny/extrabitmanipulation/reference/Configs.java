package com.phylogeny.extrabitmanipulation.reference;

import com.phylogeny.extrabitmanipulation.config.ConfigBitToolSettingBoolean;
import com.phylogeny.extrabitmanipulation.config.ConfigBitToolSettingInt;
import com.phylogeny.extrabitmanipulation.config.ConfigHandlerExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.config.ConfigNamed;
import com.phylogeny.extrabitmanipulation.config.ConfigReplacementBits;
import com.phylogeny.extrabitmanipulation.config.ConfigShapeRender;
import com.phylogeny.extrabitmanipulation.config.ConfigShapeRenderPair;
import com.phylogeny.extrabitmanipulation.init.ModelRegistration.ArmorModelRenderMode;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.state.BlockState;
import mod.chiselsandbits.api.IBitBrush;

import java.util.HashMap;
import java.util.Map;

/**
 * Configs - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 설정 값 참조 클래스
 * 실제 값은 ConfigHandlerExtraBitManipulation에서 관리됨
 */
public class Configs {

	// ===== CHISELED ARMOR SETTINGS =====
	public static ArmorModelRenderMode armorModelRenderMode = ArmorModelRenderMode.IF_EMPTY;
	public static boolean armorSlotsGuiExitToMainInventory = true;
	public static boolean dropChiseledArmorOnDeath = true;
	public static float armorZFightingBufferScale = 0.01f;
	public static float armorZFightingBufferScaleRightLegOrFoot = 0.01f;
	public static float armorZFightingBufferTranslationFeet = 0.0f;
	public static ConfigBitToolSettingInt armorMode;
	public static ConfigBitToolSettingInt armorScale;
	public static ConfigBitToolSettingInt armorMovingPartHelmet;
	public static ConfigBitToolSettingInt armorMovingPartChestplate;
	public static ConfigBitToolSettingInt armorMovingPartLeggings;
	public static ConfigBitToolSettingInt armorMovingPartBoots;
	public static ConfigBitToolSettingInt armorTabIndex;
	public static ConfigBitToolSettingInt armorSetTabIndex;
	public static ConfigBitToolSettingBoolean armorTargetBits;
	public static ConfigBitToolSettingBoolean armorPixelTranslation;
	public static ConfigBitToolSettingBoolean armorFullIllumination;
	public static ConfigBitToolSettingBoolean armorLookAtCursor;
	public static ConfigBitToolSettingInt armorButtonX;
	public static ConfigBitToolSettingInt armorButtonY;

	// ===== MODELING TOOL SETTINGS =====
	public static boolean saveStatesById = true;
	public static ConfigReplacementBits replacementBitsUnchiselable;
	public static ConfigReplacementBits replacementBitsInsufficient;
	public static ConfigBitToolSettingInt modelAreaMode;
	public static ConfigBitToolSettingInt modelSnapMode;
	public static ConfigBitToolSettingBoolean modelGuiOpen;
	public static String[] modelBlockToBitMapEntryStrings = new String[0];
	public static String[] modelStateToBitMapEntryStrings = new String[0];
	public static Map<BlockState, IBitBrush> modelBlockToBitMap = new HashMap<>();
	public static Map<BlockState, IBitBrush> modelStateToBitMap = new HashMap<>();

	// ===== SCULPTING TOOL SETTINGS =====
	public static boolean displayNameDiameter = true;
	public static boolean displayNameUseMeterUnits = false;
	public static float semiDiameterPadding = 0.5f;
	public static int maxSemiDiameter = 16;
	public static int maxWallThickness = 8;
	public static boolean oneBitTypeInversionRequirement = false;
	public static ConfigBitToolSettingInt sculptMode;
	public static ConfigBitToolSettingInt sculptDirection;
	public static ConfigBitToolSettingInt sculptShapeTypeCurved;
	public static ConfigBitToolSettingInt sculptShapeTypeFlat;
	public static ConfigBitToolSettingBoolean sculptTargetBitGridVertexes;
	public static ConfigBitToolSettingInt sculptSemiDiameter;
	public static ConfigBitToolSettingBoolean sculptHollowShapeWire;
	public static ConfigBitToolSettingBoolean sculptHollowShapeSpade;
	public static ConfigBitToolSettingBoolean sculptOpenEnds;
	public static ConfigBitToolSettingInt sculptWallThickness;
	public static ConfigBitToolSettingBoolean sculptOffsetShape;

	// ===== BIT HANDLING =====
	public static boolean placeBitsInInventory() {
		return ConfigHandlerExtraBitManipulation.getPlaceBitsInInventory();
	}

	public static boolean dropBitsInBlockspace() {
		return ConfigHandlerExtraBitManipulation.getDropBitsInBlockspace();
	}

	public static boolean dropBitsAsFullChiseledBlocks() {
		return ConfigHandlerExtraBitManipulation.getDropBitsAsFullChiseledBlocks();
	}

	public static float bitSpawnBoxContraction = 0.25f;
	public static boolean dropBitsPerBlock = false;

	// ===== ITEM PROPERTIES =====
	public static Map<Item, ConfigNamed> itemPropertyMap = new HashMap<>();

	// ===== ITEM RECIPES =====
	public static boolean disableDiamondNuggetOreDict = false;

	// ===== THROWN BITS =====
	public static boolean thrownBitsEnabled = true;
	public static boolean disableIgniteEntities = false;
	public static boolean disableIgniteBlocks = false;
	public static boolean disableExtinguishEntities = false;
	public static boolean disableExtinguishBlocks = false;
	public static float thrownBitVelocity = 1.5f;
	public static float thrownBitInaccuracy = 1.0f;
	public static float thrownBitVelocityBitBag = 1.5f;
	public static float thrownBitInaccuracyBitBag = 1.0f;
	public static float thrownBitDamage = 1.0f;
	public static float thrownWaterBitBlazeDamage = 5.0f;
	public static boolean thrownBitDamageDisable = false;
	public static boolean thrownWaterBitBlazeDamageDisable = false;
	public static int thrownLavaBitBurnTime = 5;

	// ===== RENDER WRENCH OVERLAYS =====
	public static boolean disableOverlays = false;
	public static int rotationPeriod = 60;
	public static int mirrorPeriod = 40;
	public static double mirrorAmplitude = 0.25;
	public static int translationScalePeriod = 20;
	public static double translationDistance = 1.0;
	public static double translationOffsetDistance = 0.5;
	public static double translationFadeDistance = 0.5;
	public static int translationMovementPeriod = 40;

	// ===== RENDER SCULPTING TOOL SHAPES =====
	public static Map<Item, ConfigShapeRenderPair> itemShapeMap = new HashMap<>();

	/**
	 * 기본 설정 초기화
	 */
	public static void initDefaults() {
		// Armor settings
		armorMode = new ConfigBitToolSettingInt("Armor Mode", NBTKeys.ARMOR_MODE, 0, 0, 2);
		armorScale = new ConfigBitToolSettingInt("Armor Scale", NBTKeys.ARMOR_SCALE, 100, 1, 200);
		armorMovingPartHelmet = new ConfigBitToolSettingInt("Moving Part Helmet", NBTKeys.ARMOR_MOVING_PART, 0, 0, 5);
		armorMovingPartChestplate = new ConfigBitToolSettingInt("Moving Part Chestplate", NBTKeys.ARMOR_MOVING_PART, 0,
				0, 5);
		armorMovingPartLeggings = new ConfigBitToolSettingInt("Moving Part Leggings", NBTKeys.ARMOR_MOVING_PART, 0, 0,
				5);
		armorMovingPartBoots = new ConfigBitToolSettingInt("Moving Part Boots", NBTKeys.ARMOR_MOVING_PART, 0, 0, 5);
		armorTabIndex = new ConfigBitToolSettingInt("Tab Index", NBTKeys.TAB_SETTING, 0, 0, 10);
		armorSetTabIndex = new ConfigBitToolSettingInt("Set Tab Index", NBTKeys.TAB_SETTING, 0, 0, 10);
		armorTargetBits = new ConfigBitToolSettingBoolean("Target Bits", NBTKeys.ARMOR_TARGET_BITS, true);
		armorPixelTranslation = new ConfigBitToolSettingBoolean("Pixel Translation", "pixelTranslation", false);
		armorFullIllumination = new ConfigBitToolSettingBoolean("Full Illumination", "fullIllumination", false);
		armorLookAtCursor = new ConfigBitToolSettingBoolean("Look At Cursor", "lookAtCursor", true);
		armorButtonX = new ConfigBitToolSettingInt("Button X", "buttonX", 0, -1000, 1000);
		armorButtonY = new ConfigBitToolSettingInt("Button Y", "buttonY", 0, -1000, 1000);

		// Modeling settings
		modelAreaMode = new ConfigBitToolSettingInt("Area Mode", NBTKeys.MODEL_AREA_MODE, 0, 0, 2);
		modelSnapMode = new ConfigBitToolSettingInt("Snap Mode", NBTKeys.MODEL_SNAP_MODE, 0, 0, 2);
		modelGuiOpen = new ConfigBitToolSettingBoolean("GUI Open", NBTKeys.MODEL_GUI_OPEN, false);
		replacementBitsUnchiselable = new ConfigReplacementBits();
		replacementBitsInsufficient = new ConfigReplacementBits();

		// Sculpting settings
		sculptMode = new ConfigBitToolSettingInt("Sculpt Mode", NBTKeys.SCULPT_MODE, 0, 0, 1);
		sculptDirection = new ConfigBitToolSettingInt("Direction", NBTKeys.DIRECTION, 0, 0, 5);
		sculptShapeTypeCurved = new ConfigBitToolSettingInt("Shape Type Curved", NBTKeys.SHAPE_TYPE_CURVED, 0, 0, 11);
		sculptShapeTypeFlat = new ConfigBitToolSettingInt("Shape Type Flat", NBTKeys.SHAPE_TYPE_FLAT, 0, 0, 11);
		sculptTargetBitGridVertexes = new ConfigBitToolSettingBoolean("Target Bit Grid Vertexes",
				NBTKeys.TARGET_BIT_GRID_VERTEXES, false);
		sculptSemiDiameter = new ConfigBitToolSettingInt("Semi Diameter", NBTKeys.SCULPT_SEMI_DIAMETER, 8, 1, 64);
		sculptHollowShapeWire = new ConfigBitToolSettingBoolean("Hollow Shape Wire", NBTKeys.SCULPT_HOLLOW_SHAPE_WIRE,
				false);
		sculptHollowShapeSpade = new ConfigBitToolSettingBoolean("Hollow Shape Spade",
				NBTKeys.SCULPT_HOLLOW_SHAPE_SPADE, false);
		sculptOpenEnds = new ConfigBitToolSettingBoolean("Open Ends", NBTKeys.OPEN_ENDS, false);
		sculptWallThickness = new ConfigBitToolSettingInt("Wall Thickness", NBTKeys.WALL_THICKNESS, 1, 1, 16);
		sculptOffsetShape = new ConfigBitToolSettingBoolean("Offset Shape", NBTKeys.OFFSET_SHAPE, false);
	}

	static {
		initDefaults();
	}
}