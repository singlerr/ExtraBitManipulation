package com.phylogeny.extrabitmanipulation.client;

import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

final class ClientInputTarget
{
	private ClientInputTarget() {}

	static HitResult.Type typeOf(HitResult hit)
	{
		return hit == null ? HitResult.Type.MISS : hit.getType();
	}

	public static void main(String[] args)
	{
		require(typeOf(null) == HitResult.Type.MISS, "a missing target must be treated as an air miss");
		HitResult entity = new HitResult(Vec3.ZERO)
		{
			@Override
			public Type getType()
			{
				return Type.ENTITY;
			}
		};
		require(typeOf(entity) == HitResult.Type.ENTITY, "entity hits must stay distinct from air misses");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
