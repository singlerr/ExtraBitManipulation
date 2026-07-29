package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.mojang.blaze3d.platform.InputConstants;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.GlOperation;
import com.phylogeny.extrabitmanipulation.armor.GlOperation.GlOperationType;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BooleanSupplier;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.glfw.GLFW;

public final class GuiListEntryGlOperation extends GuiListEntryChiseledArmor<GlOperation>
{
	private static final Identifier TEXTURE_ROTATION =
			ExtraBitManipulation.id("textures/guis/rotation.png");
	private static final Identifier TEXTURE_TRANSLATION =
			ExtraBitManipulation.id("textures/guis/translation.png");
	private static final Identifier TEXTURE_SCALE =
			ExtraBitManipulation.id("textures/guis/scale.png");
	private final List<EditBox> dataFields = new ArrayList<>();
	private final Button buttonPlus;
	private final Button buttonMinus;
	private final Identifier textureIcon;
	private boolean iconHovered;
	private boolean changingText;
	private int focusedField = -1;

	public GuiListEntryGlOperation(GuiListChiseledArmor<GlOperation> list, GlOperation operation)
	{
		super(list, operation);
		int fieldCount = operation.getType() == GlOperationType.ROTATION ? 4 : 3;
		for (int fieldIndex = 0; fieldIndex < fieldCount; fieldIndex++)
		{
			float data = component(fieldIndex);
			if (operation.getType() == GlOperationType.TRANSLATION && fieldIndex < 3
					&& list.guiChiseledArmor.scalePixel())
				data /= Utility.PIXEL_F;
			dataFields.add(createDataField(fieldIndex, fieldIndex == 3 ? 21 : 35,
					getDataFieldString(data)));
		}
		buttonPlus = Button.builder(Component.literal("+"), ignored -> stepFocusedField(1.0F))
				.bounds(0, 0, 12, 12).build();
		buttonMinus = Button.builder(Component.literal("-"), ignored -> stepFocusedField(-1.0F))
				.bounds(0, 0, 12, 12).build();
		textureIcon = switch (operation.getType())
		{
			case ROTATION -> TEXTURE_ROTATION;
			case TRANSLATION -> TEXTURE_TRANSLATION;
			case SCALE -> TEXTURE_SCALE;
		};
	}

	private EditBox createDataField(int fieldIndex, int width, String text)
	{
		EditBox field = new EditBox(minecraft.font, 0, 0, width, 9, Component.empty());
		field.setBordered(false);
		field.setTextColor(0xFFFFFFFF);
		field.setValue(text);
		field.setHighlightPos(0);
		field.setResponder(ignored ->
		{
			if (!changingText)
				changeData(field, fieldIndex, false);
		});
		return field;
	}

	public boolean fieldIsFocused()
	{
		return focusedField >= 0 && focusedField < dataFields.size()
				&& dataFields.get(focusedField).isFocused();
	}

	private static String getDataFieldString(float data)
	{
		return data == (int) data ? Integer.toString((int) data) : Float.toString(data);
	}

	public void formatDataFields(double mouseX, double mouseY)
	{
		boolean overStepButton = buttonPlus.isMouseOver(mouseX, mouseY)
				|| buttonMinus.isMouseOver(mouseX, mouseY);
		for (int fieldIndex = 0; fieldIndex < dataFields.size(); fieldIndex++)
		{
			EditBox field = dataFields.get(fieldIndex);
			changeData(field, fieldIndex, true);
			if (!overStepButton && !field.isMouseOver(mouseX, mouseY))
				field.setFocused(false);
		}
		if (!fieldIsFocused())
			focusedField = -1;
	}

	@Override
	public boolean keyPressed(KeyEvent event)
	{
		if (event.isConfirmation())
		{
			for (int fieldIndex = 0; fieldIndex < dataFields.size(); fieldIndex++)
			{
				changeData(dataFields.get(fieldIndex), fieldIndex, true);
				dataFields.get(fieldIndex).setFocused(false);
			}
			focusedField = -1;
			return true;
		}
		return fieldIsFocused() && editFocusedField(() -> dataFields.get(focusedField).keyPressed(event));
	}

	@Override
	public boolean charTyped(CharacterEvent event)
	{
		return fieldIsFocused() && editFocusedField(() -> dataFields.get(focusedField).charTyped(event));
	}

	private boolean editFocusedField(BooleanSupplier edit)
	{
		EditBox field = dataFields.get(focusedField);
		String previousText = field.getValue();
		int previousCursor = field.getCursorPosition();
		changingText = true;
		boolean handled = edit.getAsBoolean();
		boolean valid = isValidNumber(field.getValue());
		if (!valid)
		{
			field.setValue(previousText);
			field.setCursorPosition(Math.min(previousCursor, previousText.length()));
		}
		changingText = false;
		if (handled && valid)
			changeData(field, focusedField, false);
		return handled;
	}

	private static boolean isValidNumber(String text)
	{
		if (text.isEmpty() || text.equals("-"))
			return true;
		try
		{
			return Float.isFinite(Float.parseFloat(text));
		}
		catch (NumberFormatException ignored)
		{
			return false;
		}
	}

	private void changeData(EditBox field, int fieldIndex, boolean normalize)
	{
		float displayValue = parse(field.getValue());
		if (fieldIndex == 3)
			displayValue %= 360.0F;
		if (normalize)
		{
			int cursor = field.getCursorPosition();
			changingText = true;
			field.setValue(getDataFieldString(displayValue));
			field.setCursorPosition(Math.min(cursor, field.getValue().length()));
			changingText = false;
		}

		float storedValue = displayValue;
		if (entryObject.getType() == GlOperationType.TRANSLATION && fieldIndex < 3
				&& listChiseledArmor.guiChiseledArmor.scalePixel())
			storedValue *= Utility.PIXEL_F;
		float previous = component(fieldIndex);
		setComponent(fieldIndex, storedValue);
		if (Float.compare(previous, storedValue) != 0)
			listChiseledArmor.guiChiseledArmor.setGlOperationListData(-1, false);
	}

	private static float parse(String text)
	{
		try
		{
			float value = Float.parseFloat(text);
			return Float.isFinite(value) ? value : 0.0F;
		}
		catch (NumberFormatException ignored)
		{
			return 0.0F;
		}
	}

	private float component(int fieldIndex)
	{
		return switch (fieldIndex)
		{
			case 0 -> entryObject.getX();
			case 1 -> entryObject.getY();
			case 2 -> entryObject.getZ();
			default -> entryObject.getAngle();
		};
	}

	private void setComponent(int fieldIndex, float value)
	{
		switch (fieldIndex)
		{
			case 0 -> entryObject.setX(value);
			case 1 -> entryObject.setY(value);
			case 2 -> entryObject.setZ(value);
			case 3 -> entryObject.setAngle(value);
			default -> throw new IllegalArgumentException("Unknown GL component " + fieldIndex);
		}
	}

	public void tick(boolean selected)
	{
		if (!selected)
		{
			for (EditBox field : dataFields)
				field.setFocused(false);
			focusedField = -1;
		}
	}

	@Override
	public void extractContent(GuiGraphicsExtractor graphics, int mouseX, int mouseY,
			boolean hovered, float partialTick)
	{
		positionWidgets();
		int x = getContentX();
		int y = getContentY();
		iconHovered = mouseX > x + 2 && mouseX < x + 16 && mouseY > y + 1 && mouseY < y + 14;
		graphics.fill(x + 2, y + 2, x + 15, y + 14, 0xFFFF6A00);
		graphics.blit(RenderPipelines.GUI_TEXTURED, textureIcon, x + 2, y + 2,
				0, 0, 13, 12, 13, 12);
		for (EditBox field : dataFields)
		{
			graphics.blit(RenderPipelines.GUI_TEXTURED, GuiChiseledArmor.TEXTURE_GUI,
					field.getX() - 3, field.getY() - 2, 78, 115,
					field.getWidth() + 9, field.getHeight() + 3, 512, 512);
			field.extractRenderState(graphics, mouseX, mouseY, partialTick);
		}
		buttonPlus.extractRenderState(graphics, mouseX, mouseY, partialTick);
		buttonMinus.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	private void positionWidgets()
	{
		int x = getContentX();
		int y = getContentY() + 5;
		for (int fieldIndex = 0; fieldIndex < dataFields.size(); fieldIndex++)
			dataFields.get(fieldIndex).setPosition(x + 20 + fieldIndex * 45, y);
		buttonPlus.setPosition(x + 184, y - 2);
		buttonMinus.setPosition(x + 198, y - 2);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
		super.mouseClicked(event, doubleClick);
		positionWidgets();
		if (buttonPlus.mouseClicked(event, doubleClick) || buttonMinus.mouseClicked(event, doubleClick))
			return true;
		for (int fieldIndex = 0; fieldIndex < dataFields.size(); fieldIndex++)
		{
			EditBox field = dataFields.get(fieldIndex);
			if (!field.mouseClicked(event, doubleClick))
				continue;
			focusedField = fieldIndex;
			if (parse(field.getValue()) == 0.0F)
			{
				changingText = true;
				field.setValue("");
				changingText = false;
			}
			return true;
		}
		return true;
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event)
	{
		return buttonPlus.mouseReleased(event) || buttonMinus.mouseReleased(event)
				|| super.mouseReleased(event);
	}

	private void stepFocusedField(float increment)
	{
		if (!fieldIsFocused())
			return;
		boolean shift = keyDown(GLFW.GLFW_KEY_LEFT_SHIFT) || keyDown(GLFW.GLFW_KEY_RIGHT_SHIFT);
		if (focusedField == 3)
		{
			if (shift)
				increment *= 90.0F;
		}
		else if (entryObject.getType() == GlOperationType.TRANSLATION)
		{
			boolean pixels = listChiseledArmor.guiChiseledArmor.scalePixel();
			if (pixels && shift)
				increment *= 16.0F;
			else if (!pixels && !shift)
				increment *= Utility.PIXEL_F;
		}
		increment = alterIncrementAmount(increment);
		EditBox field = dataFields.get(focusedField);
		float value = parse(field.getValue()) + increment;
		if (focusedField == 3)
			value %= 360.0F;
		changingText = true;
		field.setValue(getDataFieldString(value));
		changingText = false;
		changeData(field, focusedField, true);
	}

	private static float alterIncrementAmount(float increment)
	{
		if (keyDown(GLFW.GLFW_KEY_LEFT_CONTROL) || keyDown(GLFW.GLFW_KEY_LEFT_SUPER))
			increment *= 0.5F;
		if (keyDown(GLFW.GLFW_KEY_RIGHT_CONTROL) || keyDown(GLFW.GLFW_KEY_RIGHT_SUPER))
			increment *= 0.1F;
		if (keyDown(GLFW.GLFW_KEY_LEFT_ALT))
			increment *= 0.25F;
		if (keyDown(GLFW.GLFW_KEY_RIGHT_ALT))
			increment *= 10.0F;
		if (keyDown(GLFW.GLFW_KEY_Z))
			increment *= Math.round(Configs.armorZFightingBufferScale * 100000.0) / 100000.0;
		return increment;
	}

	private static boolean keyDown(int key)
	{
		return InputConstants.isKeyDown(net.minecraft.client.Minecraft.getInstance().getWindow(), key);
	}

	public boolean isElementHovered(boolean helpMode)
	{
		return iconHovered || helpMode && (buttonPlus.isHovered() || buttonMinus.isHovered());
	}

	public String getElementHoverText(@Nullable String hoverHelpText)
	{
		if (iconHovered)
		{
			String name = entryObject.getType().getName();
			return hoverHelpText == null ? name : "GL Operation: " + name + "\n\n" + hoverHelpText;
		}
		return "If one of the fields to the left is focused, pressing these buttons will increase or decrease "
				+ "its contents.\n\nHolding shift affects the base value of the change for the following GL operation fields:\n"
				+ getBaseValueText(GlOperationType.ROTATION, "angle value", "1°", "90°") + "\n"
				+ getBaseValueText(GlOperationType.TRANSLATION, "x/y/z values", "1 pixel", "1 meter")
				+ "\n\nHolding the following buttons multiplies the base value by:\n"
				+ ChatFormatting.AQUA + "All fields:" + ChatFormatting.RESET + "\n"
				+ GuiChiseledArmor.getPointSub("Left Control-click") + " 0.5\n"
				+ GuiChiseledArmor.getPointSub("Left Alt-click") + " 0.25\n"
				+ GuiChiseledArmor.getPointSub("Right Control-click") + " 0.1\n"
				+ GuiChiseledArmor.getPointSub("Right Alt-click") + " 10\n"
				+ GuiChiseledArmor.getPointSub("Z-click")
				+ " Z-fighting buffer (default = 1/20th pixel)";
	}

	private static String getBaseValueText(GlOperationType operationType, String fieldType,
			String click, String shiftClick)
	{
		return ChatFormatting.AQUA + operationType.getName() + " " + fieldType + ":"
				+ ChatFormatting.RESET + "\n" + GuiChiseledArmor.getPointSub("Click") + " " + click
				+ "\n" + GuiChiseledArmor.getPointSub("Shift-click") + " " + shiftClick;
	}
}
