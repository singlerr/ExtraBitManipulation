package com.phylogeny.extrabitmanipulation.reference;

import net.fabricmc.loader.api.FabricLoader;

/**
 * CustomNPCsReferences - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Custom NPCs 모드 관련 참조 상수
 */
public class CustomNPCsReferences {
	public static final String MOD_ID = "customnpcs";

	/**
	 * Custom NPCs 모드가 로드되었는지 확인
	 */
	public static boolean isLoaded() {
		return FabricLoader.getInstance().isModLoaded(MOD_ID);
	}
}