package com.phylogeny.extrabitmanipulation.client.gui.armor;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.ArmorItem;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.GlOperation;
import com.phylogeny.extrabitmanipulation.armor.GlOperation.GlOperationType;
import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.client.GuiHelper;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonHelp;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonSelect;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonSelectTextured;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonTab;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonTextured;
import com.phylogeny.extrabitmanipulation.container.ContainerChiseledArmor;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorMovingPart;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ModelMovingPart;
// import com.phylogeny.extrabitmanipulation.proxy.ProxyCommon; // Removed - Fabric doesn't use proxies
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Reference;

public class GuiChiseledArmor extends AbstractContainerScreen<ContainerChiseledArmor> {
	public static final ResourceLocation TEXTURE_GUI = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/chiseled_armor.png");
	public static final int HELP_TEXT_BACKGROUNG_COLOR = 0x65008800;
	private static final ResourceLocation TEXTURE_ROTATION = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/rotation_large.png");
	private static final ResourceLocation TEXTURE_TRANSLATION = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/translation_large.png");
	private static final ResourceLocation TEXTURE_SCALE = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/scale_large.png");
	private static final ResourceLocation TEXTURE_ILLUMINATION_OFF = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/full_illumination_off.png");
	private static final ResourceLocation TEXTURE_ILLUMINATION_ON = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/full_illumination_on.png");
	private static final ResourceLocation TEXTURE_PLAYER_FOLLOW_CURSOR = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/player_follow_cursor.png");
	private static final ResourceLocation TEXTURE_PLAYER_ROTATE = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/player_rotate.png");
	private static final ResourceLocation TEXTURE_SCALE_PIXEL = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/scale_pixel.png");
	private static final ResourceLocation TEXTURE_SCALE_METER = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/scale_meter.png");
	private static final ResourceLocation TEXTURE_ADD = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/add.png");
	private static final ResourceLocation TEXTURE_DELETE = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/delete.png");
	private static final ResourceLocation TEXTURE_MOVE_UP = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/move_up.png");
	private static final ResourceLocation TEXTURE_MOVE_DOWN = new ResourceLocation(Reference.MOD_ID,
			"textures/guis/move_down.png");
	private static final String[] GL_OPERATION_TITLES = new String[] { "Rotation", "Translation", "Scale" };
	private static final String[] GL_OPERATION_DATA_TITLES = new String[] { "X component", "Y component", "Z component",
			"Angle" };
	private static String glOperationHoverHelpText, glOperationHoverKeysHelpText;
	private static final float PLAYER_HEIGHT_HALF = 37.25F;
	private static final float PLAYER_HEIGHT_EYES = 64.5F;

	private GuiListArmorItem[][] armorItemLists = new GuiListArmorItem[4][3];
	@SuppressWarnings("unchecked")
	private List<GuiListGlOperation<?>>[][] armorItemGlLists = new ArrayList[4][3];
	private GuiListGlOperation<?>[] globalPreGlLists = new GuiListGlOperation[4];
	private GuiListGlOperation<?>[] globalPostGlLists = new GuiListGlOperation[4];
	private DataChiseledArmorPiece[] armorPieces = new DataChiseledArmorPiece[4];
	private GuiButtonTab[][] tabButtons = new GuiButtonTab[4][4];
	private GuiButtonTextured[][][] concealmentCheckBoxes = new GuiButtonTextured[4][3][2];
	private GuiButtonTab[] tabButtonsArmorSet = new GuiButtonTab[5];
	private GuiListGlOperation<?> emptyGlList;
	private GuiButtonSelectTextured buttonFullIlluminationOff, buttonFullIlluminationOn, buttonPlayerFollowCursor,
			buttonPlayerRotate, buttonScalePixel, buttonScaleMeter, buttonItemAdd, buttonItemDelete, buttonGlAdd,
			buttonGlDelete, buttonGlMoveUp, buttonGlMoveDown, buttonAddRotation, buttonAddTranslation, buttonAddScale;
	private GuiButtonSelect buttonGlItems, buttonGlPre, buttonGlPost, buttonScale;
	private GuiButtonHelp buttonHelp;
	private AABB boxPlayer, boxArmorItem, boxGlOperation, boxTitleItems, boxTitleGlOperations;
	private AABB[] boxesData = new AABB[4];
	private boolean playerBoxClicked;
	private int indexArmorSet, selectedTabIndex, selectedSubTabIndex, mouseInitialX, mouseInitialY;
	private float playerScale;
	private Vec3 playerRotation, playerTranslation, playerTranslationInitial;
	private ItemStack copiedArmorItem = ItemStack.EMPTY;
	private CompoundTag copiedArmorItemGlOperations = new CompoundTag();
	private CompoundTag copiedGlOperation;
	private boolean waitingForServerResponse;

	public GuiChiseledArmor(ContainerChiseledArmor container, Inventory playerInventory, Component title) {
		super(container, playerInventory, title);
		int index = BitToolSettingsHelper.getArmorSetTabIndex();
		indexArmorSet = setHasArmor(index) ? index
				: ChiseledArmorSlotsHandler.findNextArmorSetIndex(ChiseledArmorSlotsHandler.COUNT_SETS);
		imageWidth = 352;
		imageHeight = 230;
		selectedSubTabIndex = 1;
		index = BitToolSettingsHelper.getArmorTabIndex();
		selectedTabIndex = ItemStackHelper.isChiseledArmorStack(getArmorStack(index)) ? index : -1;
		resetRotationAndScale();
		playerTranslation = Vec3.ZERO;
		playerTranslationInitial = Vec3.ZERO;
	}

	// Accessor for sub-lists
	public int getGuiLeft() {
		return leftPos;
	}

	public int getGuiTop() {
		return topPos;
	}

	public Minecraft getMinecraft() {
		return minecraft;
	}

	private void resetRotationAndScale() {
		playerRotation = new Vec3(30, -45, 0);
		playerScale = 1F;
	}

	public void refreshListsAndSelectEntry(int selectedEntry, boolean isArmorItem, boolean scrollToEnd,
			int glListRemovalIndex) {
		GuiListChiseledArmor<?> list = isArmorItem ? getSelectedGuiListArmorItem() : getSelectedGuiListGlOperation();
		if (glListRemovalIndex >= 0 && glListRemovalIndex < getSelectedGuiListArmorItemGlOperations().size())
			getSelectedGuiListArmorItemGlOperations().remove(glListRemovalIndex);

		if (selectedEntry >= 0)
			list.selectListEntry(selectedEntry);

		if (isArmorItem && scrollToEnd) {
			List<GuiListGlOperation<?>> list2 = getSelectedGuiListArmorItemGlOperations();
			int index = getSelectedGuiListArmorItem().getSelectListEntryIndex();
			while (index >= list2.size()) {
				list2.add(createGuiListGlOperation(getSelectedGuiListArmorItem().armorPiece));
			}
		}
		refreshLists(true);
		if (scrollToEnd)
			list.setScrollAmount(Integer.MAX_VALUE);

		waitingForServerResponse = false;
	}

	private void refreshLists(boolean onlySelected) {
		for (int i = 0; i < armorItemLists.length; i++) {
			ItemStack stack = getArmorStack(i);
			if (ItemStackHelper.isChiseledArmorStack(stack))
				armorPieces[i].loadFromNBT(ItemStackHelper.getNBTOrNew(stack));

			for (int j = 0; j < armorItemLists[0].length; j++) {
				GuiListArmorItem armorItemList = armorItemLists[i][j];
				if (armorItemList == null)
					continue;

				armorItemList.refreshList();
				if (onlySelected && i != selectedTabIndex)
					continue;

				for (int k = 0; k < armorItemGlLists[i][j].size(); k++) {
					GuiListGlOperation<?> armorItemGlList = armorItemGlLists[i][j].get(k);
					if (armorItemGlList instanceof GuiListGlOperationItem)
						((GuiListGlOperationItem) armorItemGlList).refreshList(k);
					else
						armorItemGlList.refreshList();
				}
			}
			if (armorPieces[i] != null && (!onlySelected || i == selectedTabIndex)) {
				globalPreGlLists[i].refreshList();
				globalPostGlLists[i].refreshList();
			}
		}
	}

	@Override
	protected void init() {
		super.init();

		int left = leftPos + 223;
		int top = topPos + 130;
		boxPlayer = new AABB(left, top, -1, left + 85, top + 92, 1);
		left = leftPos + 91;
		top = topPos + 36;
		boxGlOperation = new AABB(left, top, -1, left + 212, top + 88, 1);
		left = leftPos + 37;
		top = topPos + 24;
		boxArmorItem = new AABB(left, top, -1, left + 41, top + 100, 1);
		left = leftPos + 39;
		top = topPos + 9;
		boxTitleItems = new AABB(left, top, -1, left + 33, top + 14, 1);
		left = leftPos + 92;
		boxTitleGlOperations = new AABB(left, top, -1, left + 77, top + 14, 1);
		left = leftPos + 126;
		top = topPos + 24;
		for (int i = 0; i < boxesData.length; i++) {
			int left2 = left + i * 45;
			int width = 10;
			if (i == 3) {
				left2 -= 8;
				width++;
			}
			boxesData[i] = new AABB(left2, top, -1, left2 + width, top + 11, 1);
		}

		glOperationHoverKeysHelpText = "\n\nKey presses manipulate GL operations as follows:\n"
				+ getPointMain("Control + C") + " copy\n" + getPointMain("Control + V") + " paste\n"
				+ getPointMain("Delete") + " delete\n" + getPointMain("Up Arrow") + " move up\n"
				+ getPointMain("Down Arrow") + " move down";
		glOperationHoverHelpText = "Operations, like this, cause the items of armor piece's moving parts to either rotate (by the given angle), "
				+ "translate, or scale in the given axes." + glOperationHoverKeysHelpText;

		// Create buttons using Button.builder or custom button classes
		initButtons();
		initTabs();
		updateButtons();
		refreshLists(false);
	}

	private void initButtons() {
		buttonGlItems = createButtonGl(100, 209, 11, "Items", "Performed for the selected item",
				"Each rendered item for each moving part of an armor piece can have a list of GL operations applied to it.\n\nIf this button is selected, "
						+ "and if the selected moving part of the selected armor piece (indicated by the tabs on the left of the GUI) have any items to render, "
						+ "then the area below will display the list of operations for the selected item in the area to the left.");
		buttonGlItems.setTextOffsetX(1);
		buttonGlItems.selected = true;
		buttonGlPre = createButtonGlobalGl(100, 239, 11, "Before");
		buttonGlPost = createButtonGlobalGl(100, 278, 11, "After");

		int x = 311;
		String prefix = "The player model will ";
		buttonFullIlluminationOff = createButtonToggled(x, 140, TEXTURE_ILLUMINATION_OFF, "Standard illumination",
				prefix + "render with its faces darkened based on rotation, as it does in-world.");
		buttonFullIlluminationOn = createButtonToggled(x, 154, TEXTURE_ILLUMINATION_ON, "Full illumination",
				prefix + "render without darkening any of its faces.");

		String suffix1 = " can be interacted with as follows:\n" + getPointMain("1")
				+ " Translated by right-clicking and dragging.\n" + getPointMain("2") + " Scaled by:\n"
				+ getPointSub("a") + " Scrolling the mouse wheel.\n" + getPointSub("b")
				+ " Right-clicking and dragging while holding shift.";
		String suffix2 = "\n\nAlter the player model's orientation by pressing the following keys:\n"
				+ getPointMain("C") + " centers it\n" + getPointMain("R") + " resets its translation/rotation/scale";
		buttonPlayerFollowCursor = createButtonToggled(x, 186, TEXTURE_PLAYER_FOLLOW_CURSOR, "Look at cursor",
				prefix + "bend and twist to look at the cursor. In this mode, the model cannot be rotated, but"
						+ suffix1 + suffix2);
		buttonPlayerRotate = createButtonToggled(x, 200, TEXTURE_PLAYER_ROTATE, "Left-click & drag to rotate",
				prefix + "only look forward. " + "In this mode, the model" + suffix1 + "\n" + getPointMain("3")
						+ " Rotated by left-clicking and dragging." + suffix2);

		prefix = "The x/y/z data of translation operations will display in";
		buttonScalePixel = createButtonToggled(x, 67, TEXTURE_SCALE_PIXEL, "Translation data in pixels",
				prefix + " 1/16 meters, i.e. pixels.\n\n" + getPointExample() + " 2 = 2/16 of a meter");
		buttonScaleMeter = createButtonToggled(x, 81, TEXTURE_SCALE_METER, "Translation data in meters",
				prefix + " meters.\n\n" + getPointExample() + " 2 = 2 meters");

		int y = 127;
		String text = " the item list of the selected moving part of the selected armor piece.";
		buttonItemAdd = createButtonListInteraction(46, y, TEXTURE_ADD, "",
				"Adds an empty slot to" + text + "\n\nIf the scale of the "
						+ "armor piece is not 1:1, a GL scale operation will be added to its GL operations list automatically.");
		buttonItemDelete = createButtonListInteraction(60, y, TEXTURE_DELETE, "Remove item",
				"Removes the selected slot from" + text);
		buttonGlAdd = createButtonListInteraction(107, y, TEXTURE_ADD, "",
				"Opens a selection screen, where the chosen GL operation is added to the list above, under the selected operation.");
		buttonGlDelete = createButtonListInteraction(121, y, TEXTURE_DELETE, "",
				"Removes the selected GL operation from the list above.");

		text = "Moves the selected GL operation @ in the list above. This is important, as changing the order of operations can have a significant effect."
				+ "\n\n" + getPointExample()
				+ " translating in the x or z axis can result in a translation is any absolute "
				+ "direction, if performed after rotating in the y axis.";
		buttonGlMoveUp = createButtonListInteraction(144, y, TEXTURE_MOVE_UP, "Move GL operation up",
				text.replace("@", "up"));
		buttonGlMoveDown = createButtonListInteraction(158, y, TEXTURE_MOVE_DOWN, "Move GL operation down",
				text.replace("@", "down"));
		buttonGlMoveUp.setRightOffsetX(0.5F, false);
		buttonGlMoveDown.setRightOffsetX(0.5F, true);

		y = 50;
		buttonAddRotation = createButtonAddGlOperation(109, y, TEXTURE_ROTATION, 0);
		buttonAddTranslation = createButtonAddGlOperation(170, y, TEXTURE_TRANSLATION, 1);
		buttonAddScale = createButtonAddGlOperation(231, y, TEXTURE_SCALE, 2);

		buttonHelp = new GuiButtonHelp(100, leftPos + imageWidth - 41, topPos + 5, "Show more explanatory hover text",
				"Exit help mode");
		buttonScale = new GuiButtonSelect(100, leftPos + 188, topPos + 127, 17, 12, "", "Armor piece scale", -5111553,
				-5111553);
		buttonScale.setTextOffsetX(1);
		buttonScale.setHoverHelpText(
				"This is the scale of the selected armor piece. Just as all newly imported blocks are scaled by this amount "
						+ "when collecting them in-world, all newly added slots to any of the selected armor pieces' moving parts are likewise scaled by this amount.");

		// Add all buttons to renderables
		addRenderableWidget(buttonGlItems);
		addRenderableWidget(buttonGlPre);
		addRenderableWidget(buttonGlPost);
		addRenderableWidget(buttonFullIlluminationOff);
		addRenderableWidget(buttonFullIlluminationOn);
		addRenderableWidget(buttonPlayerFollowCursor);
		addRenderableWidget(buttonPlayerRotate);
		addRenderableWidget(buttonScalePixel);
		addRenderableWidget(buttonScaleMeter);
		addRenderableWidget(buttonItemAdd);
		addRenderableWidget(buttonItemDelete);
		addRenderableWidget(buttonGlAdd);
		addRenderableWidget(buttonGlDelete);
		addRenderableWidget(buttonGlMoveUp);
		addRenderableWidget(buttonGlMoveDown);
		addRenderableWidget(buttonAddRotation);
		addRenderableWidget(buttonAddTranslation);
		addRenderableWidget(buttonAddScale);
		addRenderableWidget(buttonHelp);
		addRenderableWidget(buttonScale);

		emptyGlList = createGuiListGlOperation(null, GlOperationListType.ARMOR_ITEM);
	}

	private void initTabs() {
		for (int i = 0; i < armorPieces.length; i++) {
			ItemStack stack = getArmorStack(i);
			if (ItemStackHelper.isChiseledArmorStack(stack))
				armorPieces[i] = new DataChiseledArmorPiece(ItemStackHelper.getNBTOrNew(stack), ArmorType.values()[i]);

			ArmorType armorType = ArmorType.values()[i];
			ItemChiseledArmor armorItem = stack.getItem() instanceof ItemChiseledArmor
					? (ItemChiseledArmor) stack.getItem()
					: getArmorItem(armorType);
			GuiButtonTab tab = new GuiButtonTab(i * 4, leftPos, topPos + 23 + i * 25, 24, 25, armorType.getName(), true,
					new ItemStack(armorItem), 19, 230, 0, 512, TEXTURE_GUI);
			tab.setHoverHelpText("Armor Piece: " + armorType.getName()
					+ "\n\nEach of these 4 tabs represents a worn chiseled armor piece. "
					+ "If a tab is disabled, the corresponding armor slot is either empty or contains a different kind of armor.");
			DataChiseledArmorPiece armorPiece = armorPieces[i];
			tab.active = armorPiece != null;
			if (selectedTabIndex < 0 && tab.active)
				selectedTabIndex = i;

			if (i == selectedTabIndex)
				tab.selected = true;

			tabButtons[i][0] = tab;
			addRenderableWidget(tab);

			if (armorPiece == null)
				continue;

			ArmorMovingPart[] movingParts = armorItem.MOVING_PARTS;
			for (int j = 0; j < movingParts.length; j++) {
				GuiButtonTab tabSub = new GuiButtonTab(i * 4 + j + 1, leftPos, topPos + 147 + j * 25, 24, 25,
						movingParts[j].getName(), true, 19, 230, 0, 512, TEXTURE_GUI,
						movingParts[j].getIconModels(armorItem.getMaterial()));
				tabSub.setHoverHelpText("Moving Part: " + movingParts[j].getName()
						+ "\n\nEach of these tabs represents a moving part of the armor piece "
						+ "specified by the selected armor piece tab.");
				if (j + 1 == selectedSubTabIndex)
					tabSub.selected = true;

				tabButtons[i][j + 1] = tabSub;
				addRenderableWidget(tabSub);

				for (int k = 0; k < 2; k++) {
					ModelMovingPart part = movingParts[j].getModelMovingPart();
					String name, textOverlay;
					int offsetX;
					if (k == 0) {
						name = part.getName();
						textOverlay = "";
						offsetX = 0;
					} else {
						name = part.getOverlayName();
						textOverlay = " Overlay";
						offsetX = 14;
					}
					GuiButtonTextured checkBox = GuiButtonTextured.createCheckBox(
							1200 + j + concealmentCheckBoxes[0].length * k, leftPos + 29 + offsetX,
							topPos + 153 + j * 25, 12, 12, "Hide player model " + name);
					checkBox.setHoverHelpText("Model Moving Part" + textOverlay + ": " + name
							+ "\n\nPrevents the player model's corresponding moving part" + textOverlay.toLowerCase()
							+ " from rendering when the armor piece is worn in a vanity slot.");
					addRenderableWidget(concealmentCheckBoxes[i][j][k] = checkBox);
				}
			}
			globalPreGlLists[i] = createGuiListGlOperation(armorPiece, GlOperationListType.GLOBAL_PRE);
			globalPostGlLists[i] = createGuiListGlOperation(armorPiece, GlOperationListType.GLOBAL_POST);

			for (int j = 0; j < armorItemLists[0].length; j++) {
				if (tabButtons[i][j + 1] == null)
					continue;

				armorItemLists[i][j] = new GuiListArmorItem(this, height, topPos + 24, topPos + 124, 20, 38, 49,
						armorPiece, j);
				List<GuiListGlOperation<?>> armorItemGlList = new ArrayList<GuiListGlOperation<?>>();
				List<ArmorItem> armorItems = armorPiece.getArmorItemsForPart(j);
				for (int k = 0; k < armorItems.size(); k++)
					armorItemGlList.add(createGuiListGlOperation(armorPiece, GlOperationListType.ARMOR_ITEM, j, k));

				armorItemGlLists[i][j] = armorItemGlList;
			}
		}

		for (int i = 0; i < ChiseledArmorSlotsHandler.COUNT_SETS + 1; i++) {
			String hoverText = i == 0 ? "Main Armor Set" : "Vanity Armor Set " + i;
			GuiButtonTab tab = new GuiButtonTab(1100 + i, leftPos + imageWidth - 24, topPos + 23 + i * 25, 24, 25,
					hoverText, false, ItemStack.EMPTY, 183, 230, 3, 512, TEXTURE_GUI);
			tab.active = setHasArmor(i);
			tab.selected = i == indexArmorSet;
		if (i == 0) {
				tab.setMessage(Component.literal("M"));
				tab.setHoverHelpText(hoverText, " ", "The players standard set of armor.");
			} else {
				tab.setMessage(Component.literal("V" + i));
				tab.setHoverHelpText(hoverText, " ",
						"Armor worn in a vanity slot, which will render " + ChatFormatting.BLUE
								+ (i < 2 ? "in place of" : "in addition to") + ChatFormatting.WHITE
								+ " the main armor.");
			}
			tabButtonsArmorSet[i] = tab;
			addRenderableWidget(tab);
		}
	}

	private boolean setHasArmor(int indexSet) {
		for (ArmorType armorType : ArmorType.values()) {
			if (ItemStackHelper
					.isChiseledArmorStack(ItemStackHelper.getChiseledArmorStack(minecraft.player, armorType.ordinal(), indexSet)))
				return true;
		}
		return false;
	}

	private ItemChiseledArmor getArmorItem(ArmorType armorType) {
		switch (armorType) {
			case HELMET:
				return (ItemChiseledArmor) ItemsExtraBitManipulation.chiseledHelmetDiamond;
			case CHESTPLATE:
				return (ItemChiseledArmor) ItemsExtraBitManipulation.chiseledChestplateDiamond;
			case LEGGINGS:
				return (ItemChiseledArmor) ItemsExtraBitManipulation.chiseledLeggingsDiamond;
			case BOOTS:
				return (ItemChiseledArmor) ItemsExtraBitManipulation.chiseledBootsDiamond;
			default:
				return null;
		}
	}

	public static String getPointMain(String point) {
		return ChatFormatting.AQUA + point + ChatFormatting.RESET;
	}

	public static String getPointSub(String point) {
		return "    " + ChatFormatting.GREEN + point + ChatFormatting.RESET;
	}

	public static String getPointExample() {
		return ChatFormatting.YELLOW + "Ex:" + ChatFormatting.RESET;
	}

	public static String underlineText(String text) {
		return ChatFormatting.UNDERLINE + text + ChatFormatting.RESET;
	}

	private ArmorType getArmorSlot(int index) {
		return ArmorType.values()[index];
	}

	private ItemStack getArmorStack(int index) {
		return ItemStackHelper.getChiseledArmorStack(minecraft.player, getArmorSlot(index).ordinal(), indexArmorSet);
	}

	private GuiListGlOperation<?> createGuiListGlOperation(DataChiseledArmorPiece armorPiece) {
		return createGuiListGlOperation(armorPiece,
				buttonGlItems.selected ? GlOperationListType.ARMOR_ITEM
						: (buttonGlPre.selected ? GlOperationListType.GLOBAL_PRE : GlOperationListType.GLOBAL_POST),
				selectedSubTabIndex - 1, getSelectedGuiListArmorItem().getSelectListEntryIndex());
	}

	private GuiListGlOperation<?> createGuiListGlOperation(@Nullable DataChiseledArmorPiece armorPiece,
			GlOperationListType type) {
		return createGuiListGlOperation(armorPiece, type, 0, 0);
	}

	private GuiListGlOperation<?> createGuiListGlOperation(@Nullable DataChiseledArmorPiece armorPiece,
			GlOperationListType type, int partIndex, int armorItemIndex) {
		return type == GlOperationListType.ARMOR_ITEM
				? new GuiListGlOperationItem(this, height, topPos + 24, topPos + 124, 16, 91, 220, armorPiece,
						partIndex,
						armorItemIndex)
				: new GuiListGlOperationGlobal(this, height, topPos + 24, topPos + 124, 16, 91, 220, armorPiece,
						type == GlOperationListType.GLOBAL_PRE);
	}

	private GuiButtonSelectTextured createButtonAddGlOperation(int offsetX, int offsetY, ResourceLocation texture,
			int titleIndex) {
		GuiButtonSelectTextured button = createButtonToggled(offsetX, offsetY, 52, 48, GL_OPERATION_TITLES[titleIndex],
				glOperationHoverHelpText, -38400, -38400, texture);
		button.visible = false;
		return button;
	}

	private GuiButtonSelectTextured createButtonListInteraction(int offsetX, int offsetY, ResourceLocation texture,
			String hoverText, String hoverHelpText) {
		return createButtonToggled(offsetX, offsetY, 12, 12, hoverText, hoverHelpText, -16739073, -16739073, texture);
	}

	private GuiButtonSelectTextured createButtonToggled(int offsetX, int offsetY, ResourceLocation texture,
			String hoverText, String hoverHelpText) {
		return createButtonToggled(offsetX, offsetY, 12, 12, hoverText, hoverText + "\n\n" + hoverHelpText, -16726016,
				-8882056, texture);
	}

	private GuiButtonSelectTextured createButtonToggled(int offsetX, int offsetY, int width, int height,
			String hoverText, String hoverHelpText, int colorSelected, int colorDeselected, ResourceLocation texture) {
		GuiButtonSelectTextured button = new GuiButtonSelectTextured(100, leftPos + offsetX, topPos + offsetY, width,
				height, "", hoverText, colorSelected, colorDeselected, texture);
		button.setHoverHelpText(hoverHelpText);
		return button;
	}

	private GuiButtonSelect createButtonGlobalGl(int id, int offsetX, int offsetY, String text) {
		return createButtonGl(id, offsetX, offsetY, text,
				"Performed @ each item's GL operations".replace("@", text.toLowerCase()),
				"Before and after a given item's list of GL operations are performed, a global list of operations are performed. For each moving part "
						+ "of an armor piece, rendering occurs as follows:\n" + getPointMain("1")
						+ " Perform global pre-operations.\n" + getPointMain("2") + " For each item:\n"
						+ getPointSub("a") + " Perform the item's operations.\n" + getPointSub("b")
						+ " Perform global post-operations.\n" + getPointSub("c")
						+ " Render the item.\n\nIf this button is selected, the list of global "
						+ text.replace("Before", "pre").replace("After", "post")
						+ "-operations will be displayed in the area below.");
	}

	private GuiButtonSelect createButtonGl(int id, int offsetX, int offsetY, String text, String hoverText,
			String hoverHelpText) {
		GuiButtonSelect button = new GuiButtonSelect(id, leftPos + offsetX, topPos + offsetY,
				font.width(text) + 3, 12, text, hoverText, -16726016, 0);
		button.setHoverHelpText(hoverHelpText);
		return button;
	}

	private GuiListArmorItem getSelectedGuiListArmorItem() {
		return armorItemLists[selectedTabIndex][selectedSubTabIndex - 1];
	}

	private GuiListGlOperation<?> getSelectedGuiListGlOperation() {
		if (!buttonGlItems.selected)
			return buttonGlPre.selected ? globalPreGlLists[selectedTabIndex] : globalPostGlLists[selectedTabIndex];

		List<GuiListGlOperation<?>> list = getSelectedGuiListArmorItemGlOperations();
		int index = getSelectedGuiListArmorItem().getSelectListEntryIndex();
		return index < list.size() ? list.get(index) : emptyGlList;
	}

	private List<GuiListGlOperation<?>> getSelectedGuiListArmorItemGlOperations() {
		return armorItemGlLists[selectedTabIndex][selectedSubTabIndex - 1];
	}

	public boolean scalePixel() {
		return buttonScalePixel.selected;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (!playerBoxClicked && !buttonAddRotation.visible) {
			getSelectedGuiListArmorItem().mouseScrolled(mouseX, mouseY, scrollX, scrollY);
			getSelectedGuiListGlOperation().mouseScrolled(mouseX, mouseY, scrollX, scrollY);
		}
		// Handle player model zoom
		if (GuiHelper.isCursorInsideBox(boxPlayer, (int) mouseX, (int) mouseY)) {
			playerScale = (float) Math.max(5.0F, Math.min(40.25F, playerScale + scrollY * 0.5F));
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
		if (playerBoxClicked) {
			float deltaX = mouseInitialX - (float) mouseX;
			float deltaY = mouseInitialY - (float) mouseY;
			if (button == 0) {
				mouseInitialX = (int) mouseX;
				mouseInitialY = (int) mouseY;
			}
			// Handle player model rotation/translation
			if (button == 0 && buttonPlayerRotate.selected) {
				playerRotation = new Vec3(playerRotation.x - deltaY, playerRotation.y + deltaX, playerRotation.z);
			} else if (button == 1) {
				playerTranslation = new Vec3(playerTranslation.x - deltaX, playerTranslation.y - deltaY,
						playerTranslation.z);
			}
		}
		return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (!buttonAddRotation.visible) {
			getSelectedGuiListArmorItem().mouseClicked(mouseX, mouseY, button);
			getSelectedGuiListGlOperation().mouseClicked(mouseX, mouseY, button);
		} else {
			if (!buttonGlAdd.isHoveredOrFocused()
					&& (!GuiHelper.isCursorInsideBox(boxGlOperation, (int) mouseX, (int) mouseY)
							|| buttonAddRotation.isHoveredOrFocused() || buttonAddTranslation.isHoveredOrFocused()
							|| buttonAddScale.isHoveredOrFocused())) {
				hideAddGlButtons();
			}
		}
		playerBoxClicked = GuiHelper.isCursorInsideBox(boxPlayer, (int) mouseX, (int) mouseY);
		mouseInitialX = (int) mouseX;
		mouseInitialY = (int) mouseY;
		playerTranslationInitial = new Vec3(playerTranslation.x, playerTranslation.y, 0);

		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (!buttonAddRotation.visible) {
			getSelectedGuiListArmorItem().mouseReleased(mouseX, mouseY, button);
			getSelectedGuiListGlOperation().mouseReleased(mouseX, mouseY, button);
		}
		mouseInitialX = 0;
		mouseInitialY = 0;
		playerBoxClicked = false;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public void containerTick() {
		super.containerTick();
		getSelectedGuiListGlOperation().tick();
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
		renderBackground(graphics, mouseX, mouseY, partialTicks);
		super.render(graphics, mouseX, mouseY, partialTicks);

		if (playerBoxClicked || buttonAddRotation.visible) {
			if (buttonAddRotation.visible && buttonHelp.selected && (buttonAddRotation.isHoveredOrFocused()
					|| buttonAddTranslation.isHoveredOrFocused() || buttonAddScale.isHoveredOrFocused())) {
				List<Component> tooltipComponents = buttonAddRotation.getHoverText().stream()
						.map(Component::literal)
						.collect(java.util.stream.Collectors.toList());
				graphics.renderComponentTooltip(font, tooltipComponents, mouseX, mouseY);
			}

			return;
		}
		renderTooltip(graphics, mouseX, mouseY);

		// Render button tooltips
		GuiHelper.drawHoveringTextForButtons(graphics, this, font, mouseX, mouseY);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(font, "Items", 43, 13, 4210752, false);
		graphics.drawString(font, "GL Operations", 96, 13, 4210752, false);

		GuiListArmorItem armorItemsList = getSelectedGuiListArmorItem();
		GuiListGlOperation<?> glOperationsList = getSelectedGuiListGlOperation();
		glOperationsList.setDrawEntries(!buttonAddRotation.visible);

		PoseStack poseStack = graphics.pose();
		poseStack.pushPose();
		poseStack.translate(-leftPos, -topPos, 0);
		armorItemsList.render(graphics, mouseX, mouseY, 0);
		glOperationsList.render(graphics, mouseX, mouseY, 0);
		poseStack.popPose();

		if (buttonAddRotation.visible) {
			int y = 103;
			graphics.drawString(font, GL_OPERATION_TITLES[2], 244, y, 4210752, false);
			poseStack.pushPose();
			poseStack.translate(-0.5, 0, 0);
			graphics.drawString(font, GL_OPERATION_TITLES[0], 116, y, 4210752, false);
			graphics.drawString(font, GL_OPERATION_TITLES[1], 168, y, 4210752, false);
			poseStack.popPose();
		}

		poseStack.pushPose();
		poseStack.translate(-leftPos, -topPos, 0);
		for (int i = 0; i < tabButtons.length; i++) {
			for (int j = 0; j < tabButtons[0].length; j++) {
				GuiButtonTab tab = tabButtons[i][j];
				if (tab != null && tab.visible)
					tab.renderIconStack(graphics);
			}
		}
		poseStack.popPose();
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTicks, int mouseX, int mouseY) {
		RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
		int i = (width - imageWidth) / 2;
		int j = (height - imageHeight) / 2;
		graphics.blit(TEXTURE_GUI, i + 24, j, 0, 0, imageWidth, imageHeight, 512, 512);

		// Render player in box
		PoseStack poseStack = graphics.pose();
		poseStack.pushPose();
		int x = i + 266;
		int y = j + 216;
		poseStack.translate(x, y, 0);
		poseStack.scale(playerScale, playerScale, playerScale);
		poseStack.translate(playerTranslation.x * (1 / playerScale),
				(float) (playerTranslation.y + 3) * (1 / playerScale), 150);

		if (!buttonPlayerFollowCursor.selected) {
			poseStack.translate(0, -PLAYER_HEIGHT_HALF, 0);
			poseStack.mulPose(new Quaternionf().rotationXYZ((float) Math.toRadians(-playerRotation.x), 0, 0));
			poseStack.mulPose(new Quaternionf().rotationXYZ(0, (float) Math.toRadians(playerRotation.y), 0));
			poseStack.translate(0, PLAYER_HEIGHT_HALF, 0);
		}

		float lookX = 0;
		float lookY = 0;
		if (buttonPlayerFollowCursor.selected) {
			lookX = x - mouseX + (float) playerTranslation.x;
			lookY = y - mouseY + (float) playerTranslation.y - PLAYER_HEIGHT_EYES * playerScale + 3;
		}
		renderEntityOnScreen(graphics, 40, lookX, lookY, minecraft.player);
		poseStack.popPose();

		if (buttonHelp.selected) {
			graphics.fill((int) boxTitleItems.minX, (int) boxTitleItems.minY, (int) boxTitleItems.maxX,
					(int) boxTitleItems.maxY, HELP_TEXT_BACKGROUNG_COLOR);
			graphics.fill((int) boxTitleGlOperations.minX, (int) boxTitleGlOperations.minY,
					(int) boxTitleGlOperations.maxX, (int) boxTitleGlOperations.maxY, HELP_TEXT_BACKGROUNG_COLOR);
			for (AABB box : boxesData)
				graphics.fill((int) box.minX, (int) box.minY, (int) box.maxX, (int) box.maxY,
						HELP_TEXT_BACKGROUNG_COLOR);
		}
	}

	private void renderEntityOnScreen(GuiGraphics graphics, int scale, float lookX, float lookY, LivingEntity entity) {
		InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, leftPos + 223, topPos + 130, leftPos + 308,
				topPos + 222, scale, 0.0625F, (int) lookX, (int) lookY, entity);
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		boolean cDown = InputConstants.isKeyDown(minecraft.getWindow().getWindow(), InputConstants.KEY_C);
		if (buttonAddRotation.visible) {
			if (keyCode == InputConstants.KEY_ESCAPE
					|| minecraft.options.keyInventory.matches(keyCode, scanCode))
				hideAddGlButtons();
		} else if (!hasControlDown() && (cDown || InputConstants.isKeyDown(minecraft.getWindow().getWindow(),
				InputConstants.KEY_R))) {
			if (!cDown)
				resetRotationAndScale();

			playerTranslation = new Vec3(0, -PLAYER_HEIGHT_HALF + PLAYER_HEIGHT_HALF * playerScale, 0);
		} else {
			getSelectedGuiListGlOperation().keyTyped(keyCode, scanCode);
			return super.keyPressed(keyCode, scanCode, modifiers);
		}
		return true;
	}

	private boolean hideAddGlButtons() {
		return buttonAddRotation.visible = buttonAddTranslation.visible = buttonAddScale.visible = false;
	}

	@Override
	protected void slotClicked(Slot slot, int slotId, int mouseButton, ClickType type) {
		if (type != ClickType.PICKUP_ALL)
			super.slotClicked(slot, slotId, mouseButton, type);
	}

	public void modifyArmorItemListData(int selectedArmorItem, ItemStack stack) {
		// Send network packet to modify armor item
		// ExtraBitManipulation.sendToServer(new ChangeArmorItemListPayload(...));
	}

	public void setGlOperationListData(int selectedGlOperation, boolean refreshLists) {
		setGlOperationListData(getSelectedGuiListGlOperation().getGlOperations(), selectedGlOperation, refreshLists);
		waitingForServerResponse = false;
	}

	private void setGlOperationListData(List<GlOperation> glOperations, int selectedGlOperation, boolean refreshLists) {
		String key = buttonGlItems.selected ? NBTKeys.ARMOR_GL_OPERATIONS
				: (buttonGlPre.selected ? NBTKeys.ARMOR_GL_OPERATIONS_PRE : NBTKeys.ARMOR_GL_OPERATIONS_POST);
		CompoundTag nbt = new CompoundTag();
		GlOperation.saveListToNBT(nbt, key, glOperations);
		// ExtraBitManipulation.sendToServer(new ChangeGlOperationListPayload(...));
		waitingForServerResponse = true;
	}

	private void updateButtons() {
		for (int i = 0; i < tabButtons.length; i++) {
			tabButtons[i][0].selected = i == selectedTabIndex;
			CompoundTag nbt = ItemStackHelper.getNBTOrNew(getArmorStack(i));
			if (i == selectedTabIndex) {
				int subTab = BitToolSettingsHelper
						.getArmorMovingPart(nbt, (ItemChiseledArmor) getArmorStack(i).getItem()).getPartIndex();
				selectedSubTabIndex = subTab + 1;
			}
			for (int j = 1; j < tabButtons[i].length; j++) {
				GuiButtonTab tab = tabButtons[i][j];
				if (tab != null) {
					tabButtons[i][j].selected = j == selectedSubTabIndex;
					tabButtons[i][j].visible = i == selectedTabIndex;
				}
			}
			for (int j = 0; j < concealmentCheckBoxes[i].length; j++) {
				GuiButtonTextured[] checkBoxes = concealmentCheckBoxes[i][j];
				if (checkBoxes == null)
					continue;

				for (int k = 0; k < checkBoxes.length; k++) {
					GuiButtonTextured checkBox = checkBoxes[k];
					if (checkBox == null)
						continue;

					checkBox.visible = i == selectedTabIndex;
					if (i == selectedTabIndex) {
						ModelPartConcealer modelPartConcealer = ModelPartConcealer.loadFromNBT(nbt);
						checkBox.selected = modelPartConcealer != null
								&& modelPartConcealer.contains(getModelMovingPart(j), k == 1);
					}
				}
			}
		}
		BitToolSettingsHelper.setArmorTabIndex(selectedTabIndex);
		BitToolSettingsHelper.setArmorSetTabIndex(indexArmorSet);
		boolean preSelected = BitToolSettingsHelper.getArmorPixelTranslation();
		buttonScalePixel.selected = preSelected;
		buttonScaleMeter.selected = !preSelected;
		boolean followCursor = BitToolSettingsHelper.getArmorLookAtCursor();
		buttonPlayerFollowCursor.selected = followCursor;
		buttonPlayerRotate.selected = !followCursor;
		boolean on = BitToolSettingsHelper.getArmorFullIllumination();
		buttonFullIlluminationOn.selected = on;
		buttonFullIlluminationOff.selected = !on;
		String suffix = (buttonGlItems.selected ? "the selected item"
				: "the global " + (buttonGlPre.selected ? "pre" : "post") + "-operations list");
		buttonGlAdd.setHoverText("Add Gl operation to " + suffix);
		buttonGlDelete.setHoverText("Remove GL operation from " + suffix);
		buttonScale.setMessage(Component.literal(ItemChiseledArmor.SCALE_TITLES[getArmorScale()]));
		String text = "Add item";
		String scaleText = buttonScale.getMessage().getString();
		if (!scaleText.equals("1:1"))
			text += " at " + scaleText + " scale";

		buttonItemAdd.setHoverText(text);
	}

	private int getArmorScale() {
		return BitToolSettingsHelper.getArmorScale(getArmorStack(selectedTabIndex).getTag());
	}

	private ModelMovingPart getModelMovingPart(int subTabIndex) {
		return getArmorItem(ArmorType.values()[selectedTabIndex]).MOVING_PARTS[subTabIndex].getModelMovingPart();
	}

	private static enum GlOperationListType {
		ARMOR_ITEM, GLOBAL_PRE, GLOBAL_POST;
	}
}