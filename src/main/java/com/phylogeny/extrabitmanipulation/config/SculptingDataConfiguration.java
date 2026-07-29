package com.phylogeny.extrabitmanipulation.config;

import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

/** Per-client Sculpting Tool state that changes while the player uses the tool. */
public final class SculptingDataConfiguration extends ExtraBitManipulationConfig
{
	public ValidatedInt mode = new ValidatedInt(0, 2, 0);
	public ValidatedInt direction = new ValidatedInt(1, 5, 0);
	public ValidatedInt curvedShape = new ValidatedInt(0, 2, 0);
	public ValidatedInt flatShape = new ValidatedInt(3, 6, 3);
	public ValidatedBoolean targetBitGridVertices = new ValidatedBoolean(false);
	public ValidatedBoolean hollowWireShape = new ValidatedBoolean(false);
	public ValidatedBoolean hollowSpadeShape = new ValidatedBoolean(false);
	public ValidatedBoolean openEnds = new ValidatedBoolean(false);
	public ValidatedInt semiDiameter = new ValidatedInt(5, Integer.MAX_VALUE, 0);
	public ValidatedInt wallThickness = new ValidatedInt(2, Integer.MAX_VALUE, 1);
	public ValidatedString wireFilterBit = new ValidatedString("minecraft:air");
	public ValidatedString spadeAdditionBit = new ValidatedString("minecraft:air");
	public ValidatedBoolean offsetShapeForPlacement = new ValidatedBoolean(true);

	public SculptingDataConfiguration()
	{
		super("sculpting_data", false);
	}
}
