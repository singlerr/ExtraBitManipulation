package com.phylogeny.extrabitmanipulation.api.jei;

import java.util.ArrayList;
import java.util.List;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.helpers.IJeiHelpers;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.BlocksExtraBitManipulation;

/**
 * JEI 플러그인 - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * ExtraBitManipulation 모드의 JEI 통합을 제공합니다.
 */
@JeiPlugin
public class JustEnoughItemsPlugin implements IModPlugin {

	public static final ResourceLocation PLUGIN_UID = new ResourceLocation(ExtraBitManipulation.MOD_ID, "jei_plugin");

	@Override
	public ResourceLocation getPluginUid() {
		return PLUGIN_UID;
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		IJeiHelpers jeiHelpers = registration.getJeiHelpers();
		IGuiHelper guiHelper = jeiHelpers.getGuiHelper();

		// Note: Custom recipe categories (e.g., ChiseledArmorRecipeCategory) can be
		// registered here if needed. Currently, armor recipes use vanilla crafting
		// mechanics and are shown in JEI's default crafting category.
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		// 아이템 설명 추가
		addDescription(registration, ItemsExtraBitManipulation.BIT_WRENCH,
				"A tool for rotating, mirroring, translating, and inverting chiseled bits.");

		addDescription(registration, ItemsExtraBitManipulation.MODELING_TOOL,
				"A tool for copying and pasting chiseled bit patterns.");

		// 조각 도구들
		List<ItemStack> sculptingTools = new ArrayList<>();
		sculptingTools.add(new ItemStack(ItemsExtraBitManipulation.SCULPTING_LOOP));
		sculptingTools.add(new ItemStack(ItemsExtraBitManipulation.SCULPTING_SQUARE));
		sculptingTools.add(new ItemStack(ItemsExtraBitManipulation.SCULPTING_SPADE_CURVED));
		sculptingTools.add(new ItemStack(ItemsExtraBitManipulation.SCULPTING_SPADE_SQUARED));

		registration.addIngredientInfo(
				sculptingTools,
				VanillaTypes.ITEM_STACK,
				Component.translatable("jei.extrabitmanipulation.sculpting.description"));

		// 바디 파트 템플릿
		addDescription(registration, BlocksExtraBitManipulation.BODY_PART_TEMPLATE.asItem(),
				"A template block used for creating chiseled armor pieces.");
	}

	private void addDescription(IRecipeRegistration registration, Item item, String description) {
		registration.addIngredientInfo(
				new ItemStack(item),
				VanillaTypes.ITEM_STACK,
				Component.literal(description));
	}

	/**
	 * 번역 헬퍼
	 */
	public static String translate(String langKey) {
		return Component.translatable("jei." + ExtraBitManipulation.MOD_ID + "." + langKey).getString();
	}
}