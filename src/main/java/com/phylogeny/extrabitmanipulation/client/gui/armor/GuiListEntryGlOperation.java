package com.phylogeny.extrabitmanipulation.client.gui.armor;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.StringUtil;

import com.phylogeny.extrabitmanipulation.armor.GlOperation;
import com.phylogeny.extrabitmanipulation.armor.GlOperation.GlOperationType;
import com.phylogeny.extrabitmanipulation.client.GuiHelper;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import com.phylogeny.extrabitmanipulation.reference.Utility;

public class GuiListEntryGlOperation<L> extends GuiListEntryChiseledArmor<GlOperation> {
	private static final ResourceLocation TEXTURE_ROTATION = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/rotation.png");
	private static final ResourceLocation TEXTURE_TRANSLATION = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/translation.png");
	private static final ResourceLocation TEXTURE_SCALE = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/scale.png");
	private static int scaleFactor;
	private List<EditBox> dataFields = new ArrayList<EditBox>();
	private Button buttonPlus, buttonMinus;
	private ResourceLocation textureIcon;
	private boolean iconHovered;
	private int index;
	private final Predicate<String> numberFilter = text -> {
		if (StringUtil.isNullOrEmpty(text) || text.equals("-"))
			return true;

		try {
			Float.parseFloat(text);
			return true;
		} catch (NumberFormatException e) {
			return false;
		}
	};

	public GuiListEntryGlOperation(GuiListChiseledArmor<GlOperation> listChiseledArmor, GlOperation entryObject,
			int index) {
		super(listChiseledArmor, entryObject);
		int len = entryObject.getType() == GlOperationType.ROTATION ? 4 : 3;
		for (int i = 0; i < len; i++) {
			float data = (i == 0 ? entryObject.getX()
					: (i == 1 ? entryObject.getY() : (i == 2 ? entryObject.getZ() : entryObject.getAngle())));
			if (entryObject.getType() == GlOperationType.TRANSLATION && i < 3
					&& listChiseledArmor.guiChiseledArmor.scalePixel())
				data /= Utility.PIXEL_F;

			dataFields.add(
					createDataField(listChiseledArmor, 20 + i * 45, i == 3 ? 21 : 35, getDataFieldString(data)));
		}
		buttonPlus = createPlusMinusButton(listChiseledArmor, 184, "+");
		buttonMinus = createPlusMinusButton(listChiseledArmor, 198, "-");
		switch (entryObject.getType()) {
			case ROTATION:
				textureIcon = TEXTURE_ROTATION;
				break;
			case TRANSLATION:
				textureIcon = TEXTURE_TRANSLATION;
				break;
			case SCALE:
				textureIcon = TEXTURE_SCALE;
		}
		this.index = index;
		scaleFactor = GuiHelper.getScaleFactorInt();
	}

	public boolean fieldIsFocused() {
		for (EditBox field : dataFields) {
			if (field.isFocused())
				return true;
		}
		return false;
	}

	private String getDataFieldString(float data) {
		return "" + (data == (int) data ? Integer.toString((int) data) : Float.toString(data));
	}

	private Button createPlusMinusButton(GuiListChiseledArmor<GlOperation> listChiseledArmor, int offsetX,
			String text) {
		return Button.builder(Component.literal(text), btn -> {
		}).bounds(listChiseledArmor.getLeft() + offsetX, 0, 12, 12).build();
	}

	private EditBox createDataField(GuiListChiseledArmor<GlOperation> listChiseledArmor, int offsetX, int width,
			String text) {
		EditBox field = new EditBox(minecraft.font, listChiseledArmor.getLeft() + offsetX, 0, width, 9,
				Component.literal(""));
		field.setFilter(numberFilter);
		field.setBordered(false);
		field.setTextColor(-1);
		field.setValue(text);
		field.setHighlightPos(0);
		return field;
	}

	public void formatDataFields(int mouseX, int mouseY) {
		for (int i = 0; i < dataFields.size(); i++) {
			EditBox field = dataFields.get(i);
			changeData(field, i, field.getValue(), true);
			if (!buttonPlus.isHoveredOrFocused() && !buttonMinus.isHoveredOrFocused()
					&& (mouseX < field.getX() || mouseX > field.getX() + field.getWidth() || mouseY < field.getY()
							|| mouseY > field.getY() + field.getHeight()))
				field.setFocused(false);
		}
	}

	@Override
	public void keyTyped(int keyCode, int scanCode) {
		boolean enterPressed = keyCode == InputConstants.KEY_RETURN;
		for (int i = 0; i < dataFields.size(); i++) {
			EditBox field = dataFields.get(i);
			String textInitial = field.getValue();
			if (enterPressed || field.keyPressed(keyCode, scanCode, 0)) {
				if (field.isFocused() && keyCode != InputConstants.KEY_LEFT && keyCode != InputConstants.KEY_RIGHT
						&& !Screen.hasControlDown()
						&& !Screen.isCopy(keyCode))
					changeData(field, i, textInitial, enterPressed);

				if (enterPressed)
					field.setFocused(false);
			}
		}
	}

	private void changeData(EditBox field, int index, String textInitial, boolean changeText) {
		float data = 0;
		try {
			data = Float.parseFloat(field.getValue());
		} catch (NumberFormatException e) {
		}
		int pos = field.getCursorPosition();
		if (changeText) {
			if (index == 3)
				data %= 360;

			field.setValue(getDataFieldString(data));
		}
		field.setCursorPosition(pos);
		if (index == 3)
			data %= 360;

		if (entryObject.getType() == GlOperationType.TRANSLATION && index < 3
				&& listChiseledArmor.guiChiseledArmor.scalePixel())
			data *= Utility.PIXEL_F;

		switch (index) {
			case 0:
				entryObject.setX(data);
				break;
			case 1:
				entryObject.setY(data);
				break;
			case 2:
				entryObject.setZ(data);
				break;
			case 3:
				entryObject.setAngle(data);
		}
		if (!textInitial.equals(field.getValue()))
			listChiseledArmor.guiChiseledArmor.setGlOperationListData(-1, false);
	}

	@Override
	public void updateScreen(boolean isSelected) {
		int y = -Mth.clamp((int) listChiseledArmor.getScrollAmount(), 0, listChiseledArmor.getMaxScroll())
				+ listChiseledArmor.getItemHeightValue() * index + listChiseledArmor.getTop() + 5;
		for (EditBox field : dataFields) {
			// EditBox.tick() was removed in 1.20.4 - just update visibility state
			if (!isSelected)
				field.setFocused(false);

			field.setY(y);
		}
		buttonPlus.setY(y - 2);
		buttonMinus.setY(y - 2);
	}

	@Override
	public void render(GuiGraphics graphics, int slotIndex, int y, int x, int listWidth, int slotHeight, int mouseX,
			int mouseY, boolean isSelected, float partialTicks) {
		iconHovered = mouseX > x + 2 && mouseX < x + 16 && mouseY > y + 1 && mouseY < y + 14;

		RenderSystem.setShaderTexture(0, textureIcon);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		graphics.fill(x + 2, y + 2, x + 15, y + 14, 0xFF00A800);
		RenderSystem.setShaderColor(1, 1, 1, 1);

		double iconX = x + 2;
		double iconY = y + 2;
		double iconWidth = 13;
		double iconHeight = 12;
		if (scaleFactor == 3) {
			iconWidth *= 2 / 3.0F;
			iconHeight *= 2 / 3.0F;
			iconX += 2;
			iconY += 2;
		}
		graphics.blit(textureIcon, (int) iconX, (int) iconY, 0, 0, (int) iconWidth, (int) iconHeight);

		for (EditBox field : dataFields) {
			// Draw field background
			graphics.blit(GuiChiseledArmor.TEXTURE_GUI, field.getX() - 3, field.getY() - 2, 78, 115,
					field.getWidth() + 9, field.getHeight() + 3, 512, 512);
			field.render(graphics, mouseX, mouseY, partialTicks);
		}
		buttonPlus.render(graphics, mouseX, mouseY, partialTicks);
		buttonMinus.render(graphics, mouseX, mouseY, partialTicks);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		float inc = 0.0F;
		boolean shiftDown = Screen.hasShiftDown();
		if (buttonPlus.isHoveredOrFocused() || buttonMinus.isHoveredOrFocused()) {
			inc = buttonPlus.isHoveredOrFocused() ? 1 : -1;
			if (entryObject.getType() == GlOperationType.TRANSLATION) {
				boolean scalePixel = listChiseledArmor.guiChiseledArmor.scalePixel();
				if (scalePixel && shiftDown)
					inc *= 16;

				if (!scalePixel && !shiftDown)
					inc *= Utility.PIXEL_F;
			}
			inc = alterIncrementAmount(inc);
			buttonPlus.playDownSound(minecraft.getSoundManager());
		}
		for (int i = 0; i < dataFields.size(); i++) {
			EditBox field = dataFields.get(i);
			if (inc == 0) {
				field.mouseClicked(mouseX, mouseY, button);
				if (field.isFocused()) {
					float data = 0;
					try {
						data = Float.parseFloat(field.getValue());
					} catch (NumberFormatException e) {
					}
					if (data == 0)
						field.setValue("");

					break;
				}
			} else if (field.isFocused()) {
				if (i == 3) {
					inc = buttonPlus.isHoveredOrFocused() ? 1 : -1;
					if (shiftDown)
						inc *= 90;

					inc = alterIncrementAmount(inc);
				}
				String textInitial = field.getValue();
				try {
					float data = Float.parseFloat(field.getValue()) + inc;
					if (i == 3)
						data %= 360;

					field.setValue(getDataFieldString(data));
				} catch (NumberFormatException e) {
				}
				changeData(field, i, textInitial, true);
				break;
			}
		}
		return super.mouseClicked(mouseX, mouseY, button);
	}

	private float alterIncrementAmount(float inc) {
		long window = minecraft.getWindow().getWindow();
		if (Minecraft.ON_OSX ? InputConstants.isKeyDown(window, InputConstants.KEY_LALT)
				: InputConstants.isKeyDown(window, InputConstants.KEY_LCONTROL))
			inc *= 0.5F;

		if (Minecraft.ON_OSX ? InputConstants.isKeyDown(window, InputConstants.KEY_RALT)
				: InputConstants.isKeyDown(window, InputConstants.KEY_RCONTROL))
			inc *= 0.1F;

		if (InputConstants.isKeyDown(window, InputConstants.KEY_LALT))
			inc *= 0.25F;

		if (InputConstants.isKeyDown(window, InputConstants.KEY_RALT))
			inc *= 10.0F;

		if (InputConstants.isKeyDown(window, InputConstants.KEY_Z))
			inc *= Math.round(Configs.armorZFightingBufferScale * 100000.0) / 100000.0;

		return inc;
	}

	public boolean isElementHovered(boolean isHelpMode) {
		return iconHovered || (isHelpMode && (buttonPlus.isHoveredOrFocused() || buttonMinus.isHoveredOrFocused()));
	}

	public String getElementHoverText(@Nullable String hoverHelpText) {
		if (iconHovered) {
			String name = entryObject.getType().getName();
			return hoverHelpText == null ? name : "GL Operation: " + name + "\n\n" + hoverHelpText;
		}
		return "If one of the fields to the left is focused, pressing these buttons will increase or decrease "
				+ "its contents.\n\nHolding shift affects the base value of the change for the following GL operation fields:\n"
				+ getBaseValueText(GlOperationType.ROTATION, "angle value", "1\u00B0", "90\u00B0") + "\n"
				+ getBaseValueText(GlOperationType.TRANSLATION, "x/y/z values", "1 pixel", "1 meter")
				+ "\n\nHolding the following buttons " + "multiplies the base value by:\n" + ChatFormatting.AQUA
				+ "All fields:" + ChatFormatting.RESET + "\n" + GuiChiseledArmor.getPointSub("Left Control-click")
				+ " 0.5\n" + GuiChiseledArmor.getPointSub("Left Alt-click") + " 0.25\n"
				+ GuiChiseledArmor.getPointSub("Right Control-click") + " 0.1\n"
				+ GuiChiseledArmor.getPointSub("Right Alt-click") + " 10\n"
				+ GuiChiseledArmor.getPointSub("Z-click") + " Z-fighting buffer (default = 1/20th pixel)";
	}

	private String getBaseValueText(GlOperationType operationType, String fieldType, String click, String shiftClick) {
		return ChatFormatting.AQUA + operationType.getName() + " " + fieldType + ":" + ChatFormatting.RESET + "\n"
				+ GuiChiseledArmor.getPointSub("Click") + " " + click + "\n"
				+ GuiChiseledArmor.getPointSub("Shift-click") + " " + shiftClick;
	}
}