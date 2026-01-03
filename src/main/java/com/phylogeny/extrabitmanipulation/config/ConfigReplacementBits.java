package com.phylogeny.extrabitmanipulation.config;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;

/**
 * ConfigReplacementBits - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 비트 교체 관련 설정
 */
public class ConfigReplacementBits {
	private BlockState replacementState = Blocks.AIR.defaultBlockState();

	public BlockState getReplacementState() {
		return replacementState;
	}

	public void setReplacementState(BlockState state) {
		this.replacementState = state;
	}

	public static ConfigReplacementBits createDefault() {
		return new ConfigReplacementBits();
	}
}