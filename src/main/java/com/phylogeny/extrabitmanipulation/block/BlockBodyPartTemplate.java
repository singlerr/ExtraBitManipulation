package com.phylogeny.extrabitmanipulation.block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.network.chat.Component;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.util.List;

/**
 * BlockBodyPartTemplate - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * 치즐된 갑옷 템플릿 블록
 */
public class BlockBodyPartTemplate extends BlockExtraBitManipulationBase {

	public BlockBodyPartTemplate() {
		super(Properties.of()
				.strength(0.5f)
				.noOcclusion());
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, BlockGetter level, List<Component> tooltip, TooltipFlag flag) {
		tooltip.add(Component.literal("Template for creating chiseled armor"));
	}
}