package com.phylogeny.extrabitmanipulation.item;

import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import net.minecraft.world.item.Item;

public class ItemExtraBitManipulationBase extends Item
{
	private final String name;
	
	public ItemExtraBitManipulationBase(String name)
	{
		this(name, ItemsExtraBitManipulation.properties(name));
	}

	protected ItemExtraBitManipulationBase(String name, Item.Properties properties)
	{
		super(properties);
		this.name = name;
	}
	
	public String getName()
	{
		return name;
	}
	
}
