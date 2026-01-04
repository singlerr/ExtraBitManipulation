package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

/**
 * ModelRegistration - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 모델 등록
 * 
 * Fabric에서는 모델을 assets/extrabitmanipulation/models/item/ 디렉토리에 JSON으로 정의합니다.
 * 커스텀 렌더링이 필요한 경우 ModelLoadingPlugin을 사용합니다.
 */
@Environment(EnvType.CLIENT)
public class ModelRegistration {

	private static final String ARMOR_TEXTURE_PATH_DIAMOND = ExtraBitManipulation.MOD_ID
			+ ":textures/armor/chiseled_armor_diamond.png";
	private static final String ARMOR_TEXTURE_PATH_IRON = ExtraBitManipulation.MOD_ID
			+ ":textures/armor/chiseled_armor_iron.png";

	public static void registerItemModels() {
		ExtraBitManipulation.LOGGER.info("Registering item models");

		// Fabric에서는 모델을 JSON 파일로 정의합니다.
		// 커스텀 모델이 필요한 경우:
		// - ModelLoadingPlugin.register() 사용
		// - BakedModel 직접 구현

		// Note: Chiseled Armor rendering is handled by LayerChiseledArmor feature renderer
		// which dynamically renders C&B blocks as armor pieces. No additional custom
		// item models are required for the armor system to function.

		ExtraBitManipulation.LOGGER.info("Item models registered");
	}

	/**
	 * 갑옷 텍스처 경로 가져오기
	 */
	public static String getArmorTextureDiamond() {
		return ARMOR_TEXTURE_PATH_DIAMOND;
	}

	public static String getArmorTextureIron() {
		return ARMOR_TEXTURE_PATH_IRON;
	}

	/**
	 * 갑옷 모델 렌더링 모드
	 */
	public enum ArmorModelRenderMode {
		IF_EMPTY,
		NEVER,
		ALWAYS
	}
}