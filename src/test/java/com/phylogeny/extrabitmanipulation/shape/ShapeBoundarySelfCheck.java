package com.phylogeny.extrabitmanipulation.shape;

import net.minecraft.core.BlockPos;

public final class ShapeBoundarySelfCheck
{
	private static final BlockPos ORIGIN = BlockPos.ZERO;

	private ShapeBoundarySelfCheck() {}

	public static void main(String[] args)
	{
		verifySolidAndHollowSphere();
		verifyCylinderEndCaps();
		verifyWorldSpaceOffset();
	}

	private static void verifySolidAndHollowSphere()
	{
		Sphere sphere = new Sphere();
		sphere.init(0.5F, 0.5F, 0.5F, 0.5F, 1, false, 0.125F, false);
		require(sphere.isPointInsideShape(ORIGIN, 8, 8, 8), "solid sphere must contain its center");
		require(!sphere.isPointInsideShape(ORIGIN, 0, 0, 0), "solid sphere must reject an outer corner");

		sphere.init(0.5F, 0.5F, 0.5F, 0.5F, 1, true, 0.125F, false);
		require(!sphere.isPointInsideShape(ORIGIN, 8, 8, 8), "hollow sphere must exclude its cavity");
		require(sphere.isPointInsideShape(ORIGIN, 8, 8, 15), "hollow sphere must retain its shell");
	}

	private static void verifyCylinderEndCaps()
	{
		Cylinder cylinder = new Cylinder();
		cylinder.init(0.5F, 0.5F, 0.5F, 0.5F, 1, true, 0.125F, false);
		require(cylinder.isPointInsideShape(ORIGIN, 8, 0, 8), "closed hollow cylinder must retain its end cap");

		cylinder.init(0.5F, 0.5F, 0.5F, 0.5F, 1, true, 0.125F, true);
		require(!cylinder.isPointInsideShape(ORIGIN, 8, 0, 8), "open hollow cylinder must remove its end cap");
	}

	private static void verifyWorldSpaceOffset()
	{
		Sphere sphere = new Sphere();
		sphere.init(1.5F, 0.5F, 0.5F, 0.5F, 1, false, 0.125F, false);
		require(sphere.isPointInsideShape(new BlockPos(1, 0, 0), 8, 8, 8), "offset sphere must use world-space bit coordinates");
		require(!sphere.isPointInsideShape(ORIGIN, 8, 8, 8), "offset sphere must reject the unshifted center");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
