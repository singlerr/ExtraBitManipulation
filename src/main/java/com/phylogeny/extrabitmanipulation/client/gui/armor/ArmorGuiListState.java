package com.phylogeny.extrabitmanipulation.client.gui.armor;

final class ArmorGuiListState
{
	private ArmorGuiListState()
	{
	}

	static int clampSelection(int selected, int size)
	{
		return size == 0 ? -1 : Math.max(0, Math.min(selected, size - 1));
	}

	static int resolvedSelection(int selected, int size)
	{
		return selected >= 0 && selected < size ? selected : -1;
	}

	static int insertionIndex(int selected, int size)
	{
		return size == 0 ? 0 : Math.min(size, Math.max(0, selected + 1));
	}

	static int movedIndex(int selected, int size, boolean moveUp)
	{
		return clampSelection(selected + (moveUp ? -1 : 1), size);
	}

	public static void main(String[] args)
	{
		check(clampSelection(3, 2) == 1);
		check(clampSelection(0, 0) == -1);
		check(resolvedSelection(2, 2) == -1);
		check(resolvedSelection(2, 3) == 2);
		check(insertionIndex(1, 3) == 2);
		check(movedIndex(1, 3, true) == 0);
		check(movedIndex(1, 3, false) == 2);
	}

	private static void check(boolean condition)
	{
		if (!condition)
			throw new AssertionError("Armor GUI list-state self-check failed");
	}
}
