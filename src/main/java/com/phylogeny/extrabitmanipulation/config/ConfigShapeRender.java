package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigShapeRender - Fabric 1.20.4 (Forge Config API Port)
 * 
 * Shape 렌더링 설정 래퍼
 * 실제 값은 ConfigHandlerExtraBitManipulation.CLIENT에서 관리됨
 */
public class ConfigShapeRender {

	/**
	 * Shape 미리보기 렌더링 활성화 여부
	 */
	public static boolean isRenderShapePreview() {
		return ConfigHandlerExtraBitManipulation.CLIENT.renderShapePreview.get();
	}

	/**
	 * 미리보기 알파 값 (0.0 - 1.0)
	 */
	public static double getPreviewAlpha() {
		return ConfigHandlerExtraBitManipulation.CLIENT.previewAlpha.get();
	}

	/**
	 * 추가 Shape 미리보기 색상
	 */
	public static int getPreviewColorAdd() {
		return ConfigHandlerExtraBitManipulation.CLIENT.previewColorAdd.get();
	}

	/**
	 * 제거 Shape 미리보기 색상
	 */
	public static int getPreviewColorRemove() {
		return ConfigHandlerExtraBitManipulation.CLIENT.previewColorRemove.get();
	}
}