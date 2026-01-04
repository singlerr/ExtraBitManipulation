package com.phylogeny.extrabitmanipulation.client.gui.button;

import java.util.List;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;

/**
 * Help button class - Ported to Fabric 1.20.4 Mojang mappings
 */
public class GuiButtonHelp extends GuiButtonCustom {
	List<Button> buttonList;

	public GuiButtonHelp(int buttonId, List<Button> buttonList, int x, int y, String hoverText,
			String hoverTextSelected) {
		super(buttonId, x, y, 12, 12, "?", hoverText);
		this.buttonList = buttonList;
		setHoverTextSelected(hoverTextSelected);
		setTextOffsetX(0.5F);
		setTextOffsetY(0.5F);
	}

	/**
	 * 버튼 리스트 없이 생성 (나중에 setButtonList로 설정 가능)
	 */
	public GuiButtonHelp(int buttonId, int x, int y, String hoverText, String hoverTextSelected) {
		super(buttonId, x, y, 12, 12, "?", hoverText);
		this.buttonList = new java.util.ArrayList<>();
		setHoverTextSelected(hoverTextSelected);
		setTextOffsetX(0.5F);
		setTextOffsetY(0.5F);
	}

	public void setButtonList(List<Button> buttonList) {
		this.buttonList = buttonList;
	}

	@Override
	public void onClick(double mouseX, double mouseY) {
		super.onClick(mouseX, mouseY);
		boolean helpMode = !selected;
		selected = helpMode;
		for (Button button : buttonList) {
			if (button != this && button instanceof GuiButtonBase)
				((GuiButtonBase) button).setHelpMode(helpMode);
		}
	}

	@Override
	public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
		int xCenter = getX() + 6;
		int yCenter = getY() + 6;
		double radius = 6;
		int red, green, blue;
		if (selected) {
			red = blue = 0;
			green = 200;
		} else {
			red = green = blue = 120;
		}

		// Draw circle using tessellator
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();

		Tesselator tessellator = Tesselator.getInstance();
		BufferBuilder buffer = tessellator.getBuilder();
		buffer.begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);

		buffer.vertex(xCenter, yCenter, 0).color(red, green, blue, 255).endVertex();
		double s = 30;
		for (int k = 0; k <= s; k++) {
			double angle = (Math.PI * 2 * k / s) + Math.toRadians(180);
			buffer.vertex(xCenter + Math.sin(angle) * radius, yCenter + Math.cos(angle) * radius, 0)
					.color(red, green, blue, 255).endVertex();
		}

		tessellator.end();

		RenderSystem.disableBlend();
		super.renderWidget(guiGraphics, mouseX, mouseY, partialTicks);
	}

}