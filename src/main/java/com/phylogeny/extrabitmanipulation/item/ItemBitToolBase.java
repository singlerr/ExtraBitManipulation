package com.phylogeny.extrabitmanipulation.item;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;

import java.util.List;

import com.phylogeny.extrabitmanipulation.config.ConfigBitToolSettingBoolean;
import com.phylogeny.extrabitmanipulation.config.ConfigBitToolSettingInt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.KeyMapping;

/**
 * ItemBitToolBase - 모든 비트 도구의 기본 클래스
 * 
 * Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public abstract class ItemBitToolBase extends Item {

	public ItemBitToolBase(Properties properties) {
		super(properties.stacksTo(1));
	}

	public ItemBitToolBase() {
		this(new Properties());
	}

	/**
	 * NBT 초기화
	 */
	public void initialize(ItemStack stack) {
		if (!stack.hasTag()) {
			stack.setTag(new CompoundTag());
		}
	}

	/**
	 * 아이템 손상
	 */
	protected void damageItem(ItemStack stack, Player player) {
		// 기본적으로 손상 없음 (내구도 시스템 비활성화)
	}

	/**
	 * 키 정보 추가 (툴팁용)
	 */
	protected static void addKeyInformation(List<Component> tooltip, boolean showAdvanced) {
		// 서브클래스에서 오버라이드
	}

	public static Component colorSettingText(String text, ConfigBitToolSettingInt setting) {
		return Component.literal(text).withStyle(ChatFormatting.YELLOW);
	}

	public static Component colorSettingText(String text, ConfigBitToolSettingBoolean setting) {
		return Component.literal(text).withStyle(ChatFormatting.YELLOW);
	}

	public static String getColoredKeyBindText(KeyMapping keyBind) {
		if (keyBind == null) {
			return "[Unbound]";
		}
		return ChatFormatting.AQUA + keyBind.getTranslatedKeyMessage().getString() + ChatFormatting.RESET;
	}

	public static void addKeybindReminders(List<Component> tooltip, KeyMapping... keyBinds) {
		if (keyBinds == null || keyBinds.length == 0) return;
		StringBuilder sb = new StringBuilder("Hold ");
		for (int i = 0; i < keyBinds.length; i++) {
			if (keyBinds[i] != null) {
				if (i > 0) sb.append(" or ");
				sb.append(getColoredKeyBindText(keyBinds[i]));
			}
		}
		sb.append(" for more info");
		tooltip.add(Component.literal(sb.toString()).withStyle(ChatFormatting.DARK_GRAY));
	}

	public static void addColorInformation(List<Component> tooltip, boolean shiftDown) {
		if (!shiftDown) {
			tooltip.add(Component.literal("Hold SHIFT for settings").withStyle(ChatFormatting.DARK_GRAY));
			tooltip.add(Component.literal("Hold CTRL for usage").withStyle(ChatFormatting.DARK_GRAY));
		}
	}
}
