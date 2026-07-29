package com.phylogeny.extrabitmanipulation.client.gui.button;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.SoundsExtraBitManipulation;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

public final class GuiButtonTextured extends GuiButtonBase
{
	private static final Identifier BOX_CHECKED =
			ExtraBitManipulation.id("textures/guis/box_checked.png");
	private static final Identifier BOX_UNCHECKED =
			ExtraBitManipulation.id("textures/guis/box_unchecked.png");
	private final Identifier selectedTexture;
	private final Identifier deselectedTexture;

	public GuiButtonTextured(int buttonId, int x, int y, int width, int height, String hoverText,
			Identifier selectedTexture, Identifier deselectedTexture,
			@Nullable SoundEvent boxCheck, @Nullable SoundEvent boxUncheck)
	{
		super(buttonId, x, y, width, height, "", hoverText, boxCheck, boxUncheck);
		this.selectedTexture = selectedTexture;
		this.deselectedTexture = deselectedTexture;
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		super.extractContents(graphics, mouseX, mouseY, partialTick);
		int offset = isHoveredOrFocused() ? 1 : 0;
		graphics.blit(RenderPipelines.GUI_TEXTURED, selected ? selectedTexture : deselectedTexture,
				getX() - offset, getY() - offset, 0, 0,
				getWidth() + offset * 2, getHeight() + offset * 2,
				getWidth(), getHeight());
	}

	public static GuiButtonTextured createCheckBox(int buttonId, int x, int y, int width, int height,
			String hoverText)
	{
		return new GuiButtonTextured(buttonId, x, y, width, height, hoverText,
				BOX_CHECKED, BOX_UNCHECKED, SoundsExtraBitManipulation.boxCheck,
				SoundsExtraBitManipulation.boxUncheck);
	}
}
