package com.phylogeny.extrabitmanipulation.client;

final class InputRepeatGate
{
	private InputRepeatGate() {}

	static boolean shouldFire(boolean down, boolean wasDown, long elapsed, long interval)
	{
		return down && (!wasDown || elapsed >= interval);
	}
}
