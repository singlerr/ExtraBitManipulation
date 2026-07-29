package com.phylogeny.extrabitmanipulation.api.jei;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class JeiInfoMetadataSelfCheck
{
	private JeiInfoMetadataSelfCheck() {}

	public static void main(String[] args)
	{
		require(JeiInfoMetadata.SHAPE.path().equals("shape") && JeiInfoMetadata.SHAPE.pages().size() == 5,
				"shape metadata must expose five pages");
		require(JeiInfoMetadata.MODEL.path().equals("model") && JeiInfoMetadata.MODEL.pages().size() == 2,
				"model metadata must expose two pages");
		require(JeiInfoMetadata.CHISELED_ARMOR.path().equals("chiseled_armor")
				&& JeiInfoMetadata.CHISELED_ARMOR.pages().size() == 5,
				"chiseled armor metadata must expose five pages");

		Set<String> recipePaths = new HashSet<>();
		for (JeiInfoMetadata.InfoType type : List.of(
				JeiInfoMetadata.SHAPE, JeiInfoMetadata.MODEL, JeiInfoMetadata.CHISELED_ARMOR))
			for (String page : type.pages())
				require(recipePaths.add(type.recipePath(page)), "recipe page paths must be unique");
		require(recipePaths.size() == 12, "all 5/2/5 recipe pages must be represented");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
