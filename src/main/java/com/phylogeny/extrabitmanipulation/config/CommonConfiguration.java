package com.phylogeny.extrabitmanipulation.config;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;

/** Shared item and interaction rules, synced by the active server. */
public final class CommonConfiguration extends ExtraBitManipulationConfig
{
	public ItemProperties itemProperties = new ItemProperties();
	public Recipes recipes = new Recipes();
	public ThrownLiquidBits thrownLiquidBits = new ThrownLiquidBits();

	public CommonConfiguration()
	{
		super("common", true);
	}

	public ConfigSections.ItemProperty itemProperty(String title)
	{
		return switch (title)
		{
			case "Bit Wrench" -> itemProperties.bitWrench;
			case "Curved Sculpting Wire" -> itemProperties.curvedSculptingWire;
			case "Straight Sculpting Wire" -> itemProperties.straightSculptingWire;
			case "Curved Sculpting Spade" -> itemProperties.curvedSculptingSpade;
			case "Flat Sculpting Spade" -> itemProperties.flatSculptingSpade;
			case "Modeling Tool" -> itemProperties.modelingTool;
			default -> null;
		};
	}

	public static final class ItemProperties extends ConfigSection
	{
		public ConfigSections.ItemProperty bitWrench = new ConfigSections.ItemProperty(5000);
		public ConfigSections.ItemProperty curvedSculptingWire = new ConfigSections.ItemProperty(2_000_000);
		public ConfigSections.ItemProperty straightSculptingWire = new ConfigSections.ItemProperty(2_000_000);
		public ConfigSections.ItemProperty curvedSculptingSpade = new ConfigSections.ItemProperty(2_000_000);
		public ConfigSections.ItemProperty flatSculptingSpade = new ConfigSections.ItemProperty(2_000_000);
		public ConfigSections.ItemProperty modelingTool = new ConfigSections.ItemProperty(1000);
	}

	public static final class Recipes extends ConfigSection
	{
		public ValidatedBoolean disableDiamondNuggetOreDictionary = new ValidatedBoolean(false);
	}

	public static final class ThrownLiquidBits extends ConfigSection
	{
		public ValidatedBoolean disableIgniteEntities = new ValidatedBoolean(false);
		public ValidatedBoolean disableIgniteBlocks = new ValidatedBoolean(false);
		public ValidatedBoolean disableExtinguishEntities = new ValidatedBoolean(false);
		public ValidatedBoolean disableExtinguishBlocks = new ValidatedBoolean(false);
	}
}
