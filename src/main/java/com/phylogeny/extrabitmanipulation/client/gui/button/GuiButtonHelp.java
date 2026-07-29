package com.phylogeny.extrabitmanipulation.client.gui.button;

import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;

public final class GuiButtonHelp extends GuiButtonCustom
{
	public GuiButtonHelp(int buttonId, List<GuiButtonBase> buttons, int x, int y,
			String hoverText, String hoverTextSelected)
	{
		super(buttonId, x, y, 12, 12, "?", hoverText);
		setHoverTextSelected(hoverTextSelected);
		setTextOffsetX(0.5F);
		setTextOffsetY(0.5F);
		setPressAction(ignored ->
		{
			selected = !selected;
			setMessage(Component.literal(selected ? "×" : "?"));
			for (GuiButtonBase button : buttons)
				if (button != this)
					button.setHelpMode(selected);
		});
	}

	@Override
	protected void extractCustomRect(GuiGraphicsExtractor graphics)
	{
		int color = selected ? 0xFF00C800 : 0xFF787878;
		graphics.fill(getX(), getY(), getRight(), getBottom(), color);
		graphics.outline(getX(), getY(), getWidth(), getHeight(), 0xFFFFFFFF);
	}
}
