package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * SoundsExtraBitManipulation - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 사운드 이벤트 등록 및 재생
 */
public class SoundsExtraBitManipulation {

	public static SoundEvent BOX_CHECK;
	public static SoundEvent BOX_UNCHECK;

	public static void register() {
		ExtraBitManipulation.LOGGER.info("Registering sounds");

		BOX_CHECK = registerSound("box_check");
		BOX_UNCHECK = registerSound("box_uncheck");

		ExtraBitManipulation.LOGGER.info("Sounds registered");
	}

	private static SoundEvent registerSound(String name) {
		ResourceLocation id = new ResourceLocation(ExtraBitManipulation.MOD_ID, name);
		SoundEvent soundEvent = SoundEvent.createVariableRangeEvent(id);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, soundEvent);
	}

	/**
	 * 클라이언트에서 사운드 재생
	 */
	public static void playSound(SoundEvent sound) {
		Minecraft minecraft = Minecraft.getInstance();
		if (minecraft != null && minecraft.getSoundManager() != null) {
			minecraft.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
		}
	}

	/**
	 * 체크박스 체크 사운드 재생
	 */
	public static void playCheckSound() {
		if (BOX_CHECK != null) {
			playSound(BOX_CHECK);
		}
	}

	/**
	 * 체크박스 체크 해제 사운드 재생
	 */
	public static void playUncheckSound() {
		if (BOX_UNCHECK != null) {
			playSound(BOX_UNCHECK);
		}
	}
}