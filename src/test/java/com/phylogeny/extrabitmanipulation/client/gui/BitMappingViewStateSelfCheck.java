package com.phylogeny.extrabitmanipulation.client.gui;

public final class BitMappingViewStateSelfCheck
{
	private BitMappingViewStateSelfCheck() {}

	public static void main(String[] args)
	{
		require(BitMappingViewState.clampTab(-1) == 0, "invalid low tab must reset");
		require(BitMappingViewState.clampTab(4) == 0, "invalid high tab must reset");
		require(!BitMappingViewState.stateMode(2, true), "all-block tab must force block mode");
		require(BitMappingViewState.stateMode(3, false), "result tab must force state mode");
		require(BitMappingViewState.stateMode(0, true), "ordinary tabs must keep the preference");
		require(BitMappingViewState.clampScale(-1.0F) == 0.1F, "preview scale needs a lower bound");
		require(BitMappingViewState.clampScale(31.0F) == 30.0F, "preview scale needs an upper bound");
		require(BitMappingViewState.candidateIndex(0, 2) == 0, "candidate cycle must start at zero");
		require(BitMappingViewState.candidateIndex(6_000, 2) == 1, "candidate cycle must advance");
		require(BitMappingViewState.candidateIndex(12_000, 2) == 0, "candidate cycle must wrap");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
