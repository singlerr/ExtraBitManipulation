package com.phylogeny.extrabitmanipulation.reference;

import net.fabricmc.loader.api.FabricLoader;

/**
 * MorePlayerModelsReference - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * More Player Models 모드 관련 참조 상수
 */
public class MorePlayerModelsReference {
	public static final String MOD_ID = "moreplayermodels";

	/**
	 * More Player Models 모드가 로드되었는지 확인
	 */
	public static boolean isLoaded() {
		return FabricLoader.getInstance().isModLoaded(MOD_ID);
	}
}