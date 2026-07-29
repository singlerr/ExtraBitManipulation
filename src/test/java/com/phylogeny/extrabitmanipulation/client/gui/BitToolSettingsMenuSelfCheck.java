package com.phylogeny.extrabitmanipulation.client.gui;

public final class BitToolSettingsMenuSelfCheck
{
	private BitToolSettingsMenuSelfCheck() {}

	public static void main(String[] args)
	{
		for (int index = 0; index < 3; index++)
		{
			require(ShapeTypeIndex.toUi(true, ShapeTypeIndex.toStored(true, index)) == index,
					"curved shape index must round-trip");
			require(ShapeTypeIndex.toUi(false, ShapeTypeIndex.toStored(false, index)) == index,
					"flat shape index must round-trip");
		}
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
