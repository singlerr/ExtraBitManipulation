package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import java.util.List;
import java.util.stream.Collectors;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.EffectRenderingInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.armor.capability.IChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.client.GuiHelper;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonHelp;
import com.phylogeny.extrabitmanipulation.client.render.RenderState;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerArmorSlots;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.Reference;

public class GuiInventoryArmorSlots extends EffectRenderingInventoryScreen<ContainerPlayerArmorSlots> {
	private static final ResourceLocation BACKGROUND = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/inventory_chiseled_armor_slots.png");
	private static final ResourceLocation IMAGE = new ResourceLocation(Reference.MOD_ID,
			"textures/jei/images/chiseled_helmet.png");
	private static final int[] ICON_STACK_OFFSETS = new int[] { 3, 1, 0, -3 };
	private float oldMouseX, oldMouseY;
	private boolean helpMode;
	private GuiButtonHelp buttonHelp;
	private Button buttonJEI;

	public GuiInventoryArmorSlots(ContainerPlayerArmorSlots container, net.minecraft.world.entity.player.Inventory inv,
			Component title) {
		super(container, inv, title);
		helpMode = false;
	}

	public boolean isInHelpMode() {
		return helpMode;
	}

	private void resetGuiLeft() {
		this.leftPos = (this.width - this.imageWidth) / 2;
	}

	@Override
	public void containerTick() {
		super.containerTick();
		resetGuiLeft();
	}

	@Override
	protected void init() {
		super.init();
		resetGuiLeft();
		buttonHelp = new GuiButtonHelp(100, leftPos + imageWidth / 2 + 10, topPos + 10,
				"Show slot/button hover help text", "Exit help mode");
		buttonHelp.selected = helpMode;
		addRenderableWidget(buttonHelp);

		// JEI button (only visible in help mode if JEI is loaded)
		buttonJEI = Button.builder(Component.literal(""), btn -> {
			// JEI integration: Open category
			// JustEnoughItemsPlugin.openCategory(ChiseledArmorInfoRecipeCategory.UID);
		}).bounds(leftPos + imageWidth / 2 - 7, topPos - 27, 46, 26).build();
		buttonJEI.visible = false; // JEI integration needs separate handling
		addRenderableWidget(buttonJEI);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		if (!helpMode)
			return;

		int color = buttonJEI.isHoveredOrFocused() ? 16777120 : -1;
		int centerX = imageWidth / 2;
		graphics.drawString(font, "JEI", centerX + -3, -23, color, false);
		graphics.drawString(font, "Info", centerX + -4, -13, color, false);
		RenderSystem.setShaderTexture(0, IMAGE);
		int x = centerX + 17;
		int y = -24;
		graphics.blit(IMAGE, x, y, 0, 0, 18, 20);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		renderBackground(graphics, mouseX, mouseY, partialTicks);
		oldMouseX = mouseX;
		oldMouseY = mouseY;
		super.render(graphics, mouseX, mouseY, partialTicks);

		// Draw hovering text for buttons
		if (buttonHelp.isHoveredOrFocused()) {
			List<Component> tooltipComponents = buttonHelp.getHoverText().stream()
					.map(Component::literal)
					.collect(Collectors.toList());
			graphics.renderComponentTooltip(font, tooltipComponents, mouseX, mouseY);
		}
		if (buttonJEI.isHoveredOrFocused()) {
			graphics.renderTooltip(font, Component.literal("Get more info on Chiseled Armor"), mouseX, mouseY);
		}

		boolean cancelStackHoverTextRender = false;
		if (helpMode) {
			Slot slot = hoveredSlot;
			if (slot != null && slot.getContainerSlot() > 45) {
				graphics.renderTooltip(font,
						Component.literal(
								"Only Chiseled Armor with items to render can be put in these slots.\n\nArmor worn here will render "
										+ ChatFormatting.BLUE
										+ (slot.getContainerSlot() < 50 ? "in place of" : "in addition to")
										+ ChatFormatting.WHITE
										+ " any normally worn armor, but will not confer any additional protection."),
						mouseX, mouseY);
				cancelStackHoverTextRender = true;
			}
		}
		if (!cancelStackHoverTextRender)
			renderTooltip(graphics, mouseX, mouseY);
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		graphics.blit(BACKGROUND, leftPos, topPos, 0, 0, imageWidth, imageHeight);
		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, leftPos + 26, topPos + 8, leftPos + 75,
				topPos + 78, 30, 0.0625F, mouseX, mouseY, minecraft.player);

		PoseStack poseStack = graphics.pose();
		poseStack.pushPose();
		poseStack.translate(0, 0, -200);
		Lighting.setupFor3DItems();
		RenderSystem.enableDepthTest();
		IChiseledArmorSlotsHandler cap = ChiseledArmorSlotsHandler.getCapability(minecraft.player);
		for (int i = 0; i < ChiseledArmorSlotsHandler.COUNT_SETS; i++) {
			for (int j = 0; j < ChiseledArmorSlotsHandler.COUNT_TYPES; j++) {
				if (cap == null || cap.getStackInSlot(j * ChiseledArmorSlotsHandler.COUNT_TYPES + i).isEmpty()) {
					RenderState.renderStateModelIntoGUI(graphics, null, ArmorType.values()[i].getIconModel(),
							ItemStack.EMPTY, 0.4F, true, false,
							leftPos + 71 + 18 * j + (j == 0 ? 0 : 21), topPos + 6 + i * 18 + ICON_STACK_OFFSETS[i], 0,
							0, 1);
				}
			}
		}
		poseStack.popPose();
		if (helpMode) {
			int x, y;
			for (int i = 0; i < ChiseledArmorSlotsHandler.COUNT_SETS; i++) {
				for (int j = 0; j < ChiseledArmorSlotsHandler.COUNT_TYPES; j++) {
					Slot slot = menu.slots.get(46 + i * ChiseledArmorSlotsHandler.COUNT_TYPES + j);
					x = leftPos + slot.x;
					y = topPos + slot.y;
					graphics.fill(x, y, x + 16, y + 16, GuiChiseledArmor.HELP_TEXT_BACKGROUNG_COLOR);
				}
			}
		}
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (Configs.armorSlotsGuiExitToMainInventory && (keyCode == InputConstants.KEY_ESCAPE
				|| minecraft.options.keyInventory.matches(keyCode, scanCode))) {
			openVanillaInventory(oldMouseX, oldMouseY);
			// Networking: Send open inventory GUI packet
			// ExtraBitManipulation.sendToServer(new OpenInventoryGuiPayload(true));
			return true;
		}
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	public void openVanillaInventory(float mouseX, float mouseY) {
		Player player = minecraft.player;
		player.containerMenu.removed(player);
		InventoryScreen gui = new InventoryScreen(player);
		minecraft.setScreen(gui);
	}
}