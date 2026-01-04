package com.phylogeny.extrabitmanipulation.client.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.concurrent.TimeUnit;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import com.google.common.base.Stopwatch;
import com.google.common.collect.Lists;
import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonBase;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonSelect;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.shape.Shape;

/**
 * BitToolSettingsMenu - Ported to Fabric 1.20.4 Mojang mappings
 * 
 * GUI for configuring bit tool settings with buttons and sliders.
 */
public class GuiBitToolSettingsMenu extends Screen {
	private List<ButtonsSetting> buttonsSettingList = Lists.<ButtonsSetting>newArrayList();
	private List<SliderSetting> sliderSettingList = Lists.<SliderSetting>newArrayList();
	private List<LabelInfo> labels = new ArrayList<>();
	private int buttonCount, lineCount;
	private boolean closing;
	private float visibility;
	private Stopwatch timer = Stopwatch.createStarted();

	public GuiBitToolSettingsMenu() {
		super(Component.literal("Bit Tool Settings"));
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	protected void init() {
		ItemStack stack = ClientHelper.getHeldItemMainhand();
		if (stack.isEmpty())
			return;

		// Clear previous state
		buttonsSettingList.clear();
		sliderSettingList.clear();
		labels.clear();
		buttonCount = 0;

		if (ItemStackHelper.isBitWrenchStack(stack)) {
			lineCount = 1;
			addButtonsSettings(new ButtonsSetting.WrenchMode(), "Mode", ItemBitWrench.MODE_TITLES);
		} else if (ItemStackHelper.isModelingToolStack(stack)) {
			lineCount = 3;
			addButtonsSettings(new ButtonsSetting.ModelAreaMode(), "Area Mode", ItemModelingTool.AREA_MODE_TITLES);
			String[] snapTexts = ItemModelingTool.SNAP_MODE_TITLES;
			String[] snapTextsNew = new String[snapTexts.length];
			for (int i = 0; i < snapTexts.length; i++)
				snapTextsNew[i] = snapTexts[i].replace("Snap-to-Chunk ", "");

			addButtonsSettings(new ButtonsSetting.ModelSnapMode(), "Chunk Snap", snapTextsNew);
			addButtonsSettings(new ButtonsSetting.ModelGuiOpen(), "Open GUI", "On Read", "Off");
		} else if (ItemStackHelper.isSculptingToolStack(stack)) {
			lineCount = 8;
			ItemSculptingTool sculptingTool = (ItemSculptingTool) stack.getItem();
			if (!sculptingTool.removeBits())
				lineCount++;

			addButtonsSettings(new ButtonsSetting.SculptMode(), "Mode", ItemSculptingTool.MODE_TITLES);
			String[] texts = sculptingTool.isCurved() ? Arrays.copyOfRange(Shape.SHAPE_NAMES, 0, 3)
					: new String[] { Shape.SHAPE_NAMES[3], Shape.SHAPE_NAMES[6] };
			addButtonsSettings(new ButtonsSetting.ShapeType(), "Shape", texts);
			addButtonsSettings(new ButtonsSetting.Direction(), "Direction", BitToolSettingsHelper.getDirectionNames());
			addButtonsSettings(new ButtonsSetting.BitGridTargeted(), "Target", "Bits", "Bit Grid");
			addButtonsSettings(new ButtonsSetting.HollowShape(), "Interior", "Hollow", "Solid");
			addButtonsSettings(new ButtonsSetting.OpenEnds(), "Ends", "Open", "Closed");
			if (!sculptingTool.removeBits())
				addButtonsSettings(new ButtonsSetting.OffsetShape(), "Shape Placement", "Offset", "Centered");

			addSliderSetting(new SliderSetting.SemiDiameter(), "Semi Diameter");
			addSliderSetting(new SliderSetting.WallThickness(), "Wall Thickness");
		} else if (ItemStackHelper.isChiseledArmorStack(stack)) {
			lineCount = 4;
			addButtonsSettings(new ButtonsSetting.ArmorMode(), "Mode", ItemChiseledArmor.MODE_TITLES);
			addButtonsSettings(new ButtonsSetting.ArmorScale(), "Scale", ItemChiseledArmor.SCALE_TITLES);
			addButtonsSettings(new ButtonsSetting.ArmorGridTarget(), "Collection Grid", "Blocks", "Bits");
			addButtonsSettings(new ButtonsSetting.ArmorMovingPart(), "Moving Part",
					((ItemChiseledArmor) stack.getItem()).MOVING_PART_TITLES);
		}
	}

	protected void addSliderSetting(SliderSetting sliderSetting, String title) {
		int x = getX();
		int y = getY();
		// Add label for slider
		labels.add(new LabelInfo(title + ":", x - font.width(title + ":") - 5, y + 2));
		
		// Create slider widget (simplified - displays value but not fully interactive)
		GuiSliderSetting slider = new GuiSliderSetting(buttonCount++, x + 13, y - 1, " Bits",
				sliderSetting.getMaxValue(), sliderSetting.getValue());
		sliderSetting.createElements(slider);
		sliderSettingList.add(sliderSetting);
		lineCount -= 2;
	}

	private void addButtonsSettings(ButtonsSetting buttons, String title, String... buttonTexts) {
		int x = getX();
		int y = getY();
		// Add label
		labels.add(new LabelInfo(title + ":", x - font.width(title + ":") - 5, y + 2));
		
		for (int i = 0; i < buttonTexts.length; i++) {
			int buttonWidth = font.width(buttonTexts[i]) + 6;
			GuiButtonSetting button = new GuiButtonSetting(buttonCount++, x, y, buttonWidth, buttonTexts[i]);
			buttons.addButton(button);
			// Register button as renderable widget
			addRenderableWidget(button);
			x += buttonWidth + 4;
		}
		buttons.initButtons();
		buttonsSettingList.add(buttons);
	}

	private int getX() {
		return width / 2 + 5;
	}

	private int getY() {
		return height / 2 - lineCount * 10 + buttonsSettingList.size() * 20 + sliderSettingList.size() * 20 + 4;
	}

	@Override
	public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		if (timer == null)
			timer = Stopwatch.createStarted();

		// Draw gradient background
		guiGraphics.fillGradient(0, 0, width, height, (int) (visibility * 98) << 24,
				(int) (visibility * 128) << 24);

		// Render labels
		for (LabelInfo label : labels) {
			guiGraphics.drawString(font, label.text, label.x, label.y, 0xFFFFFF);
		}
		
		// Render slider values
		int sliderY = height / 2 - lineCount * 10 + buttonsSettingList.size() * 20 + 4;
		for (SliderSetting sliderSetting : sliderSettingList) {
			String valueText = sliderSetting.getValue() + " Bits";
			guiGraphics.drawString(font, valueText, getX() + 13, sliderY + 2, 0xFFFFFF);
			sliderY += 20;
		}

		super.render(guiGraphics, mouseX, mouseY, partialTicks);
		visibility = Math.min(timer.elapsed(TimeUnit.MILLISECONDS) * 0.01F, 1.0F);
		if (closing)
			visibility = 1 - visibility;

		if (visibility == 0) {
			setToolValuesIfDiffrent();
			minecraft.player.closeContainer();
		}
	}

	@Override
	public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
		closing = true;
		timer = Stopwatch.createStarted();
		return true;
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
		boolean result = super.mouseClicked(mouseX, mouseY, mouseButton);
		setToolValuesIfDiffrent();
		return result;
	}

	private void setToolValuesIfDiffrent() {
		for (ButtonsSetting buttonsSetting : buttonsSettingList)
			buttonsSetting.setValueIfDiffrent();

		for (SliderSetting sliderSetting : sliderSettingList)
			sliderSetting.setValueIfDiffrent();
	}

	/**
	 * Helper class for storing label information
	 */
	private static class LabelInfo {
		final String text;
		final int x, y;
		
		LabelInfo(String text, int x, int y) {
			this.text = text;
			this.x = x;
			this.y = y;
		}
	}

	/**
	 * Custom button setting class for bit tool settings
	 */
	public class GuiButtonSetting extends GuiButtonSelect {
		private List<GuiButtonSetting> buttons;

		public GuiButtonSetting(int buttonId, int x, int y, int width, String text) {
			super(buttonId, x, y, width, 12, text, "", -16726016, -8882056);
		}

		@Override
		protected void drawCustomRect(net.minecraft.client.gui.GuiGraphics guiGraphics) {
			// Check if any other button is hovered
			boolean noneElseHovered = true;
			if (buttons != null) {
				for (GuiButtonSetting button : buttons) {
					if (id != button.id && button.isHovered()) {
						noneElseHovered = false;
						break;
					}
				}
			}
			boolean shouldHighlight = (this.selected && noneElseHovered) || isHovered();
			guiGraphics.fill(getX(), getY(), getX() + width, getY() + height, shouldHighlight ? colorFirst : colorSecond);
		}

		public void setButtonList(List<GuiButtonSetting> buttons) {
			this.buttons = buttons;
		}

	}

	/**
	 * Custom slider setting class for Fabric 1.20.4
	 */
	public class GuiSliderSetting {
		private int value;
		private int maxValue;
		private String suffix;
		private int x, y;

		public GuiSliderSetting(int id, int xPos, int yPos, String suf, int maxVal, int currentVal) {
			this.maxValue = maxVal;
			this.value = currentVal;
			this.suffix = suf;
			this.x = xPos;
			this.y = yPos;
		}

		public void setValue(int value) {
			this.value = Math.max(0, Math.min(value, maxValue));
		}

		public void updateSlider() {
			// Update slider display position based on current value
		}

		public int getValueInt() {
			return value;
		}

		public int getMaxValue() {
			return maxValue;
		}

		public String getSuffix() {
			return suffix;
		}

		public int getX() {
			return x;
		}

		public int getY() {
			return y;
		}
	}

}