package com.phylogeny.extrabitmanipulation.client;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class CreativeTabExtraBitManipulation
{
	public static CreativeModeTab CREATIVE_TAB;

	private CreativeTabExtraBitManipulation() {}

	public static void register()
	{
		CREATIVE_TAB = Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ExtraBitManipulation.id("main_tab"),
				CreativeModeTab.builder(CreativeModeTab.Row.TOP, 1)
						.icon(() -> new ItemStack(ItemsExtraBitManipulation.sculptingLoop))
						.title(Component.translatable("itemGroup.extrabitmanipulation"))
						.displayItems((parameters, output) -> {
							for (Item item : ItemsExtraBitManipulation.creativeTabItems())
								output.accept(new ItemStack(item));
						})
						.build());
	}
}
