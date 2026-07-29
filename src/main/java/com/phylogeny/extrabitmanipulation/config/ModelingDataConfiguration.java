package com.phylogeny.extrabitmanipulation.config;

import java.util.Arrays;
import me.fzzyhmstrs.fzzy_config.validation.collection.ValidatedList;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedBoolean;
import me.fzzyhmstrs.fzzy_config.validation.misc.ValidatedString;
import me.fzzyhmstrs.fzzy_config.validation.number.ValidatedInt;

/** Per-client Modeling Tool state that changes while the player uses the tool. */
public final class ModelingDataConfiguration extends ExtraBitManipulationConfig
{
	public ValidatedInt areaMode = new ValidatedInt(0, 2, 0);
	public ValidatedInt chunkSnapMode = new ValidatedInt(2, 2, 0);
	public ValidatedBoolean openGuiUponRead = new ValidatedBoolean(true);
	public ValidatedList<String> blockToBitMap = new ValidatedString("").toList(
			Arrays.asList(ConfigHandlerExtraBitManipulation.BLOCK_TO_BIT_MAP_DEFAULT_VALUES));
	public ValidatedList<String> stateToBitMap = new ValidatedString("").toList(
			Arrays.asList(ConfigHandlerExtraBitManipulation.STATE_TO_BIT_MAP_DEFAULT_VALUES));

	public ModelingDataConfiguration()
	{
		super("modeling_data", false);
	}
}
