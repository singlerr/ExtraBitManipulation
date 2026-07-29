package com.phylogeny.extrabitmanipulation.config;

/** Ensures every Fzzy Config validator can be constructed before game startup. */
public final class ConfigConstructionSelfCheck
{
	private ConfigConstructionSelfCheck() {}

	public static void main(String[] args)
	{
		new ClientConfiguration();
		new ModelingDataConfiguration();
		new SculptingDataConfiguration();
		new ArmorDataConfiguration();
		new CommonConfiguration();
		new ServerConfiguration();
	}
}
