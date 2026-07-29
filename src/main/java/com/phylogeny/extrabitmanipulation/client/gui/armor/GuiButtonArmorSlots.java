package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.mojang.blaze3d.platform.InputConstants;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.mixin.client.AbstractContainerScreenAccessor;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenInventoryGui;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.apache.commons.lang3.tuple.Pair;
import org.lwjgl.glfw.GLFW;

public final class GuiButtonArmorSlots extends AbstractButton {
    private static final Component MOVE_HELP = Component.literal(
            "While holding SHIFT + CONTROL + ALT:\n"
                    + "1) Click and drag to change position.\n"
                    + "2) Press R to reset position.");

    private final AbstractContainerScreen<?> screen;
    private final ItemStack icon;
    private int dragOffsetX;
    private int dragOffsetY;
    private int posX;
    private int posY;
    private boolean dragging;
    private boolean helpMode;

    public GuiButtonArmorSlots(AbstractContainerScreen<?> screen, String buttonText) {
        super(0, 0, 12, 10, Component.literal(buttonText));
        this.screen = screen;
        this.icon = ItemsExtraBitManipulation.chiseledHelmetDiamond == null
                ? ItemStack.EMPTY
                : new ItemStack(ItemsExtraBitManipulation.chiseledHelmetDiamond);
        setPosition();
        updateTooltip();
    }

    public void setPosition() {
        Pair<Integer, Integer> position = BitToolSettingsHelper.getArmorButtonPosition();
        posX = position.getLeft();
        posY = position.getRight();
        updateAbsolutePosition();
    }

    public void setHelpMode(boolean helpMode) {
        this.helpMode = helpMode;
        updateTooltip();
    }

    private void updateTooltip() {
        setTooltip(Tooltip.create(helpMode ? MOVE_HELP : getMessage()));
    }

    public static boolean shouldMoveButton() {
        Minecraft minecraft = Minecraft.getInstance();
        return isEitherKeyDown(minecraft, GLFW.GLFW_KEY_LEFT_SHIFT, GLFW.GLFW_KEY_RIGHT_SHIFT)
                && isEitherKeyDown(minecraft, GLFW.GLFW_KEY_LEFT_CONTROL, GLFW.GLFW_KEY_RIGHT_CONTROL)
                && isEitherKeyDown(minecraft, GLFW.GLFW_KEY_LEFT_ALT, GLFW.GLFW_KEY_RIGHT_ALT);
    }

    private static boolean isEitherKeyDown(Minecraft minecraft, int leftKey, int rightKey) {
        return InputConstants.isKeyDown(minecraft.getWindow(), leftKey)
                || InputConstants.isKeyDown(minecraft.getWindow(), rightKey);
    }

    private void updateAbsolutePosition() {
        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) screen;
        setPosition(accessor.extrabitmanipulation$getLeftPos() + posX,
                accessor.extrabitmanipulation$getTopPos() + posY);
    }

    @Override
    protected void extractContents(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        updateAbsolutePosition();
        int borderColor = isHoveredOrFocused() ? 0xFFFFFFFF : 0xFF808080;
        graphics.fill(getX() - 1, getY() - 1, getRight() + 1, getBottom() + 1, 0xB0000000);
        graphics.outline(getX() - 1, getY() - 1, getWidth() + 2, getHeight() + 2, borderColor);
        if (icon.isEmpty()) {
            graphics.centeredText(Minecraft.getInstance().font, "A", getX() + getWidth() / 2, getY() + 1, -1);
        } else {
            graphics.item(icon, getX() - 2, getY() - 3);
        }
    }

    @Override
    public void onPress(InputWithModifiers input) {
        if (input instanceof MouseButtonEvent mouse && shouldMoveButton()) {
            dragging = true;
            dragOffsetX = (int) Math.round(mouse.x()) - getX();
            dragOffsetY = (int) Math.round(mouse.y()) - getY();
            return;
        }

        if (screen instanceof GuiInventoryArmorSlots armorScreen) {
            armorScreen.openVanillaInventory();
        } else {
            PacketRegistration.sendToServer(new PacketOpenInventoryGui(false));
        }
    }

    @Override
    protected void onDrag(MouseButtonEvent event, double deltaX, double deltaY) {
        if (!dragging || !shouldMoveButton()) {
            return;
        }

        AbstractContainerScreenAccessor accessor = (AbstractContainerScreenAccessor) screen;
        posX = (int) Math.round(event.x()) - dragOffsetX - accessor.extrabitmanipulation$getLeftPos();
        posY = (int) Math.round(event.y()) - dragOffsetY - accessor.extrabitmanipulation$getTopPos();
        updateAbsolutePosition();
    }

    @Override
    public void onRelease(MouseButtonEvent event) {
        if (dragging) {
            BitToolSettingsHelper.setArmorButtonPosition(posX, posY);
        }
        dragging = false;
    }

    @Override
    public void playDownSound(SoundManager soundManager) {
        if (!shouldMoveButton()) {
            super.playDownSound(soundManager);
        }
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
