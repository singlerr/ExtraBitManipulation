package com.phylogeny.extrabitmanipulation.config;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * ConfigReplacementBits - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 비트 교체 관련 설정
 */
public class ConfigReplacementBits {
	private BlockState replacementState = Blocks.AIR.defaultBlockState();
	private Block defaultReplacementBit = Blocks.STONE;

	public BlockState getReplacementState() {
		return replacementState;
	}

	public void setReplacementState(BlockState state) {
		this.replacementState = state;
	}

	/**
	 * Get the default replacement bit block
	 * Used when a state cannot be chiseled
	 */
	public Block getDefaultReplacementBit() {
		return defaultReplacementBit;
	}

	public void setDefaultReplacementBit(Block block) {
		this.defaultReplacementBit = block;
	}

	public static ConfigReplacementBits createDefault() {
		return new ConfigReplacementBits();
	}
}