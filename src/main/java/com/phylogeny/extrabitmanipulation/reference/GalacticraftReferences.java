package com.phylogeny.extrabitmanipulation.reference;

import net.fabricmc.loader.api.FabricLoader;

/**
 * GalacticraftReferences - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Galacticraft 모드 관련 참조 상수
 */
public class GalacticraftReferences {
	public static final String MOD_ID = "galacticraftcore";
	public static final String FABRIC_MOD_ID = "galacticraft"; // Fabric 버전

	/**
	 * Galacticraft 모드가 로드되었는지 확인
	 */
	public static boolean isLoaded() {
		FabricLoader loader = FabricLoader.getInstance();
		return loader.isModLoaded(MOD_ID) || loader.isModLoaded(FABRIC_MOD_ID);
	}
}