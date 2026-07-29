package com.phylogeny.extrabitmanipulation.api.jei.armor;

import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeBase;
import com.phylogeny.extrabitmanipulation.api.jei.JeiInfoMetadata;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public final class ChiseledArmorInfoRecipe extends InfoRecipeBase
{
	private static final int[][] IMAGE_SIZES = {
			{340, 368}, {549, 536}, {549, 536}, {660, 460}, {504, 288}
	};
	private static final int[][] IMAGE_BOXES = {
			{89, 21, 187, 127}, {78, 19, 186, 125}, {78, 19, 186, 125},
			{76, 32, 186, 108}, {75, 41, 183, 103}
	};
	private final int imageIndex;

	public static List<ChiseledArmorInfoRecipe> create(List<ItemStack> iconStacks)
	{
		List<ChiseledArmorInfoRecipe> recipes = new ArrayList<>();
		for (int i = 0; i < JeiInfoMetadata.CHISELED_ARMOR.pages().size(); i++)
			recipes.add(new ChiseledArmorInfoRecipe(iconStacks, i));
		return recipes;
	}

	private ChiseledArmorInfoRecipe(List<ItemStack> iconStacks, int imageIndex)
	{
		super(iconStacks, JeiInfoMetadata.CHISELED_ARMOR, JeiInfoMetadata.CHISELED_ARMOR.pages().get(imageIndex),
				IMAGE_SIZES[imageIndex][0], IMAGE_SIZES[imageIndex][1],
				IMAGE_BOXES[imageIndex][0], IMAGE_BOXES[imageIndex][1],
				IMAGE_BOXES[imageIndex][2], IMAGE_BOXES[imageIndex][3],
				"chiseled_armor.tooltip." + JeiInfoMetadata.CHISELED_ARMOR.pages().get(imageIndex));
		this.imageIndex = imageIndex;
		replaceTooltipText("@", KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_SLOTS_GUI
				.getKeyBinding().getTranslatedKeyMessage().getString());
	}

	@Override
	public void draw(GuiGraphicsExtractor graphics)
	{
		drawImage(graphics);
		Font font = Minecraft.getInstance().font;
		graphics.text(font, name, 82, 5, 0xFF000000, false);

		Component pageText = text;
		int x = 37;
		int y;
		int wrapWidth = 60;
		if (imageIndex == 0)
		{
			x = 53;
			y = 44;
			wrapWidth = 84;
		}
		else if (imageIndex == 1)
		{
			y = 30;
		}
		else
		{
			y = 23;
			if (imageIndex > 2)
			{
				if (imageIndex == 3)
				{
					pageText = Component.literal(pageText.getString().replace("@",
							KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_GUI.getKeyBinding()
									.getTranslatedKeyMessage().getString()));
					wrapWidth = 73;
					y += 3;
				}
				y += 3;
			}
		}

		for (FormattedCharSequence line : font.split(pageText, wrapWidth))
		{
			graphics.text(font, line, x - font.width(line) / 2, y, 0xFF000000, false);
			y += font.lineHeight;
		}
	}
}
