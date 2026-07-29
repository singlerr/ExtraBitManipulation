package com.phylogeny.extrabitmanipulation.api.jei.shape;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeBase;
import com.phylogeny.extrabitmanipulation.api.jei.JeiInfoMetadata;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public final class ShapeInfoRecipe extends InfoRecipeBase
{
	public static final String[] GRAPHIC_NAMES = {
			"sphere", "ellipsoid", "circular_cylinder", "elliptic_cylinder", "circular_cone",
			"elliptic_cone", "cube", "cuboid", "square_pyramid", "rectangular_pyramid"
	};
	private final Identifier symmetricalGraphic;
	private final Identifier asymmetricalGraphic;
	private final int imageIndex;

	public static List<ShapeInfoRecipe> create(List<ItemStack> sculptingStacks)
	{
		List<ShapeInfoRecipe> recipes = new ArrayList<>();
		for (int i = 0; i < JeiInfoMetadata.SHAPE.pages().size(); i++)
			recipes.add(new ShapeInfoRecipe(sculptingStacks, i));
		return recipes;
	}

	private ShapeInfoRecipe(List<ItemStack> sculptingStacks, int imageIndex)
	{
		super(sculptingStacks, JeiInfoMetadata.SHAPE, JeiInfoMetadata.SHAPE.pages().get(imageIndex),
				imageIndex % 3 == 0 ? 746 : 1070, imageIndex % 3 == 0 ? 615 : 690,
				imageIndex % 3 == 0 ? 19 : 2, 22, imageIndex % 3 == 0 ? 142 : 158, 123,
				"shape.tooltip");
		this.imageIndex = imageIndex;
		this.symmetricalGraphic = graphic(GRAPHIC_NAMES[imageIndex * 2]);
		this.asymmetricalGraphic = graphic(GRAPHIC_NAMES[imageIndex * 2 + 1]);
	}

	private static Identifier graphic(String name)
	{
		return ExtraBitManipulation.id("textures/jei/graphics/" + name + ".png");
	}

	@Override
	public void draw(GuiGraphicsExtractor graphics)
	{
		Font font = Minecraft.getInstance().font;
		drawFullTexture(graphics, symmetricalGraphic, -5, -3, 24, 24, 218, 218);
		drawFullTexture(graphics, asymmetricalGraphic, 20, -3, 24, 24, 218, 218);
		drawImage(graphics);

		int nameX = 69;
		int nameWidth = font.width(name);
		if (nameWidth < 103)
			nameX += 52 - nameWidth / 2;
		graphics.text(font, name, nameX, 5, 0xFF000000, false);

		Component solid = Component.translatable(translationKey("shape.name.solid"));
		Component hollow = Component.translatable(translationKey("shape.name.hollow"));
		Component closed = Component.translatable(translationKey("shape.name.closed"));
		Component open = Component.translatable(translationKey("shape.name.open"));
		boolean sloped = imageIndex == 2 || imageIndex == 4;
		int x = imageIndex % 3 == 0 ? 51 : 33;
		int y = imageIndex == 3 ? 25 : sloped ? 30 : 28;
		graphics.text(font, solid, x - font.width(solid) / 2, y, 0xFF000000, false);
		x = 109;
		graphics.text(font, hollow, x - font.width(hollow) / 2, y, 0xFF000000, false);
		if (imageIndex % 3 != 0)
		{
			x = 79;
			y = sloped ? 42 : 36;
			graphics.text(font, closed, x - font.width(closed) / 2, y, 0xFF000000, false);
			graphics.text(font, open, x + 55 - font.width(open) / 2, y, 0xFF000000, false);
		}
	}
}
