package com.phylogeny.extrabitmanipulation.client.config;

import com.phylogeny.extrabitmanipulation.reference.Reference;
import me.fzzyhmstrs.fzzy_config.api.ConfigApiJava;

/** Opens the native Fzzy Config screen that replaces the legacy Forge config GUI. */
public final class GuiConfigExtraBitManipulation
{
	private GuiConfigExtraBitManipulation() {}

	public static void open()
	{
		ConfigApiJava.INSTANCE.openScreen(Reference.MOD_ID);
	}
}
