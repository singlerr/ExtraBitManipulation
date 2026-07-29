package com.phylogeny.extrabitmanipulation.helper;

public final class BitToolSettingsBoundsSelfCheck
{
	private BitToolSettingsBoundsSelfCheck() {}

	public static void main(String[] args)
	{
		require(BitToolSettingsHelper.boundedIndex(-1, 1) == 0,
				"negative moving-part config must select the first part");
		require(BitToolSettingsHelper.boundedIndex(5, 3) == 2,
				"oversized moving-part config must select the last part");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
