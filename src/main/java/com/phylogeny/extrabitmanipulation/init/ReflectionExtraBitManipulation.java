package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import java.lang.reflect.Field;

/**
 * ReflectionExtraBitManipulation - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 리플렉션을 통한 비공개 필드 접근
 * 
 * Fabric에서는 AccessWidener를 사용하여 필드에 접근하는 것을 권장합니다.
 * 필요시 src/main/resources/extrabitmanipulation.accesswidener 파일에 정의합니다.
 */
public class ReflectionExtraBitManipulation {

	// 클라이언트 전용 리플렉션 필드
	// Mojang 매핑에서는 필드 이름이 다릅니다
	private static Field oldMouseX, oldMouseY, slim;

	/**
	 * 클라이언트 리플렉션 필드 초기화
	 */
	@Environment(EnvType.CLIENT)
	public static void initReflectionFieldsClient() {
		ExtraBitManipulation.LOGGER.info("Initializing client reflection fields");

		try {
			// Mojang 매핑에서의 필드 이름
			// InventoryScreen의 oldMouseX, oldMouseY
			Class<?> inventoryScreenClass = Class.forName("net.minecraft.client.gui.screens.inventory.InventoryScreen");
			oldMouseX = findField(inventoryScreenClass, "xMouse");
			oldMouseY = findField(inventoryScreenClass, "yMouse");

			// PlayerModel의 slim
			Class<?> playerModelClass = Class.forName("net.minecraft.client.model.PlayerModel");
			slim = findField(playerModelClass, "slim");

		} catch (Exception e) {
			ExtraBitManipulation.LOGGER.warn("Failed to initialize some reflection fields", e);
		}

		ExtraBitManipulation.LOGGER.info("Client reflection fields initialized");
	}

	/**
	 * 공통 리플렉션 필드 초기화
	 */
	public static void initReflectionFieldsCommon() {
		ExtraBitManipulation.LOGGER.info("Initializing common reflection fields");
		// 1.20.4에서는 CommandReplaceItem이 더 이상 사용되지 않음
		ExtraBitManipulation.LOGGER.info("Common reflection fields initialized");
	}

	/**
	 * 필드 찾기 헬퍼
	 */
	private static Field findField(Class<?> clazz, String... fieldNames) {
		for (String fieldName : fieldNames) {
			try {
				Field field = clazz.getDeclaredField(fieldName);
				field.setAccessible(true);
				return field;
			} catch (NoSuchFieldException ignored) {
			}
		}
		return null;
	}

	/**
	 * float 필드 설정
	 */
	private static void setFloat(Field field, Object instance, float value) {
		if (field == null)
			return;
		try {
			field.setFloat(instance, value);
		} catch (IllegalArgumentException | IllegalAccessException e) {
			// 무시
		}
	}

	/**
	 * 플레이어 모델이 슬림 팔인지 확인
	 */
	@Environment(EnvType.CLIENT)
	public static boolean areArmsSlim(Object model) {
		if (slim == null)
			return false;
		try {
			return slim.getBoolean(model);
		} catch (IllegalArgumentException | IllegalAccessException e) {
			return false;
		}
	}
}