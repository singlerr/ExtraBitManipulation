package com.phylogeny.extrabitmanipulation.api.jei.armor;

import java.util.List;
import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeCategoryBase;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.BlocksExtraBitManipulation;
import mezz.jei.api.helpers.IGuiHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.resources.ResourceLocation;

/**
 * ChiseledArmorInfoRecipeCategory - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public class ChiseledArmorInfoRecipeCategory extends InfoRecipeCategoryBase<ChiseledArmorInfoRecipe> {

	public static final ResourceLocation UID = new ResourceLocation(ExtraBitManipulation.MOD_ID, "armor_info");

	public ChiseledArmorInfoRecipeCategory(IGuiHelper guiHelper) {
		super(guiHelper, UID, "jei.extrabitmanipulation.category.armor",
				new ItemStack(BlocksExtraBitManipulation.BODY_PART_TEMPLATE), 160, 100, ChiseledArmorInfoRecipe.class);
	}

	public ChiseledArmorInfoRecipeCategory(IGuiHelper guiHelper, List<ItemStack> armorStacks) {
		this(guiHelper);
	}
}