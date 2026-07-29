package com.phylogeny.extrabitmanipulation.client;

public final class BitThrowInputSelfCheck
{
	private BitThrowInputSelfCheck() {}

	public static void main(String[] args)
	{
		require(!InputRepeatGate.shouldFire(false, false, Long.MAX_VALUE, 150), "released key must not fire");
		require(InputRepeatGate.shouldFire(true, false, 0, 150), "initial press must fire");
		require(!InputRepeatGate.shouldFire(true, true, 149, 150), "held key must respect repeat delay");
		require(InputRepeatGate.shouldFire(true, true, 150, 150), "held key must repeat at the delay");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
