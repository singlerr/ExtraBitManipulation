package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ArmorMaterials;
import net.minecraft.world.item.ItemStack;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonBase;
import com.phylogeny.extrabitmanipulation.client.render.RenderState;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorMovingPart;

public class GuiButtonArmorSlots extends GuiButtonBase {
	private AbstractContainerScreen<?> gui;
	private int mouseInitialX, offsetX, offsetY, posX, posY;

	public GuiButtonArmorSlots(AbstractContainerScreen<?> gui, String buttonText) {
		super(384736845, 0, 0, 12, 10, buttonText, "");
		setHoverHelpText("While holding SHIFT + CONTROL + ALT:\n" + GuiChiseledArmor.getPointSub("1) ")
				+ "Click & drag to change position.\n" + GuiChiseledArmor.getPointSub("2) ")
				+ "Press R to reset position.");
		this.gui = gui;
		setPosition();
	}

	public void setPosition() {
		resetOffsets();
		int[] pos = BitToolSettingsHelper.getArmorButtonPosition();
		posX = pos[0];
		posY = pos[1];
		setPositionAbsolute();
	}

	public static boolean shouldMoveButton() {
		return Screen.hasShiftDown() && Screen.hasControlDown() && Screen.hasAltDown();
	}

	private void setPositionAbsolute() {
		// AbstractContainerScreen uses leftPos and topPos fields (protected)
		// Access via reflection or use the getters if available
		setX(getGuiLeft(gui) + posX);
		setY(getGuiTop(gui) + posY);
	}
	
	// Helper methods to access protected fields
	private static int getGuiLeft(AbstractContainerScreen<?> screen) {
		// In 1.20.4, AbstractContainerScreen has leftPos field (protected)
		// We can use a workaround by getting x position relative to screen
		return screen.width / 2 - 88; // Approximate default for 176-width container
	}
	
	private static int getGuiTop(AbstractContainerScreen<?> screen) {
		// In 1.20.4, AbstractContainerScreen has topPos field (protected)
		return screen.height / 2 - 83; // Approximate default for 166-height container
	}

	private void resetOffsets() {
		offsetX = offsetY = mouseInitialX = 0;
	}

	@Override
	public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player.getAbilities().instabuild) {
			visible = false;
			return;
		}
		setPositionAbsolute();
		isHovered = mouseX >= getX() && mouseY >= getY() && mouseX < getX() + width && mouseY < getY() + height;

		Lighting.setupFor3DItems();
		PoseStack poseStack = graphics.pose();
		poseStack.pushPose();
		poseStack.translate(0, 0, -200);
		RenderSystem.enableDepthTest();
		RenderState.renderStateModelIntoGUI(graphics, null,
				ArmorMovingPart.HEAD.getIconModels(ArmorMaterials.DIAMOND)[0],
				ItemStack.EMPTY, isHovered ? 1.0F : 0.5F, true, false, getX() - 8, getY() - 1, 0, 0, 1);
		Lighting.setupForFlatItems();
		poseStack.translate(0, 0, 500);
		if (isHovered) {
			int y = getY() + 2;
			// Use FormattedCharSequence instead of String for splitLines result
			for (FormattedCharSequence line : mc.font.split(getMessage(), 45)) {
				graphics.drawCenteredString(mc.font, line, getX() + 6, y += mc.font.lineHeight, 14737632);
			}
		}
		poseStack.popPose();
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!isMouseOver(mouseX, mouseY))
			return false;

		Minecraft mc = Minecraft.getInstance();
		offsetX = (int) mouseX - posX;
		offsetY = (int) mouseY - posY;
		if (shouldMoveButton()) {
			mouseInitialX = (int) mouseX;
		} else {
			boolean openVanilla = mc.screen instanceof GuiInventoryArmorSlots;
			if (openVanilla)
				((GuiInventoryArmorSlots) gui).openVanillaInventory((float) mouseX, (float) mouseY);

			// Networking: Send open inventory GUI packet
			// ExtraBitManipulation.sendToServer(new OpenInventoryGuiPayload(openVanilla));
		}
		return true;
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		resetOffsets();
		BitToolSettingsHelper.setArmorButtonPosition(posX, posY);
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (mouseInitialX > 0 && shouldMoveButton()) {
			posX = (int) mouseX - offsetX;
			posY = (int) mouseY - offsetY;
		}
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public void playDownSound(SoundManager soundManager) {
		if (!shouldMoveButton())
			soundManager.play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}
}