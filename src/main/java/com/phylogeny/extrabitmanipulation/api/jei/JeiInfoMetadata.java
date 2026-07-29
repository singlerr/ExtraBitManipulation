package com.phylogeny.extrabitmanipulation.api.jei;

import java.util.List;

public final class JeiInfoMetadata
{
	public static final InfoType SHAPE = new InfoType("shape",
			List.of("ellipsoid", "elliptic_cylinder", "elliptic_cone", "cuboid", "rectangular_pyramid"));
	public static final InfoType MODEL = new InfoType("model", List.of("village_model", "village"));
	public static final InfoType CHISELED_ARMOR = new InfoType("chiseled_armor",
			List.of("chiseled_helmet", "creation", "collection", "chiseled_armor_gui", "chiseled_armor_slots_gui"));

	private JeiInfoMetadata() {}

	public record InfoType(String path, List<String> pages)
	{
		public InfoType
		{
			pages = List.copyOf(pages);
		}

		public String recipePath(String page)
		{
			if (!pages.contains(page))
				throw new IllegalArgumentException("Unknown " + path + " info page: " + page);
			return path + "/" + page;
		}
	}
}
