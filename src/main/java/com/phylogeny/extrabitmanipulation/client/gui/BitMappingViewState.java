package com.phylogeny.extrabitmanipulation.client.gui;

final class BitMappingViewState
{
	private static final int TAB_COUNT = 4;
	private static final long CANDIDATE_PERIOD_MILLIS = 6_000L;

	private BitMappingViewState() {}

	static int clampTab(int tab)
	{
		return tab >= 0 && tab < TAB_COUNT ? tab : 0;
	}

	static boolean stateMode(int tab, boolean preferredStateMode)
	{
		return tab == 3 || tab != 2 && preferredStateMode;
	}

	static float clampScale(float scale)
	{
		return Math.max(0.1F, Math.min(30.0F, scale));
	}

	static int candidateIndex(long timeMillis, int size)
	{
		return size <= 1 ? 0 : (int) Math.floorMod(timeMillis / CANDIDATE_PERIOD_MILLIS, size);
	}
}
