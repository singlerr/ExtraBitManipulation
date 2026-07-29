package com.phylogeny.extrabitmanipulation.item;

import java.util.function.Consumer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.block.Block;

public class ItemBodyPartTemplate extends BlockItem
{
	public ItemBodyPartTemplate(Block block, Item.Properties properties)
	{
		super(block, properties);
	}

	@Override
	public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display,
			Consumer<Component> textConsumer, TooltipFlag flag)
	{
		super.appendHoverText(stack, context, display, textConsumer, flag);
		textConsumer.accept(Component.literal(
				"The bits of this block are used as bodypart placeholders in the creation of chiseled armor."));
	}
}
