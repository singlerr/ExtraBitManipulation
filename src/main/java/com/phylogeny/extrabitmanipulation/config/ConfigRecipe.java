package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigRecipe - Fabric 1.20.4 (Forge Config API Port)
 * 
 * 레시피 관련 설정 래퍼
 * 실제 값은 ConfigHandlerExtraBitManipulation.COMMON에서 관리됨
 */
public class ConfigRecipe {

	/**
	 * 도구 레시피 활성화 여부
	 */
	public static boolean isToolRecipesEnabled() {
		return ConfigHandlerExtraBitManipulation.COMMON.enableToolRecipes.get();
	}

	/**
	 * 갑옷 레시피 활성화 여부
	 */
	public static boolean isArmorRecipesEnabled() {
		return ConfigHandlerExtraBitManipulation.COMMON.enableArmorRecipes.get();
	}
}