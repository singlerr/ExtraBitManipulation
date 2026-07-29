package com.phylogeny.extrabitmanipulation.item;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;

import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.Vec3;

public final class BitToolPortSelfCheck
{
	private BitToolPortSelfCheck()
	{
	}

	public static void main(String[] args)
	{
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		verifyCycleWrapping();
		verifyClickedFaceClassification();
		verifyDescendingBitCountSort();
	}

	private static void verifyCycleWrapping()
	{
		require(BitToolSettingsHelper.cycleData(3, true, 4) == 0, "forward mode cycle must wrap");
		require(BitToolSettingsHelper.cycleData(0, false, 4) == 3, "backward mode cycle must wrap");
	}

	private static void verifyClickedFaceClassification()
	{
		BlockPos pos = BlockPos.ZERO;
		require(ItemSculptingTool.wasInsideClicked(Direction.DOWN, new Vec3(0.5, 0.01, 0.5), pos),
				"down-face point above the block floor must be inside");
		require(!ItemSculptingTool.wasInsideClicked(Direction.DOWN, new Vec3(0.5, 0, 0.5), pos),
				"down-face point on the block floor must be outside");
		require(ItemSculptingTool.wasInsideClicked(Direction.EAST, new Vec3(0.99, 0.5, 0.5), pos),
				"east-face point below the block edge must be inside");
		require(!ItemSculptingTool.wasInsideClicked(Direction.EAST, new Vec3(1, 0.5, 0.5), pos),
				"east-face point on the block edge must be outside");
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void verifyDescendingBitCountSort()
	{
		Map<String, Integer> counts = Map.of("low", 1, "high", 9, "middle", 4);
		LinkedHashMap sorted = BitInventoryHelper.getSortedLinkedHashMap(counts, new Comparator<Object>()
		{
			@Override
			public int compare(Object first, Object second)
			{
				return Integer.compare(((Map.Entry<String, Integer>) second).getValue(),
						((Map.Entry<String, Integer>) first).getValue());
			}
		});
		require(sorted.keySet().toArray()[0].equals("high"), "highest bit count must sort first");
		require(sorted.keySet().toArray()[2].equals("low"), "lowest bit count must sort last");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
