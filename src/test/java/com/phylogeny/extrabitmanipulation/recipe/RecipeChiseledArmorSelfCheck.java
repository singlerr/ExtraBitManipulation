package com.phylogeny.extrabitmanipulation.recipe;

import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;

public final class RecipeChiseledArmorSelfCheck
{
	private RecipeChiseledArmorSelfCheck() {}

	public static void main(String[] args)
	{
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		require(RecipeChiseledArmor.nextDamage(10, 40) == 50,
				"recipe remainder must consume the configured durability");
		require(RecipeChiseledArmor.nextDamage(Integer.MAX_VALUE - 2, 10) == Integer.MAX_VALUE,
				"recipe remainder damage must not overflow");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
