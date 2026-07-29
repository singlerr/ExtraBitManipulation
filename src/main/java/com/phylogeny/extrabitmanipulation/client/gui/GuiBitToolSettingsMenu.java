package com.phylogeny.extrabitmanipulation.client.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.shape.Shape;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public final class GuiBitToolSettingsMenu extends Screen
{
	private static final long FADE_NANOS = 100_000_000L;
	private final List<AbstractWidget> widgets = new ArrayList<>();
	private long transitionStarted = System.nanoTime();
	private boolean closing;
	private int nextY;

	public GuiBitToolSettingsMenu()
	{
		super(Component.literal("Bit Tool Settings"));
	}

	@Override
	protected void init()
	{
		widgets.clear();
		ItemStack stack = minecraft.player == null ? ItemStack.EMPTY : minecraft.player.getMainHandItem();
		int rows = rowCount(stack);
		nextY = height / 2 - rows * 10 + 4;

		if (ItemStackHelper.isBitWrenchStack(stack))
		{
			addButtons(new ButtonsSetting.WrenchMode(), "Mode", ItemBitWrench.MODE_TEXT);
		}
		else if (ItemStackHelper.isModelingToolStack(stack))
		{
			addButtons(new ButtonsSetting.ModelAreaMode(), "Area Mode", ItemModelingTool.AREA_MODE_TITLES);
			addButtons(new ButtonsSetting.ModelSnapMode(), "Chunk Snap", Arrays.stream(ItemModelingTool.SNAP_MODE_TITLES)
					.map(text -> text.replace("Snap-to-Chunk ", "")).toArray(String[]::new));
			addButtons(new ButtonsSetting.ModelGuiOpen(), "Open GUI", "On Read", "Off");
		}
		else if (ItemStackHelper.isSculptingToolStack(stack))
		{
			ItemSculptingTool tool = (ItemSculptingTool) stack.getItem();
			addButtons(new ButtonsSetting.SculptMode(), "Mode", ItemSculptingTool.MODE_TITLES);
			addButtons(new ButtonsSetting.ShapeType(), "Shape", tool.isCurved()
					? Arrays.copyOfRange(Shape.SHAPE_NAMES, 0, 3)
					: new String[]{Shape.SHAPE_NAMES[3], Shape.SHAPE_NAMES[6]});
			addButtons(new ButtonsSetting.Direction(), "Direction", BitToolSettingsHelper.getDirectionNames());
			addButtons(new ButtonsSetting.BitGridTargeted(), "Target", "Bits", "Bit Grid");
			addButtons(new ButtonsSetting.HollowShape(), "Interior", "Hollow", "Solid");
			addButtons(new ButtonsSetting.OpenEnds(), "Ends", "Open", "Closed");
			if (!tool.removeBits())
				addButtons(new ButtonsSetting.OffsetShape(), "Shape Placement", "Offset", "Centered");
			addSlider(new SliderSetting.SemiDiameter(), "Semi Diameter");
			addSlider(new SliderSetting.WallThickness(), "Wall Thickness");
		}
		else if (stack.getItem() instanceof ItemChiseledArmor armor)
		{
			addButtons(new ButtonsSetting.ArmorMode(), "Mode", ItemChiseledArmor.MODE_TITLES);
			addButtons(new ButtonsSetting.ArmorScale(), "Scale", ItemChiseledArmor.SCALE_TITLES);
			addButtons(new ButtonsSetting.ArmorGridTarget(), "Collection Grid", "Blocks", "Bits");
			addButtons(new ButtonsSetting.ArmorMovingPart(), "Moving Part", armor.MOVING_PART_TITLES);
		}
	}

	private static int rowCount(ItemStack stack)
	{
		if (ItemStackHelper.isBitWrenchStack(stack))
			return 1;
		if (ItemStackHelper.isModelingToolStack(stack))
			return 3;
		if (stack.getItem() instanceof ItemSculptingTool tool)
			return tool.removeBits() ? 8 : 9;
		return ItemStackHelper.isChiseledArmorStack(stack) ? 4 : 0;
	}

	private void addButtons(ButtonsSetting setting, String title, String... texts)
	{
		int x = width / 2 + 5;
		addLabel(title, x, nextY);
		int selected = Math.clamp(setting.getValue(), 0, texts.length - 1);
		List<Button> buttons = new ArrayList<>(texts.length);
		for (int index = 0; index < texts.length; index++)
		{
			int option = index;
			String text = texts[index];
			int buttonWidth = font.width(selectedText(text)) + 6;
			Button button = Button.builder(Component.literal(displayText(text, selected == index)), ignored ->
			{
				setting.select(option);
				updateSelection(buttons, texts, option);
			}).bounds(x, nextY, buttonWidth, 14)
					.tooltip(Tooltip.create(Component.literal(title + ": " + text))).build();
			buttons.add(button);
			addControl(button);
			x += buttonWidth + 4;
		}
		nextY += 20;
	}

	private static void updateSelection(List<Button> buttons, String[] texts, int selected)
	{
		for (int index = 0; index < buttons.size(); index++)
			buttons.get(index).setMessage(Component.literal(displayText(texts[index], selected == index)));
	}

	private static String displayText(String text, boolean selected)
	{
		return selected ? selectedText(text) : text;
	}

	private static String selectedText(String text)
	{
		return "[ " + text + " ]";
	}

	private void addSlider(SliderSetting setting, String title)
	{
		int sliderX = width / 2 + 18;
		addLabel(title, width / 2 + 5, nextY);
		IntSlider slider = addControl(new IntSlider(sliderX, nextY, setting, title));
		addControl(Button.builder(Component.literal("−"), ignored -> slider.step(-1))
				.bounds(sliderX - 15, nextY, 14, 14)
				.tooltip(Tooltip.create(Component.literal("Decrease " + title))).build());
		addControl(Button.builder(Component.literal("+"), ignored -> slider.step(1))
				.bounds(sliderX + 101, nextY, 14, 14)
				.tooltip(Tooltip.create(Component.literal("Increase " + title))).build());
		nextY += 20;
	}

	private void addLabel(String title, int controlX, int y)
	{
		int labelWidth = font.width(title);
		StringWidget label = new StringWidget(controlX - labelWidth - 10, y + 2, labelWidth, 12,
				Component.literal(title), font);
		addRenderableOnly(label);
		widgets.add(label);
	}

	private <T extends AbstractWidget> T addControl(T widget)
	{
		addRenderableWidget(widget);
		widgets.add(widget);
		return widget;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		float visibility = visibility();
		int top = Math.round(visibility * 98) << 24;
		int bottom = Math.round(visibility * 128) << 24;
		graphics.fillGradient(0, 0, width, height, top, bottom);
		widgets.forEach(widget -> widget.setAlpha(visibility));
		super.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public void tick()
	{
		ItemStack stack = minecraft.player == null ? ItemStack.EMPTY : minecraft.player.getMainHandItem();
		if (!ItemStackHelper.isBitToolStack(stack) && !ItemStackHelper.isChiseledArmorStack(stack))
			requestClose();
		if (closing && System.nanoTime() - transitionStarted >= FADE_NANOS)
			super.onClose();
	}

	@Override
	public boolean keyPressed(KeyEvent event)
	{
		if (minecraft.options.keyInventory.matches(event))
		{
			requestClose();
			return true;
		}
		return super.keyPressed(event);
	}

	@Override
	public void onClose()
	{
		requestClose();
	}

	public void requestClose()
	{
		if (!closing)
		{
			closing = true;
			transitionStarted = System.nanoTime();
		}
	}

	@Override
	public boolean isPauseScreen()
	{
		return false;
	}

	private float visibility()
	{
		float progress = Math.min(1, (System.nanoTime() - transitionStarted) / (float) FADE_NANOS);
		return closing ? 1 - progress : progress;
	}

	private static final class IntSlider extends AbstractSliderButton
	{
		private final SliderSetting setting;
		private final int max;
		private int current;

		private IntSlider(int x, int y, SliderSetting setting, String title)
		{
			super(x, y, 100, 14, Component.empty(), normalize(setting.getValue(), setting.getMaxValue()));
			this.setting = setting;
			max = Math.max(0, setting.getMaxValue());
			current = Math.clamp(setting.getValue(), 0, max);
			setTooltip(Tooltip.create(Component.literal(title), Component.literal(title + " slider")));
			updateMessage();
		}

		private void step(int amount)
		{
			setValue(normalize(Math.clamp(current + amount, 0, max), max));
		}

		@Override
		protected void updateMessage()
		{
			setMessage(Component.literal(current + " Bits"));
		}

		@Override
		protected void applyValue()
		{
			current = max == 0 ? 0 : (int) Math.round(value * max);
			setting.set(current);
		}

		private static double normalize(int value, int max)
		{
			return max <= 0 ? 0 : Math.clamp(value, 0, max) / (double) max;
		}
	}
}
