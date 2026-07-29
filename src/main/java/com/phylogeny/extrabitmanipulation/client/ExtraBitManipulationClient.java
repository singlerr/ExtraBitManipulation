package com.phylogeny.extrabitmanipulation.client;

import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsEventHandler;
import com.phylogeny.extrabitmanipulation.client.gui.GuiBitMapping;
import com.phylogeny.extrabitmanipulation.client.gui.armor.GuiChiseledArmor;
import com.phylogeny.extrabitmanipulation.client.gui.armor.GuiInventoryArmorSlots;
import com.phylogeny.extrabitmanipulation.client.render.RenderEntityBit;
import com.phylogeny.extrabitmanipulation.init.EntitiesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ModelRegistration;
import com.phylogeny.extrabitmanipulation.init.ParticlesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.RenderLayersExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.packet.ClientPacketHandler;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.particle.v1.ParticleProviderRegistry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.entity.EntityRenderers;

@Environment(EnvType.CLIENT)
public final class ExtraBitManipulationClient implements ClientModInitializer
{
	@Override
	public void onInitializeClient()
	{
		EntityRenderers.register(EntitiesExtraBitManipulation.entityBit, RenderEntityBit::new);
		MenuScreens.register(MenusExtraBitManipulation.BIT_MAPPING, GuiBitMapping::new);
		MenuScreens.register(MenusExtraBitManipulation.CHISELED_ARMOR, GuiChiseledArmor::new);
		MenuScreens.register(MenusExtraBitManipulation.CHISELED_ARMOR_SLOTS, GuiInventoryArmorSlots::new);
		ChiseledArmorSlotsEventHandler.registerClient();
		ParticleProviderRegistry.getInstance().register(
				ParticlesExtraBitManipulation.BIT_SPLASH, ParticleSplashBit.Provider::new);
		ClientPacketHandler.register();
		ModelLoadingPlugin.register(ModelRegistration::initialize);
		RenderLayersExtraBitManipulation.initLayers();
		KeyBindingsExtraBitManipulation.init();
		BitThrowInputHandler.register();
		ClientEventHandler.register();
	}
}
