package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerArmorSlots;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenInventoryGui;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public final class GuiInventoryArmorSlots extends AbstractContainerScreen<ContainerPlayerArmorSlots> {
    private static final Identifier BACKGROUND =
            ExtraBitManipulation.id("textures/guis/inventory_chiseled_armor_slots.png");
    private static final int HELP_HIGHLIGHT_COLOR = 1694460416;

    private boolean helpMode;
    private Button helpButton;
    private Button jeiButton;

    public GuiInventoryArmorSlots(
            ContainerPlayerArmorSlots menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
    }

    public boolean isInHelpMode() {
        return helpMode;
    }

    @Override
    protected void init() {
        super.init();
        helpButton = addRenderableWidget(Button.builder(
                        Component.literal(helpMode ? "×" : "?"), ignored -> toggleHelpMode())
                .bounds(leftPos + imageWidth / 2 + 10, topPos + 10, 12, 12)
                .tooltip(Tooltip.create(Component.literal(
                        helpMode ? "Exit help mode" : "Show slot/button hover help text")))
                .build());
        if (FabricLoader.getInstance().isModLoaded("jei")) {
            jeiButton = addRenderableWidget(Button.builder(
                            Component.literal("JEI Info"),
                            ignored -> JeiActions.openChiseledArmorInfo())
                    .bounds(leftPos + imageWidth / 2 - 7, topPos - 27, 46, 26)
                    .tooltip(Tooltip.create(Component.literal("Get more info on Chiseled Armor")))
                    .build());
            jeiButton.visible = helpMode;
        } else {
            jeiButton = null;
        }
    }

    private void toggleHelpMode() {
        helpMode = !helpMode;
        helpButton.setMessage(Component.literal(helpMode ? "×" : "?"));
        helpButton.setTooltip(Tooltip.create(Component.literal(
                helpMode ? "Exit help mode" : "Show slot/button hover help text")));
        if (jeiButton != null) {
            jeiButton.visible = helpMode;
        }
        for (var widget : Screens.getWidgets(this)) {
            if (widget instanceof GuiButtonArmorSlots armorButton) {
                armorButton.setHelpMode(helpMode);
            }
        }
    }

    @Override
    public void extractBackground(
            GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractBackground(graphics, mouseX, mouseY, partialTick);
        graphics.blit(
                RenderPipelines.GUI_TEXTURED,
                BACKGROUND,
                leftPos,
                topPos,
                0.0F,
                0.0F,
                imageWidth,
                imageHeight,
                256,
                256);
        InventoryScreen.extractEntityInInventoryFollowsMouse(
                graphics,
                leftPos + 26,
                topPos + 8,
                leftPos + 75,
                topPos + 78,
                30,
                0.0625F,
                mouseX,
                mouseY,
                minecraft.player);

        if (helpMode) {
            for (int index = ContainerPlayerArmorSlots.CUSTOM_SLOT_START;
                    index < menu.slots.size();
                    index++) {
                Slot slot = menu.slots.get(index);
                int x = leftPos + slot.x;
                int y = topPos + slot.y;
                graphics.fill(x, y, x + 16, y + 16, HELP_HIGHLIGHT_COLOR);
            }
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        // The original armor inventory texture intentionally has no title or inventory labels.
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        if (helpMode
                && hoveredSlot != null
                && hoveredSlot.index >= ContainerPlayerArmorSlots.CUSTOM_SLOT_START) {
            Component relation = Component.literal(hoveredSlot.index < 50 ? "in place of" : "in addition to")
                    .withStyle(ChatFormatting.BLUE);
            Component help = Component.literal(
                            "Only Chiseled Armor with items to render can be put in these slots.\n\n"
                                    + "Armor worn here will render ")
                    .append(relation)
                    .append(Component.literal(
                            " any normally worn armor, but will not confer any additional protection."));
            graphics.setTooltipForNextFrame(font, font.split(help, 260), mouseX, mouseY);
            return;
        }
        super.extractTooltip(graphics, mouseX, mouseY);
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (Configs.armorSlotsGuiExitToMainInventory
                && (event.isEscape() || minecraft.options.keyInventory.matches(event))) {
            openVanillaInventory();
            return true;
        }
        return super.keyPressed(event);
    }

    public void openVanillaInventory() {
        LocalPlayer player = minecraft.player;
        if (player == null) {
            return;
        }

        PacketRegistration.sendToServer(new PacketOpenInventoryGui(true));
        player.clientSideCloseContainer();
        minecraft.gui.setScreen(new InventoryScreen(player));
    }

    /** Loaded only after Fabric Loader confirms that JEI is present. */
    private static final class JeiActions {
        private static void openChiseledArmorInfo() {
            com.phylogeny.extrabitmanipulation.api.jei.JustEnoughItemsPlugin.openCategory(
                    com.phylogeny.extrabitmanipulation.api.jei.armor.ChiseledArmorInfoRecipeCategory.TYPE);
        }
    }
}
