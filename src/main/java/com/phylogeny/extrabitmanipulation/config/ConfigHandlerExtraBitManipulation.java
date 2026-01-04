package com.phylogeny.extrabitmanipulation.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;

/**
 * ConfigHandlerExtraBitManipulation - Fabric 1.20.4 (Forge Config API Port)
 * 
 * Forge Config API Port를 사용하여 Forge 스타일의 Config 시스템 구현
 */
public class ConfigHandlerExtraBitManipulation {

	public static final ForgeConfigSpec COMMON_SPEC;
	public static final CommonConfig COMMON;

	public static final ForgeConfigSpec CLIENT_SPEC;
	public static final ClientConfig CLIENT;

	static {
		ForgeConfigSpec.Builder commonBuilder = new ForgeConfigSpec.Builder();
		COMMON = new CommonConfig(commonBuilder);
		COMMON_SPEC = commonBuilder.build();

		ForgeConfigSpec.Builder clientBuilder = new ForgeConfigSpec.Builder();
		CLIENT = new ClientConfig(clientBuilder);
		CLIENT_SPEC = clientBuilder.build();
	}

	public static class CommonConfig {
		// Bit 관련 설정
		public final BooleanValue dropBitsAsFullChiseledBlocks;
		public final BooleanValue placeBitsInInventory;
		public final BooleanValue dropBitsInBlockspace;
		public final IntValue maxBitTransfer;

		// 레시피 설정
		public final BooleanValue enableToolRecipes;
		public final BooleanValue enableArmorRecipes;

		// Bit Stack 설정
		public final BooleanValue saveStatesById;

		public CommonConfig(ForgeConfigSpec.Builder builder) {
			builder.comment("Common configuration for Extra Bit Manipulation")
					.push("general");

			dropBitsAsFullChiseledBlocks = builder
					.comment("If true, bits will be dropped as full chiseled blocks when possible")
					.define("dropBitsAsFullChiseledBlocks", false);

			placeBitsInInventory = builder
					.comment("If true, bits will be placed directly in inventory when possible")
					.define("placeBitsInInventory", true);

			dropBitsInBlockspace = builder
					.comment("If true, dropped bits will spawn in the block's space")
					.define("dropBitsInBlockspace", false);

			maxBitTransfer = builder
					.comment("Maximum number of bits that can be transferred at once")
					.defineInRange("maxBitTransfer", 4096, 1, Integer.MAX_VALUE);

			builder.pop();

			builder.push("recipes");

			enableToolRecipes = builder
					.comment("Enable crafting recipes for Extra Bit Manipulation tools")
					.define("enableToolRecipes", true);

			enableArmorRecipes = builder
					.comment("Enable crafting recipes for chiseled armor")
					.define("enableArmorRecipes", true);

			builder.pop();

			builder.push("bitstack");

			saveStatesById = builder
					.comment("If true, block states are saved by ID for better compatibility")
					.define("saveStatesById", true);

			builder.pop();
		}
	}

	public static class ClientConfig {
		// Shape 렌더링 설정
		public final BooleanValue renderShapePreview;
		public final DoubleValue previewAlpha;
		public final IntValue previewColorAdd;
		public final IntValue previewColorRemove;

		public ClientConfig(ForgeConfigSpec.Builder builder) {
			builder.comment("Client configuration for Extra Bit Manipulation")
					.push("rendering");

			renderShapePreview = builder
					.comment("If true, shape previews will be rendered while using sculpting tools")
					.define("renderShapePreview", true);

			previewAlpha = builder
					.comment("Alpha transparency for shape preview (0.0 - 1.0)")
					.defineInRange("previewAlpha", 0.5, 0.0, 1.0);

			previewColorAdd = builder
					.comment("Color for adding shape preview (RGB hex)")
					.defineInRange("previewColorAdd", 0x00FF00, 0x000000, 0xFFFFFF);

			previewColorRemove = builder
					.comment("Color for removing shape preview (RGB hex)")
					.defineInRange("previewColorRemove", 0xFF0000, 0x000000, 0xFFFFFF);

			builder.pop();
		}
	}

	// Default values for bit mapping
	public static final String[] STATE_TO_BIT_MAP_DEFAULT_VALUES = new String[0];
	public static final String[] BLOCK_TO_BIT_MAP_DEFAULT_VALUES = new String[0];

	// 헬퍼 메서드들 - 자주 사용되는 설정 값에 빠르게 접근
	public static boolean getDropBitsAsFullChiseledBlocks() {
		return COMMON.dropBitsAsFullChiseledBlocks.get();
	}

	public static boolean getPlaceBitsInInventory() {
		return COMMON.placeBitsInInventory.get();
	}

	public static boolean getDropBitsInBlockspace() {
		return COMMON.dropBitsInBlockspace.get();
	}

	public static int getMaxBitTransfer() {
		return COMMON.maxBitTransfer.get();
	}

	public static boolean isRenderShapePreview() {
		return CLIENT.renderShapePreview.get();
	}

	public static double getPreviewAlpha() {
		return CLIENT.previewAlpha.get();
	}
}