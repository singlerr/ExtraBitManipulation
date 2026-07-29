package com.phylogeny.extrabitmanipulation.block;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

public class BlockExtraBitManipulationBase extends Block
{
	private final String name;

	public BlockExtraBitManipulationBase(String name, BlockBehaviour.Properties properties)
	{
		super(properties);
		this.name = name;
	}

	public String getRegistryPath()
	{
		return name;
	}
}
