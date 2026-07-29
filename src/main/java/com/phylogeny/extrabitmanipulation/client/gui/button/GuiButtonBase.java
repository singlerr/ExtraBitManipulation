package com.phylogeny.extrabitmanipulation.client.gui.button;

import com.phylogeny.extrabitmanipulation.init.SoundsExtraBitManipulation;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import org.jetbrains.annotations.Nullable;

public class GuiButtonBase extends AbstractButton
{
	public final int id;
	public boolean selected;
	private boolean silent;
	private boolean helpMode;
	private List<String> hoverText;
	private List<String> hoverTextSelected;
	private List<String> hoverHelpText = List.of();
	private SoundEvent soundSelect;
	private SoundEvent soundDeselect;
	private Consumer<GuiButtonBase> pressAction = ignored -> {};

	public GuiButtonBase(int buttonId, int x, int y, int width, int height, String text, String hoverText)
	{
		this(buttonId, x, y, width, height, text, hoverText, null, null);
	}

	public GuiButtonBase(int buttonId, int x, int y, int width, int height, String text,
			String hoverText, @Nullable SoundEvent soundSelect, @Nullable SoundEvent soundDeselect)
	{
		super(x, y, width, height, Component.literal(text));
		id = buttonId;
		this.hoverText = this.hoverTextSelected = removeEmptyLines(Collections.singletonList(hoverText));
		this.soundSelect = soundSelect;
		this.soundDeselect = soundDeselect;
		updateTooltip();
	}

	public GuiButtonBase setPressAction(Consumer<GuiButtonBase> pressAction)
	{
		this.pressAction = pressAction;
		return this;
	}

	public void setSilent(boolean silent)
	{
		this.silent = silent;
	}

	@Override
	public void onPress(InputWithModifiers input)
	{
		pressAction.accept(this);
		updateTooltip();
	}

	@Override
	public void playDownSound(SoundManager soundManager)
	{
		if (silent)
			return;
		SoundEvent sound = selected ? soundDeselect : soundSelect;
		if (sound != null)
		{
			SoundsExtraBitManipulation.playSound(sound);
			return;
		}
		super.playDownSound(soundManager);
	}

	@Override
	protected void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		updateTooltip();
	}

	public List<String> getHoverText()
	{
		return helpMode && !hoverHelpText.isEmpty() ? hoverHelpText
				: selected ? hoverTextSelected : hoverText;
	}

	private static List<String> removeEmptyLines(List<String> lines)
	{
		List<String> result = new ArrayList<>();
		for (String line : lines)
			if (line != null && !line.isEmpty())
				result.add(line);
		return result;
	}

	private static List<String> textToLines(String[] text)
	{
		return removeEmptyLines(Arrays.asList(text));
	}

	public void setHoverText(String... text)
	{
		hoverText = textToLines(text);
		updateTooltip();
	}

	public void setHoverTextSelected(String... text)
	{
		hoverTextSelected = textToLines(text);
		updateTooltip();
	}

	public void setHoverHelpText(String... text)
	{
		hoverHelpText = textToLines(text);
		updateTooltip();
	}

	public void setHelpMode(boolean helpMode)
	{
		this.helpMode = helpMode;
		updateTooltip();
	}

	private void updateTooltip()
	{
		List<String> text = getHoverText();
		setTooltip(text.isEmpty() ? null : Tooltip.create(Component.literal(String.join("\n", text))));
	}

	public GuiButtonBase setSoundSelect(SoundEvent sound)
	{
		soundSelect = sound;
		return this;
	}

	public GuiButtonBase setSoundDeselect(SoundEvent sound)
	{
		soundDeselect = sound;
		return this;
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output)
	{
		defaultButtonNarrationText(output);
	}
}
