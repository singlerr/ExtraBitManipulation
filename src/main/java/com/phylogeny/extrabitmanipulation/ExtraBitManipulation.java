package com.phylogeny.extrabitmanipulation;

import com.phylogeny.extrabitmanipulation.client.CreativeTabExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsEventHandler;
import com.phylogeny.extrabitmanipulation.config.ConfigHandlerExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.BlocksExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.DispenserExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.EntitiesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.init.ParticlesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.RecipesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.SoundsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import net.fabricmc.api.ModInitializer;
import net.minecraft.resources.Identifier;

public class ExtraBitManipulation implements ModInitializer
{
	@Override
	public void onInitialize()
	{
		BlocksExtraBitManipulation.register();
		ItemsExtraBitManipulation.register();
		ConfigHandlerExtraBitManipulation.register();
		RecipesExtraBitManipulation.register();
		SoundsExtraBitManipulation.register();
		EntitiesExtraBitManipulation.register();
		MenusExtraBitManipulation.register();
		ParticlesExtraBitManipulation.register();
		ChiseledArmorSlotsEventHandler.register();
		PacketRegistration.registerCommon();
		CreativeTabExtraBitManipulation.register();
		DispenserExtraBitManipulation.register();
	}

	public static Identifier id(String path)
	{
		return Identifier.fromNamespaceAndPath(Reference.MOD_ID, path);
	}
}
