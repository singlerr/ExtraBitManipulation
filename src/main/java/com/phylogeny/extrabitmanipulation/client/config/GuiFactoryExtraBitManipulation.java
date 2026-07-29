package com.phylogeny.extrabitmanipulation.client.config;

/** Compatibility entry point for callers that used the old Forge GUI factory class name. */
public final class GuiFactoryExtraBitManipulation
{
	private GuiFactoryExtraBitManipulation() {}

	public static void openConfigGui()
	{
		GuiConfigExtraBitManipulation.open();
	}
}
