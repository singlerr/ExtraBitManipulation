package com.phylogeny.extrabitmanipulation.config;

import com.phylogeny.extrabitmanipulation.armor.ChiseledArmorStackHandeler.ArmorStackModelRenderMode;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsEventHandler.ArmorButtonVisibiltyMode;
import com.phylogeny.extrabitmanipulation.init.ModelRegistration.ArmorModelRenderMode;
import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedEnum;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedDouble;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

/** Client-only presentation settings and defaults copied into newly initialized tools. */
public final class ClientConfiguration extends ExtraBitManipulationConfig
{
	public Modeling modeling = new Modeling();
	public Armor armor = new Armor();
	public Sculpting sculpting = new Sculpting();
	public Overlays overlays = new Overlays();
	public Shapes shapes = new Shapes();

	public ClientConfiguration()
	{
		super("client", false);
	}

	public static final class Modeling extends ConfigSection
	{
		public ValidatedBoolean saveStatesById = new ValidatedBoolean(false);
		public ConfigSections.ReplacementBits unchiselableBlockStates = new ConfigSections.ReplacementBits();
		public ConfigSections.ReplacementBits insufficientBits = new ConfigSections.ReplacementBits();
		public ConfigSections.IntToolSetting areaMode = new ConfigSections.IntToolSetting(false, true, 0, 0, 2);
		public ConfigSections.IntToolSetting chunkSnapMode = new ConfigSections.IntToolSetting(false, true, 2, 0, 2);
		public ConfigSections.BooleanToolSetting openGuiUponRead = new ConfigSections.BooleanToolSetting(false, true, true);
	}

	public static final class Armor extends ConfigSection
	{
		public ConfigSections.IntToolSetting mode = new ConfigSections.IntToolSetting(true, true, 0, 0, 1);
		public ConfigSections.IntToolSetting scale = new ConfigSections.IntToolSetting(false, true, 0, 0, 2);
		public ConfigSections.BooleanToolSetting targetBits = new ConfigSections.BooleanToolSetting(false, true, false);
		public ValidatedBoolean exitToMainInventoryFromSlotsGui = new ValidatedBoolean(false);
		public ValidatedEnum<ArmorModelRenderMode> defaultArmorModel = new ValidatedEnum<>(ArmorModelRenderMode.IF_EMPTY);
		public ValidatedEnum<ArmorStackModelRenderMode> armorStackModel =
				new ValidatedEnum<>(ArmorStackModelRenderMode.DEFAULT_MODEL_IF_HOLDING_SHIFT);
		public ValidatedEnum<ArmorButtonVisibiltyMode> slotsButtonVisibility =
				new ValidatedEnum<>(ArmorButtonVisibiltyMode.EBM_OR_CNB_ITEMS);
		public ValidatedFloat zFightingBufferScaleGlobal = new ValidatedFloat(0.05F, Float.MAX_VALUE, 0.0F);
		public ValidatedFloat zFightingBufferScaleLegAndFoot = new ValidatedFloat(0.05F, Float.MAX_VALUE, 0.0F);
		public ValidatedFloat zFightingBufferTranslationFeet = new ValidatedFloat(0.05F, Float.MAX_VALUE, 0.0F);
	}

	public static final class Sculpting extends ConfigSection
	{
		public ValidatedInt maxSemiDiameter = new ValidatedInt(32, Integer.MAX_VALUE, 1);
		public ValidatedInt maxWallThickness = new ValidatedInt(32, Integer.MAX_VALUE, 1);
		public ValidatedBoolean displayNameDiameter = new ValidatedBoolean(true);
		public ValidatedBoolean displayNameMeterUnits = new ValidatedBoolean(false);
		public ValidatedFloat semiDiameterPadding = new ValidatedFloat(0.2F, 1.0F, 0.0F);
		public ValidatedBoolean oneBitTypeInversionRequirement = new ValidatedBoolean(false);
		public ConfigSections.IntToolSetting mode = new ConfigSections.IntToolSetting(false, true, 0, 0, 2);
		public ConfigSections.IntToolSetting direction = new ConfigSections.IntToolSetting(false, true, 1, 0, 5);
		public ConfigSections.IntToolSetting curvedShape = new ConfigSections.IntToolSetting(false, true, 0, 0, 2);
		public ConfigSections.IntToolSetting flatShape = new ConfigSections.IntToolSetting(false, true, 3, 3, 6);
		public ConfigSections.BooleanToolSetting targetBitGridVertices = new ConfigSections.BooleanToolSetting(false, true, false);
		public ConfigSections.BooleanToolSetting hollowWireShape = new ConfigSections.BooleanToolSetting(false, true, false);
		public ConfigSections.BooleanToolSetting hollowSpadeShape = new ConfigSections.BooleanToolSetting(false, true, false);
		public ConfigSections.BooleanToolSetting openEnds = new ConfigSections.BooleanToolSetting(false, true, false);
		public ConfigSections.IntToolSetting semiDiameter = new ConfigSections.IntToolSetting(true, true, 5, 0, Integer.MAX_VALUE);
		public ConfigSections.IntToolSetting wallThickness = new ConfigSections.IntToolSetting(false, true, 2, 1, Integer.MAX_VALUE);
		public ConfigSections.StringToolSetting wireFilterBit = new ConfigSections.StringToolSetting(true, true, "minecraft:air");
		public ConfigSections.StringToolSetting spadeAdditionBit = new ConfigSections.StringToolSetting(true, true, "minecraft:air");
		public ConfigSections.BooleanToolSetting offsetShapeForPlacement = new ConfigSections.BooleanToolSetting(false, true, true);
	}

	public static final class Overlays extends ConfigSection
	{
		public ValidatedBoolean disableRendering = new ValidatedBoolean(false);
		public ValidatedInt rotationPeriod = new ValidatedInt(3000, Integer.MAX_VALUE, 1);
		public ValidatedInt mirrorPeriod = new ValidatedInt(830, Integer.MAX_VALUE, 1);
		public ValidatedDouble mirrorAmplitude = new ValidatedDouble(0.1, Double.MAX_VALUE, 0.0);
		public ValidatedInt translationScalePeriod = new ValidatedInt(1300, Integer.MAX_VALUE, 1);
		public ValidatedDouble translationDistance = new ValidatedDouble(0.75, Double.MAX_VALUE, 0.0);
		public ValidatedDouble translationOffsetDistance = new ValidatedDouble(0.25, Double.MAX_VALUE, 0.0);
		public ValidatedDouble translationFadeDistance = new ValidatedDouble(0.3, Double.MAX_VALUE, 0.0);
		public ValidatedInt translationMovementPeriod = new ValidatedInt(2000, Integer.MAX_VALUE, 1);
	}

	public static final class Shapes extends ConfigSection
	{
		public ConfigSections.ShapeRender bitRemovalBoundingBox =
				new ConfigSections.ShapeRender(true, true, 115, 28, 0, 0, 0, 2.0F);
		public ConfigSections.ShapeRender bitAdditionBoundingBox =
				new ConfigSections.ShapeRender(true, false, 115, 28, 0, 0, 0, 2.0F);
		public ConfigSections.ShapeRender bitRemovalEnvelopedShape =
				new ConfigSections.ShapeRender(false, true, 38, 115, 0, 0, 255, 2.0F);
		public ConfigSections.ShapeRender bitAdditionEnvelopedShape =
				new ConfigSections.ShapeRender(true, false, 38, 115, 0, 0, 255, 2.0F);
	}
}
