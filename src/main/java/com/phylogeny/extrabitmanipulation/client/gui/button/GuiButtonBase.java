package com.phylogeny.extrabitmanipulation.client.gui.button;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;

import com.phylogeny.extrabitmanipulation.init.SoundsExtraBitManipulation;

/**
 * Base button class for ExtraBitManipulation - Ported to Fabric 1.20.4 Mojang
 * mappings
 * 
 * Note: Fabric recommends using Button.Builder pattern for button creation.
 * The current implementation uses direct constructor calls for compatibility
 * with the existing codebase structure.
 */
public class GuiButtonBase extends Button {
	public boolean selected;
	public int id; // Retained for compatibility with legacy button ID system
	private boolean silent, helpMode;
	private List<String> hoverText, hoverTextSelected, hoverHelpText;
	private SoundEvent soundSelect, soundDeselect;

	public GuiButtonBase(int buttonId, int x, int y, int width, int height, String text, String hoverText) {
		this(buttonId, x, y, width, height, text, hoverText, null, null);
	}

	public GuiButtonBase(int buttonId, int x, int y, int widthIn, int heightIn, String text,
			String hoverText, @Nullable SoundEvent soundSelect, @Nullable SoundEvent soundDeselect) {
		super(x, y, widthIn, heightIn, Component.literal(text), button -> {
		}, DEFAULT_NARRATION);
		this.id = buttonId;
		this.hoverText = hoverTextSelected = removeEmptyLines(Collections.singletonList(hoverText));
		this.soundSelect = soundSelect;
		this.soundDeselect = soundDeselect;
	}

	public void setSilent(boolean silent) {
		this.silent = silent;
	}

	@Override
	public void playDownSound(SoundManager soundManager) {
		if (silent)
			return;

		if (soundSelect != null) {
			SoundsExtraBitManipulation.playSound(selected ? soundDeselect : soundSelect);
			return;
		}
		super.playDownSound(soundManager);
	}

	@Override
	public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		// Check if mouse is over button
		this.isHovered = mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;
		// Subclasses should override this to draw the button
	}

	public List<String> getHoverText() {
		return helpMode ? hoverHelpText : (selected ? hoverTextSelected : hoverText);
	}

	private List<String> removeEmptyLines(List<String> lines) {
		List<String> linesNew = new ArrayList<>();
		for (String line : lines) {
			if (!line.isEmpty())
				linesNew.add(line);
		}
		return linesNew;
	}

	private List<String> textToLines(String[] text) {
		return removeEmptyLines(Arrays.<String>asList(text));
	}

	public void setHoverText(String... text) {
		hoverText = textToLines(text);
	}

	public void setHoverTextSelected(String... text) {
		hoverTextSelected = textToLines(text);
	}

	public void setHoverHelpText(String... text) {
		hoverHelpText = textToLines(text);
	}

	public void setHelpMode(boolean helpMode) {
		this.helpMode = helpMode;
	}

	public GuiButtonBase setSoundSelect(SoundEvent sound) {
		soundSelect = sound;
		return this;
	}

	public GuiButtonBase setSoundDeselect(SoundEvent sound) {
		soundDeselect = sound;
		return this;
	}

}