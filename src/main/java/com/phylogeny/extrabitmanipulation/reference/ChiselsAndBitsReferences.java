package com.phylogeny.extrabitmanipulation.reference;

import net.fabricmc.loader.api.FabricLoader;

/**
 * ChiselsAndBitsReferences - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * ChiselsAndBits 모드 관련 참조 상수
 */
public class ChiselsAndBitsReferences {
	public static final String MOD_ID = "chiselsandbits";
	public static final String NBT_KEY_DESIGN_SIDE = "side";
	public static final String NBT_KEY_DESIGN_MODE = "mode";
	public static final String ITEM_PATH_DESIGN_POSITIVE = "positiveprint";
	public static final String ITEM_PATH_DESIGN_NEGATIVE = "negativeprint";
	public static final String ITEM_PATH_DESIGN_MIRROR = "mirrorprint";

	/**
	 * ChiselsAndBits 모드가 로드되었는지 확인
	 */
	public static boolean isLoaded() {
		return FabricLoader.getInstance().isModLoaded(MOD_ID);
	}
}