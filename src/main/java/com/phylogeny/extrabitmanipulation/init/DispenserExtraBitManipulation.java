package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import mod.chiselsandbits.registry.ModItems;
import net.fabricmc.fabric.api.event.lifecycle.v1.CommonLifecycleEvents;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

public final class DispenserExtraBitManipulation
{
	private static boolean behaviorRegistered;

	private DispenserExtraBitManipulation() {}

	public static void register()
	{
		CommonLifecycleEvents.TAGS_LOADED.register((registries, clientEnvironment) -> registerBehavior());
	}

	private static void registerBehavior()
	{
		if (behaviorRegistered)
			return;
		behaviorRegistered = true;
		DispenserBlock.registerBehavior(ModItems.ITEM_BLOCK_BIT.get(), new DefaultDispenseItemBehavior()
		{
			@Override
			protected ItemStack execute(BlockSource source, ItemStack stack)
			{
				Direction direction = source.state().getValue(DispenserBlock.FACING);
				Position position = DispenserBlock.getDispensePosition(source);
				EntityBit bit = new EntityBit(source.level(), position.x(), position.y(), position.z(), stack.copyWithCount(1));
				bit.shoot(direction.getStepX(), direction.getStepY() + 0.1F, direction.getStepZ(), 1.1F, 6.0F);
				source.level().addFreshEntity(bit);
				stack.shrink(1);
				return stack;
			}
		});
	}
}
