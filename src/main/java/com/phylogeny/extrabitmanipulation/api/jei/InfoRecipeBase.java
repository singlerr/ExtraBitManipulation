package com.phylogeny.extrabitmanipulation.api.jei;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public abstract class InfoRecipeBase
{
	private final List<ItemStack> itemStacks;
	private final Identifier identifier;
	private final Identifier image;
	private final int imageWidth;
	private final int imageHeight;
	private final int imageX;
	private final int imageY;
	private final int imageDrawWidth;
	private final int imageDrawHeight;
	protected final Component name;
	protected final Component text;
	protected List<Component> tooltipLines;

	protected InfoRecipeBase(List<ItemStack> itemStacks, JeiInfoMetadata.InfoType infoType, String page,
			int imageWidth, int imageHeight, int imageLeft, int imageTop, int imageRight, int imageBottom,
			String tooltipKeySuffix)
	{
		this.itemStacks = List.copyOf(itemStacks);
		this.identifier = ExtraBitManipulation.id(infoType.recipePath(page));
		this.image = ExtraBitManipulation.id("textures/jei/images/" + page + ".png");
		this.imageWidth = imageWidth;
		this.imageHeight = imageHeight;
		this.imageX = imageLeft;
		this.imageY = imageTop;
		this.imageDrawWidth = imageRight - imageLeft;
		this.imageDrawHeight = imageBottom - imageTop;
		this.name = Component.translatable(translationKey(infoType.path() + ".name." + page));
		String tooltipKey = translationKey(tooltipKeySuffix);
		this.tooltipLines = Translator.translateToLocal(tooltipKey)
				.replace("\\n", "\n")
				.lines()
				.map(line -> (Component) Component.literal(line))
				.toList();
		this.text = Component.literal(Translator.translateToLocal(tooltipKey.replace(".tooltip", ".text")));
	}

	public final List<ItemStack> itemStacks()
	{
		return itemStacks;
	}

	public final Identifier identifier()
	{
		return identifier;
	}

	public final List<Component> tooltipLines()
	{
		return tooltipLines;
	}

	public final boolean isOverImage(double mouseX, double mouseY)
	{
		return mouseX >= imageX && mouseX < imageX + imageDrawWidth
				&& mouseY >= imageY && mouseY < imageY + imageDrawHeight;
	}

	protected final void drawImage(GuiGraphicsExtractor graphics)
	{
		drawFullTexture(graphics, image, imageX, imageY, imageDrawWidth, imageDrawHeight, imageWidth, imageHeight);
	}

	protected static void drawFullTexture(GuiGraphicsExtractor graphics, Identifier image, int x, int y,
			int width, int height, int textureWidth, int textureHeight)
	{
		graphics.blit(RenderPipelines.GUI_TEXTURED, image, x, y, 0.0F, 0.0F,
				width, height, textureWidth, textureHeight, textureWidth, textureHeight);
	}

	protected final void replaceTooltipText(String target, String replacement)
	{
		tooltipLines = tooltipLines.stream()
				.map(line -> (Component) Component.literal(line.getString().replace(target, replacement)))
				.toList();
	}

	protected static String translationKey(String suffix)
	{
		return "jei." + Reference.MOD_ID + "." + suffix;
	}

	public abstract void draw(GuiGraphicsExtractor graphics);
}
