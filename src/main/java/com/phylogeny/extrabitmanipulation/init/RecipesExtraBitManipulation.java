package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;

/**
 * RecipesExtraBitManipulation - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 레시피 등록
 * 
 * Fabric에서는 데이터팩을 통해 레시피를 정의합니다.
 * 이 클래스는 동적 레시피 등록이 필요한 경우에만 사용됩니다.
 */
public class RecipesExtraBitManipulation {

	public static void register() {
		ExtraBitManipulation.LOGGER.info("Registering recipes");

		// Fabric에서는 레시피를 data/extrabitmanipulation/recipes/ 디렉토리의 JSON 파일로 정의합니다.
		// 동적 레시피가 필요한 경우 RuntimeResourcePack 또는 RecipeProvider를 사용합니다.

		// Note: Chiseled Armor recipes are defined in JSON files:
		// - data/extrabitmanipulation/recipes/chiseled_helmet.json
		// - data/extrabitmanipulation/recipes/chiseled_chestplate.json
		// - data/extrabitmanipulation/recipes/chiseled_leggings.json
		// - data/extrabitmanipulation/recipes/chiseled_boots.json
		// These use the body_part_template block as input.

		ExtraBitManipulation.LOGGER.info("Recipes registered");
	}

	/**
	 * Ore Dictionary 등록 (Fabric에서는 태그를 사용)
	 * 
	 * Fabric에서는 data/c/tags/items/nuggets/diamond.json 등의 태그 파일을 사용합니다.
	 */
	public static void registerOres() {
		// Fabric에서는 태그 파일로 처리됨
		// data/c/tags/items/nuggets/diamond.json에 diamond_nugget 추가
	}
}