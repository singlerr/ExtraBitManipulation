package com.phylogeny.extrabitmanipulation.client.gui;

final class ShapeTypeIndex
{
	private ShapeTypeIndex() {}

	static int toStored(boolean curved, int index)
	{
		return curved ? index : index * 3 + 3;
	}

	static int toUi(boolean curved, int index)
	{
		return curved ? index : index / 3 - 1;
	}
}
