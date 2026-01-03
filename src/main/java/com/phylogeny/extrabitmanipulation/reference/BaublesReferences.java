package com.phylogeny.extrabitmanipulation.reference;

import net.fabricmc.loader.api.FabricLoader;

/**
 * BaublesReferences - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Baubles 모드 관련 참조 상수 (Fabric에서는 Trinkets로 대체 가능)
 */
public class BaublesReferences {
	public static final String MOD_ID = "baubles";
	public static final String TRINKETS_MOD_ID = "trinkets"; // Fabric 대체 모드

	/**
	 * Baubles 또는 Trinkets 모드가 로드되었는지 확인
	 */
	public static boolean isLoaded() {
		FabricLoader loader = FabricLoader.getInstance();
		return loader.isModLoaded(MOD_ID) || loader.isModLoaded(TRINKETS_MOD_ID);
	}
}