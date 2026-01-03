package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigBitStack - Fabric 1.20.4 (Forge Config API Port)
 * 
 * 비트 스택 관련 설정 래퍼
 * 실제 값은 ConfigHandlerExtraBitManipulation.COMMON에서 관리됨
 */
public class ConfigBitStack {

	/**
	 * Block states를 ID로 저장할지 여부
	 */
	public static boolean getSaveStatesById() {
		return ConfigHandlerExtraBitManipulation.COMMON.saveStatesById.get();
	}
}