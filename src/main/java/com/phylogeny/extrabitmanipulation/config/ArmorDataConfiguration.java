package com.phylogeny.extrabitmanipulation.config;

import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

/** Per-client Chiseled Armor state that changes while the player edits armor. */
public final class ArmorDataConfiguration extends ExtraBitManipulationConfig
{
	public ValidatedInt mode = new ValidatedInt(0, 1, 0);
	public ValidatedInt scale = new ValidatedInt(0, 2, 0);
	public ValidatedInt helmetMovingPart = new ValidatedInt(0);
	public ValidatedInt chestplateMovingPart = new ValidatedInt(0, 2, 0);
	public ValidatedInt leggingsMovingPart = new ValidatedInt(0, 2, 0);
	public ValidatedInt bootsMovingPart = new ValidatedInt(0, 1, 0);
	public ValidatedBoolean targetBits = new ValidatedBoolean(false);
	public ValidatedInt selectedTabIndex = new ValidatedInt(0, 3, 0);
	public ValidatedInt selectedSetTabIndex = new ValidatedInt(0, 4, 0);
	public ValidatedBoolean translationInPixels = new ValidatedBoolean(true);
	public ValidatedBoolean fullIllumination = new ValidatedBoolean(false);
	public ValidatedBoolean lookAtCursor = new ValidatedBoolean(true);
	public ValidatedInt armorButtonX = new ValidatedInt(62, Integer.MAX_VALUE, Integer.MIN_VALUE);
	public ValidatedInt armorButtonY = new ValidatedInt(8, Integer.MAX_VALUE, Integer.MIN_VALUE);

	public ArmorDataConfiguration()
	{
		super("armor_data", false);
	}
}
