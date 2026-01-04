package com.phylogeny.extrabitmanipulation.client.gui;

import java.util.List;

import net.minecraft.client.gui.components.Button;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;

import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.client.gui.GuiBitToolSettingsMenu.GuiSliderSetting;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.reference.Configs;

public abstract class SliderSetting {
	private GuiSliderSetting slider;
	private Button plus, minus;
	private int sliderX, sliderY;

	public SliderSetting() {
	}

	public int getMaxValue() {
		return 0;
	}

	public GuiSliderSetting getSlider() {
		return slider;
	}

	public void createElements(GuiSliderSetting slider, int x, int y) {
		this.slider = slider;
		this.sliderX = x;
		this.sliderY = y;

		plus = Button.builder(Component.literal("+"), button -> increment(button))
				.bounds(x + 110, y, 12, 12)
				.build();

		minus = Button.builder(Component.literal("-"), button -> increment(button))
				.bounds(x - 14, y, 12, 12)
				.build();
	}

	public void createElements(GuiSliderSetting slider) {
		createElements(slider, 0, 0);
	}

	public void addAllElements(List<Button> buttonList) {
		if (plus != null)
			buttonList.add(plus);
		if (minus != null)
			buttonList.add(minus);
	}

	public void increment(Button button) {
		boolean add = button == plus;
		if (!add && button != minus)
			return;

		int value = getValue();
		if (add ? value < getMaxValue() : value > 0) {
			slider.setValue(value + (add ? 1 : -1));
			slider.updateSlider();
		}
	}

	protected int getValue() {
		return 0;
	}

	protected abstract void setValue(Player player, int value);

	public void setValueIfDiffrent() {
		int value = slider.getValueInt();
		if (value != getValue())
			setValue(ClientHelper.getPlayer(), value);
	}

	protected CompoundTag getHeldStackNBT() {
		return ItemStackHelper.getNBTOrNew(ClientHelper.getHeldItemMainhand());
	}

	public static class SemiDiameter extends SliderSetting {

		@Override
		public int getMaxValue() {
			return Configs.maxSemiDiameter;
		}

		@Override
		protected int getValue() {
			return BitToolSettingsHelper.getSemiDiameter(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value) {
			BitToolSettingsHelper.setSemiDiameter(player, player.getMainHandItem(), value);
		}

	}

	public static class WallThickness extends SliderSetting {

		@Override
		public int getMaxValue() {
			return Configs.maxWallThickness;
		}

		@Override
		protected int getValue() {
			return BitToolSettingsHelper.getWallThickness(getHeldStackNBT());
		}

		@Override
		protected void setValue(Player player, int value) {
			BitToolSettingsHelper.setWallThickness(player, player.getMainHandItem(), value);
		}

	}

}