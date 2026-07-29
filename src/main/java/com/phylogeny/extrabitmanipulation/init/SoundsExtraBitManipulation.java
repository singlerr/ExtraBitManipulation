package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class SoundsExtraBitManipulation
{
	public static SoundEvent boxCheck, boxUncheck;

	private SoundsExtraBitManipulation() {}

	public static void register()
	{
		boxCheck = register("box_check");
		boxUncheck = register("box_uncheck");
	}

	private static SoundEvent register(String name)
	{
		Identifier id = ExtraBitManipulation.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	@Environment(EnvType.CLIENT)
	public static void playSound(SoundEvent sound)
	{
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
	}
}
