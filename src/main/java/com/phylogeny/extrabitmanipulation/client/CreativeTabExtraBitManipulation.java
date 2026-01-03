package com.phylogeny.extrabitmanipulation.client;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/**
 * CreativeTabExtraBitManipulation - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 크리에이티브 탭 등록
 * 
 * 참고: 실제 탭 등록은 ModItemGroups에서 수행됩니다.
 * 이 클래스는 하위 호환성을 위해 유지됩니다.
 */
@Environment(EnvType.CLIENT)
public class CreativeTabExtraBitManipulation {

	public static final ResourceLocation TAB_ID = new ResourceLocation(Reference.MOD_ID, "main");

	/**
	 * 이 필드는 ModItemGroups.EXTRA_BIT_TAB을 참조합니다.
	 * 실제 탭은 ModItemGroups.register()에서 등록됩니다.
	 */
	public static CreativeModeTab getCreativeTab() {
		return BuiltInRegistries.CREATIVE_MODE_TAB.get(TAB_ID);
	}

	/**
	 * 탭 아이콘 아이템스택 가져오기
	 */
	public static ItemStack getTabIconItem() {
		if (ItemsExtraBitManipulation.SCULPTING_LOOP != null) {
			return new ItemStack(ItemsExtraBitManipulation.SCULPTING_LOOP);
		}
		return ItemStack.EMPTY;
	}
}