package com.phylogeny.extrabitmanipulation.init;

import com.mojang.blaze3d.platform.InputConstants;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.ItemType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

/**
 * KeyBindingsExtraBitManipulation - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 키 바인딩 등록 및 관리
 */
@Environment(EnvType.CLIENT)
public class KeyBindingsExtraBitManipulation {

	private static final String CATEGORY = "key.category." + ExtraBitManipulation.MOD_ID;

	// 키 바인딩들
	public static KeyMapping EDIT_DESIGN;
	public static KeyMapping THROW_BIT;
	public static KeyMapping THROW_BIT_BIT_BAG;
	public static KeyMapping OPEN_CHISELED_ARMOR_GUI;
	public static KeyMapping OPEN_CHISELED_ARMOR_SLOTS_GUI;
	public static KeyMapping OPEN_BIT_MAPPING_GUI;
	
	// Modifier key placeholders (not actually registered, just for getColoredKeyBindText)
	public static KeyMapping SHIFT;
	public static KeyMapping CONTROL;
	public static KeyMapping ALT;

	public static void register() {
		ExtraBitManipulation.LOGGER.info("Registering key bindings");

		EDIT_DESIGN = registerKeyBinding("design", GLFW.GLFW_KEY_R);
		THROW_BIT = registerKeyBinding("throw_bit", GLFW.GLFW_KEY_R);
		THROW_BIT_BIT_BAG = registerKeyBinding("throw_bit_bitbag", GLFW.GLFW_KEY_R);
		OPEN_CHISELED_ARMOR_GUI = registerKeyBinding("chiseledarmor", GLFW.GLFW_KEY_G);
		OPEN_CHISELED_ARMOR_SLOTS_GUI = registerKeyBinding("chiseledarmor_slots", GLFW.GLFW_KEY_H);
		OPEN_BIT_MAPPING_GUI = registerKeyBinding("bitmapping", GLFW.GLFW_KEY_R);
		
		// Modifier keys (for tooltip display only)
		SHIFT = createModifierKeyMapping("shift", GLFW.GLFW_KEY_LEFT_SHIFT);
		CONTROL = createModifierKeyMapping("control", GLFW.GLFW_KEY_LEFT_CONTROL);
		ALT = createModifierKeyMapping("alt", GLFW.GLFW_KEY_LEFT_ALT);

		ExtraBitManipulation.LOGGER.info("Key bindings registered");
	}

	private static KeyMapping registerKeyBinding(String name, int defaultKey) {
		KeyMapping keyMapping = new KeyMapping(
				"key." + ExtraBitManipulation.MOD_ID + "." + name,
				InputConstants.Type.KEYSYM,
				defaultKey,
				CATEGORY);
		return KeyBindingHelper.registerKeyBinding(keyMapping);
	}
	
	private static KeyMapping createModifierKeyMapping(String name, int key) {
		// Create but don't register - just for display purposes
		return new KeyMapping(
				"key." + ExtraBitManipulation.MOD_ID + "." + name,
				InputConstants.Type.KEYSYM,
				key,
				CATEGORY);
	}

	// 키 상태 확인 헬퍼 메서드들
	public static boolean isEditDesignPressed() {
		return EDIT_DESIGN != null && EDIT_DESIGN.isDown();
	}

	public static boolean isThrowBitPressed() {
		return THROW_BIT != null && THROW_BIT.isDown();
	}

	public static boolean isOpenChiseledArmorGuiPressed() {
		return OPEN_CHISELED_ARMOR_GUI != null && OPEN_CHISELED_ARMOR_GUI.isDown();
	}

	public static boolean isOpenChiseledArmorSlotsGuiPressed() {
		return OPEN_CHISELED_ARMOR_SLOTS_GUI != null && OPEN_CHISELED_ARMOR_SLOTS_GUI.isDown();
	}

	public static boolean isOpenBitMappingGuiPressed() {
		return OPEN_BIT_MAPPING_GUI != null && OPEN_BIT_MAPPING_GUI.isDown();
	}

	/**
	 * Shift 키가 눌려있는지 확인
	 */
	public static boolean isShiftDown() {
		long handle = Minecraft.getInstance().getWindow().getWindow();
		return InputConstants.isKeyDown(handle, GLFW.GLFW_KEY_LEFT_SHIFT) ||
				InputConstants.isKeyDown(handle, GLFW.GLFW_KEY_RIGHT_SHIFT);
	}

	/**
	 * Ctrl 키가 눌려있는지 확인
	 */
	public static boolean isControlDown() {
		long handle = Minecraft.getInstance().getWindow().getWindow();
		return InputConstants.isKeyDown(handle, GLFW.GLFW_KEY_LEFT_CONTROL) ||
				InputConstants.isKeyDown(handle, GLFW.GLFW_KEY_RIGHT_CONTROL);
	}

	/**
	 * Alt 키가 눌려있는지 확인
	 */
	public static boolean isAltDown() {
		long handle = Minecraft.getInstance().getWindow().getWindow();
		return InputConstants.isKeyDown(handle, GLFW.GLFW_KEY_LEFT_ALT) ||
				InputConstants.isKeyDown(handle, GLFW.GLFW_KEY_RIGHT_ALT);
	}

	/**
	 * 안전하게 플레이어의 메인 핸드 아이템 가져오기
	 */
	private static ItemStack getHeldItemMainhandSafe() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) {
			return ItemStack.EMPTY;
		}
		return mc.player.getMainHandItem();
	}

	/**
	 * 현재 컨텍스트에서 특정 키 바인딩이 활성화되어야 하는지 확인
	 */
	public static boolean shouldEditDesignBeActive() {
		return ItemStackHelper.isDesignStack(getHeldItemMainhandSafe());
	}

	public static boolean shouldThrowBitBeActive() {
		ItemStack stack = getHeldItemMainhandSafe();
		if (stack.isEmpty()) {
			return false;
		}
		
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		if (api == null) {
			return false;
		}
		
		try {
			return api.getItemType(stack) == ItemType.CHISELED_BIT;
		} catch (Exception e) {
			return false;
		}
	}

	public static boolean shouldOpenBitMappingBeActive() {
		return ItemStackHelper.isModelingToolStack(getHeldItemMainhandSafe());
	}
}