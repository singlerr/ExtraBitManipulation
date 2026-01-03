package com.phylogeny.extrabitmanipulation.api.jei;

import net.minecraft.network.chat.Component;

/**
 * Translator - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * JEI 번역 유틸리티
 */
public class Translator {

	public static String translateToLocal(String key) {
		return Component.translatable(key).getString();
	}

	public static Component translateToComponent(String key) {
		return Component.translatable(key);
	}
}