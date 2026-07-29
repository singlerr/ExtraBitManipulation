package com.phylogeny.extrabitmanipulation.config;

import me.fzzyhmstrs.fzzy_config.config.ConfigSection;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedFloat;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

public final class ConfigSections
{
	private ConfigSections()
	{
	}

	public static final class BooleanToolSetting extends ConfigSection
	{
		public ValidatedBoolean perTool;
		public ValidatedBoolean displayInChat;
		public ValidatedBoolean defaultValue;

		public BooleanToolSetting(boolean perTool, boolean displayInChat, boolean defaultValue)
		{
			this.perTool = new ValidatedBoolean(perTool);
			this.displayInChat = new ValidatedBoolean(displayInChat);
			this.defaultValue = new ValidatedBoolean(defaultValue);
		}
	}

	public static final class IntToolSetting extends ConfigSection
	{
		public ValidatedBoolean perTool;
		public ValidatedBoolean displayInChat;
		public ValidatedInt defaultValue;

		public IntToolSetting(boolean perTool, boolean displayInChat, int defaultValue, int min, int max)
		{
			this.perTool = new ValidatedBoolean(perTool);
			this.displayInChat = new ValidatedBoolean(displayInChat);
			this.defaultValue = new ValidatedInt(defaultValue, max, min);
		}
	}

	public static final class StringToolSetting extends ConfigSection
	{
		public ValidatedBoolean perTool;
		public ValidatedBoolean displayInChat;
		public ValidatedString defaultValue;

		public StringToolSetting(boolean perTool, boolean displayInChat, String defaultValue)
		{
			this.perTool = new ValidatedBoolean(perTool);
			this.displayInChat = new ValidatedBoolean(displayInChat);
			this.defaultValue = new ValidatedString(defaultValue);
		}
	}

	public static final class ReplacementBits extends ConfigSection
	{
		public ValidatedString defaultReplacementBit = new ValidatedString("minecraft:redstone_block");
		public ValidatedBoolean useDefaultReplacementBit = new ValidatedBoolean(true);
		public ValidatedBoolean useAnyBitsAsReplacements = new ValidatedBoolean(true);
		public ValidatedBoolean useAirAsReplacement = new ValidatedBoolean(false);
	}

	public static final class ItemProperty extends ConfigSection
	{
		public ValidatedBoolean takesDamage = new ValidatedBoolean(true);
		public ValidatedInt maxDamage;

		public ItemProperty(int maxDamage)
		{
			this.maxDamage = new ValidatedInt(maxDamage, Integer.MAX_VALUE, 1);
		}
	}

	public static final class ShapeRender extends ConfigSection
	{
		public ValidatedBoolean renderOuterShape;
		public ValidatedBoolean renderInnerShape;
		public ValidatedInt outerShapeAlpha;
		public ValidatedInt innerShapeAlpha;
		public ValidatedInt red;
		public ValidatedInt green;
		public ValidatedInt blue;
		public ValidatedFloat lineWidth;

		public ShapeRender(boolean renderOuterShape, boolean renderInnerShape, int outerShapeAlpha,
				int innerShapeAlpha, int red, int green, int blue, float lineWidth)
		{
			this.renderOuterShape = new ValidatedBoolean(renderOuterShape);
			this.renderInnerShape = new ValidatedBoolean(renderInnerShape);
			this.outerShapeAlpha = color(outerShapeAlpha);
			this.innerShapeAlpha = color(innerShapeAlpha);
			this.red = color(red);
			this.green = color(green);
			this.blue = color(blue);
			this.lineWidth = new ValidatedFloat(lineWidth, Float.MAX_VALUE, 0.0F);
		}

		private static ValidatedInt color(int value)
		{
			return new ValidatedInt(value, 255, 0);
		}
	}
}
