package com.phylogeny.extrabitmanipulation.client.gui.armor;

import com.mojang.blaze3d.platform.InputConstants;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.ArmorItem;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.GlOperation;
import com.phylogeny.extrabitmanipulation.armor.GlOperation.GlOperationType;
import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonBase;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonHelp;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonSelect;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonSelectTextured;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonTab;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonTextured;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerInventory;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorMovingPart;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ModelMovingPart;
import com.phylogeny.extrabitmanipulation.packet.PacketChangeArmorItemList;
import com.phylogeny.extrabitmanipulation.packet.PacketChangeArmorItemList.ListOperation;
import com.phylogeny.extrabitmanipulation.packet.PacketChangeGlOperationList;
import com.phylogeny.extrabitmanipulation.packet.PacketCursorStack;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenChiseledArmorGui;
import com.phylogeny.extrabitmanipulation.packet.PacketSetModelPartConcealed;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class GuiChiseledArmor extends AbstractContainerScreen<ContainerPlayerInventory>
{
	public static final Identifier TEXTURE_GUI =
			ExtraBitManipulation.id("textures/guis/chiseled_armor.png");
	public static final int HELP_TEXT_BACKGROUNG_COLOR = 0x65008800;
	private static final Identifier TEXTURE_ROTATION =
			ExtraBitManipulation.id("textures/guis/rotation_large.png");
	private static final Identifier TEXTURE_TRANSLATION =
			ExtraBitManipulation.id("textures/guis/translation_large.png");
	private static final Identifier TEXTURE_SCALE =
			ExtraBitManipulation.id("textures/guis/scale_large.png");
	private static final Identifier TEXTURE_ILLUMINATION_OFF =
			ExtraBitManipulation.id("textures/guis/full_illumination_off.png");
	private static final Identifier TEXTURE_ILLUMINATION_ON =
			ExtraBitManipulation.id("textures/guis/full_illumination_on.png");
	private static final Identifier TEXTURE_PLAYER_FOLLOW_CURSOR =
			ExtraBitManipulation.id("textures/guis/player_follow_cursor.png");
	private static final Identifier TEXTURE_PLAYER_ROTATE =
			ExtraBitManipulation.id("textures/guis/player_rotate.png");
	private static final Identifier TEXTURE_SCALE_PIXEL =
			ExtraBitManipulation.id("textures/guis/scale_pixel.png");
	private static final Identifier TEXTURE_SCALE_METER =
			ExtraBitManipulation.id("textures/guis/scale_meter.png");
	private static final Identifier TEXTURE_ADD =
			ExtraBitManipulation.id("textures/guis/add.png");
	private static final Identifier TEXTURE_DELETE =
			ExtraBitManipulation.id("textures/guis/delete.png");
	private static final Identifier TEXTURE_MOVE_UP =
			ExtraBitManipulation.id("textures/guis/move_up.png");
	private static final Identifier TEXTURE_MOVE_DOWN =
			ExtraBitManipulation.id("textures/guis/move_down.png");
	private static final String[] GL_OPERATION_TITLES = {"Rotation", "Translation", "Scale"};
	private static final String[] GL_OPERATION_DATA_TITLES =
			{"X component", "Y component", "Z component", "Angle"};
	private static final float PLAYER_HEIGHT_EYES = 64.5F;
	private static final int FULL_BRIGHT = 0x00F000F0;

	private final GuiListArmorItem[][] armorItemLists = new GuiListArmorItem[4][3];
	@SuppressWarnings("unchecked")
	private final List<GuiListGlOperation<?>>[][] armorItemGlLists = new ArrayList[4][3];
	private final GuiListGlOperation<?>[] globalPreGlLists = new GuiListGlOperation<?>[4];
	private final GuiListGlOperation<?>[] globalPostGlLists = new GuiListGlOperation<?>[4];
	private final DataChiseledArmorPiece[] armorPieces = new DataChiseledArmorPiece[4];
	private final GuiButtonTab[][] tabButtons = new GuiButtonTab[4][4];
	private final GuiButtonTextured[][][] concealmentCheckBoxes = new GuiButtonTextured[4][3][2];
	private final GuiButtonTab[] tabButtonsArmorSet = new GuiButtonTab[5];
	private final List<GuiButtonBase> customButtons = new ArrayList<>();

	private GuiListGlOperation<?> emptyGlList;
	private GuiButtonSelectTextured buttonFullIlluminationOff;
	private GuiButtonSelectTextured buttonFullIlluminationOn;
	private GuiButtonSelectTextured buttonPlayerFollowCursor;
	private GuiButtonSelectTextured buttonPlayerRotate;
	private GuiButtonSelectTextured buttonScalePixel;
	private GuiButtonSelectTextured buttonScaleMeter;
	private GuiButtonSelectTextured buttonItemAdd;
	private GuiButtonSelectTextured buttonItemDelete;
	private GuiButtonSelectTextured buttonGlAdd;
	private GuiButtonSelectTextured buttonGlDelete;
	private GuiButtonSelectTextured buttonGlMoveUp;
	private GuiButtonSelectTextured buttonGlMoveDown;
	private GuiButtonSelectTextured buttonAddRotation;
	private GuiButtonSelectTextured buttonAddTranslation;
	private GuiButtonSelectTextured buttonAddScale;
	private GuiButtonSelect buttonGlItems;
	private GuiButtonSelect buttonGlPre;
	private GuiButtonSelect buttonGlPost;
	private GuiButtonSelect buttonScale;
	private GuiButtonHelp buttonHelp;
	private AABB boxPlayer;
	private AABB boxArmorItem;
	private AABB boxGlOperation;
	private AABB boxTitleItems;
	private AABB boxTitleGlOperations;
	private final AABB[] boxesData = new AABB[4];
	private String glOperationHoverHelpText;
	private String glOperationHoverKeysHelpText;

	private int indexArmorSet;
	private int selectedTabIndex;
	private int selectedSubTabIndex = 1;
	private int lastMouseX;
	private int lastMouseY;
	private float playerScale = 1.0F;
	private Vec3 playerRotation = new Vec3(30, -45, 0);
	private Vec3 playerTranslation = Vec3.ZERO;
	private Vec3 dragStartTranslation = Vec3.ZERO;
	private double dragStartX;
	private double dragStartY;
	private boolean playerDragging;
	private int playerDragButton;
	private ItemStack copiedArmorItem = ItemStack.EMPTY;
	private CompoundTag copiedArmorItemGlOperations = new CompoundTag();
	private CompoundTag copiedGlOperation;
	private boolean waitingForServerResponse;

	public GuiChiseledArmor(ContainerPlayerInventory menu, Inventory inventory, Component title)
	{
		super(menu, inventory, title, 352, 230);
		int configuredSet = BitToolSettingsHelper.getArmorSetTabIndex();
		indexArmorSet = setHasArmor(configuredSet) ? configuredSet
				: ChiseledArmorSlotsHandler.findNextArmorSetIndex(ChiseledArmorSlotsHandler.COUNT_SETS);
		int configuredPiece = Mth.clamp(BitToolSettingsHelper.getArmorTabIndex(), 0, armorPieces.length - 1);
		selectedTabIndex = ItemStackHelper.isChiseledArmorStack(getArmorStack(configuredPiece))
				? configuredPiece : -1;
	}

	public int getGuiLeft()
	{
		return leftPos;
	}

	@Override
	protected void init()
	{
		boolean helpMode = buttonHelp != null && buttonHelp.selected;
		super.init();
		clearGuiState();
		initializeBoxes();
		initializeHelpText();
		initButtons();
		initTabs();
		updateButtons();
		refreshLists(false);
		if (helpMode)
			buttonHelp.onPress(new KeyEvent(InputConstants.KEY_RETURN, 0, 0));
	}

	private void clearGuiState()
	{
		customButtons.clear();
		Arrays.fill(armorPieces, null);
		Arrays.fill(globalPreGlLists, null);
		Arrays.fill(globalPostGlLists, null);
		Arrays.fill(tabButtonsArmorSet, null);
		for (int index = 0; index < armorItemLists.length; index++)
		{
			Arrays.fill(armorItemLists[index], null);
			Arrays.fill(armorItemGlLists[index], null);
			Arrays.fill(tabButtons[index], null);
			for (GuiButtonTextured[] checkBoxes : concealmentCheckBoxes[index])
				Arrays.fill(checkBoxes, null);
		}
	}

	private void initializeBoxes()
	{
		boxPlayer = new AABB(leftPos + 223, topPos + 130, -1, leftPos + 308, topPos + 222, 1);
		boxGlOperation = new AABB(leftPos + 91, topPos + 36, -1, leftPos + 303, topPos + 124, 1);
		boxArmorItem = new AABB(leftPos + 37, topPos + 24, -1, leftPos + 78, topPos + 124, 1);
		boxTitleItems = new AABB(leftPos + 39, topPos + 9, -1, leftPos + 72, topPos + 23, 1);
		boxTitleGlOperations = new AABB(leftPos + 92, topPos + 9, -1, leftPos + 169, topPos + 23, 1);
		for (int index = 0; index < boxesData.length; index++)
		{
			int left = leftPos + 126 + index * 45 - (index == 3 ? 8 : 0);
			boxesData[index] = new AABB(left, topPos + 24, -1, left + (index == 3 ? 11 : 10),
					topPos + 35, 1);
		}
	}

	private void initializeHelpText()
	{
		glOperationHoverKeysHelpText = "\n\nKey presses manipulate GL operations as follows:\n"
				+ getPointMain("Control + C") + " copy\n" + getPointMain("Control + V") + " paste\n"
				+ getPointMain("Delete") + " delete\n" + getPointMain("Up Arrow") + " move up\n"
				+ getPointMain("Down Arrow") + " move down";
		glOperationHoverHelpText =
				"Operations cause the items of armor piece moving parts to rotate, translate, or scale."
						+ glOperationHoverKeysHelpText;
	}

	private void initButtons()
	{
		buttonGlItems = addActionButton(createButtonGl(100, 209, 11, "Items",
				"Performed for the selected item",
				"Each rendered item for each moving part can have a list of GL operations. "
						+ "This selection displays the operations for the selected item."));
		buttonGlItems.setTextOffsetX(1);
		buttonGlItems.selected = true;
		buttonGlPre = addActionButton(createButtonGlobalGl(100, 239, 11, "Before"));
		buttonGlPost = addActionButton(createButtonGlobalGl(100, 278, 11, "After"));

		int x = 311;
		String prefix = "The player model will ";
		buttonFullIlluminationOff = addActionButton(createButtonToggled(x, 140,
				TEXTURE_ILLUMINATION_OFF, "Standard illumination",
				prefix + "render with its faces darkened based on rotation, as it does in-world."));
		buttonFullIlluminationOn = addActionButton(createButtonToggled(x, 154,
				TEXTURE_ILLUMINATION_ON, "Full illumination",
				prefix + "render without darkening any of its faces."));
		String suffix1 = " can be translated by right-dragging and scaled with the wheel or "
				+ "shift/control + left-drag.";
		String suffix2 = "\n\nPress C to center it and R to reset translation, rotation, and scale.";
		buttonPlayerFollowCursor = addActionButton(createButtonToggled(x, 186,
				TEXTURE_PLAYER_FOLLOW_CURSOR, "Look at cursor",
				prefix + "bend and twist to look at the cursor. The model" + suffix1 + suffix2));
		buttonPlayerRotate = addActionButton(createButtonToggled(x, 200,
				TEXTURE_PLAYER_ROTATE, "Left-click & drag to rotate",
				prefix + "look forward. The model" + suffix1
						+ " It can also be rotated by left-dragging." + suffix2));
		prefix = "The x/y/z data of translation operations will display in";
		buttonScalePixel = addActionButton(createButtonToggled(x, 67, TEXTURE_SCALE_PIXEL,
				"Translation data in pixels",
				prefix + " 1/16 meters, i.e. pixels.\n\n" + getPointExample() + " 2 = 2/16 meter"));
		buttonScaleMeter = addActionButton(createButtonToggled(x, 81, TEXTURE_SCALE_METER,
				"Translation data in meters",
				prefix + " meters.\n\n" + getPointExample() + " 2 = 2 meters"));

		int y = 127;
		String itemListText = " the item list of the selected moving part of the selected armor piece.";
		buttonItemAdd = addActionButton(createButtonListInteraction(46, y, TEXTURE_ADD, "",
				"Adds an empty slot to" + itemListText
						+ " A non-1:1 armor scale adds a matching scale operation automatically."));
		buttonItemDelete = addActionButton(createButtonListInteraction(60, y, TEXTURE_DELETE,
				"Remove item", "Removes the selected slot from" + itemListText));
		buttonGlAdd = addActionButton(createButtonListInteraction(107, y, TEXTURE_ADD, "",
				"Opens a selection where the chosen operation is inserted below the selected operation."));
		buttonGlDelete = addActionButton(createButtonListInteraction(121, y, TEXTURE_DELETE, "",
				"Removes the selected GL operation."));
		String moveText = "Moves the selected operation @. Operation order changes the final transform.";
		buttonGlMoveUp = addActionButton(createButtonListInteraction(144, y, TEXTURE_MOVE_UP,
				"Move GL operation up", moveText.replace("@", "up")));
		buttonGlMoveDown = addActionButton(createButtonListInteraction(158, y, TEXTURE_MOVE_DOWN,
				"Move GL operation down", moveText.replace("@", "down")));
		buttonGlMoveUp.setRightOffsetX(0.5F, false);
		buttonGlMoveDown.setRightOffsetX(0.5F, true);

		buttonAddRotation = addActionButton(createButtonAddGlOperation(109, 50, TEXTURE_ROTATION, 0));
		buttonAddTranslation = addActionButton(createButtonAddGlOperation(170, 50, TEXTURE_TRANSLATION, 1));
		buttonAddScale = addActionButton(createButtonAddGlOperation(231, 50, TEXTURE_SCALE, 2));
		buttonHelp = addCustomButton(new GuiButtonHelp(100, customButtons,
				leftPos + imageWidth - 41, topPos + 5,
				"Show more explanatory hover text", "Exit help mode"));
		buttonScale = addActionButton(new GuiButtonSelect(100, leftPos + 188, topPos + 127,
				17, 12, "", "Armor piece scale", 0xFFB200FF, 0xFFB200FF));
		buttonScale.setTextOffsetX(1);
		buttonScale.setHoverHelpText("The selected armor piece scale is used for newly collected blocks "
				+ "and newly added item slots.");
		emptyGlList = createGuiListGlOperation(null, GlOperationListType.ARMOR_ITEM);
	}

	private void initTabs()
	{
		for (int armorIndex = 0; armorIndex < armorPieces.length; armorIndex++)
		{
			ItemStack stack = getArmorStack(armorIndex);
			if (ItemStackHelper.isChiseledArmorStack(stack))
				armorPieces[armorIndex] = new DataChiseledArmorPiece(
						ItemStackHelper.getNBTOrNew(stack), ArmorType.values()[armorIndex]);

			ArmorType armorType = ArmorType.values()[armorIndex];
			ItemChiseledArmor armorItem = stack.getItem() instanceof ItemChiseledArmor item
					? item : getArmorItem(armorType);
			GuiButtonTab armorTab = addActionButton(new GuiButtonTab(armorIndex * 4,
					leftPos, topPos + 23 + armorIndex * 25, 24, 25,
					armorType.getName(), true, new ItemStack(armorItem),
					19, 230, 0, 512, TEXTURE_GUI));
			armorTab.setHoverHelpText("Armor Piece: " + armorType.getName()
					+ "\n\nEach tab represents a worn chiseled armor piece. Disabled tabs do not contain one.");
			armorTab.active = armorPieces[armorIndex] != null;
			if (selectedTabIndex < 0 && armorTab.active)
				selectedTabIndex = armorIndex;
			armorTab.selected = armorIndex == selectedTabIndex;
			tabButtons[armorIndex][0] = armorTab;
			if (!armorTab.active)
				continue;

			ArmorMovingPart[] movingParts = armorItem.MOVING_PARTS;
			for (int partIndex = 0; partIndex < movingParts.length; partIndex++)
			{
				ArmorMovingPart movingPart = movingParts[partIndex];
				GuiButtonTab partTab = addActionButton(new GuiButtonTab(
						armorIndex * 4 + partIndex + 1, leftPos,
						topPos + 147 + partIndex * 25, 24, 25,
						movingPart.getName(), true, 19, 230, 0, 512, TEXTURE_GUI));
				partTab.setMessage(Component.literal(abbreviation(movingPart.getName())));
				partTab.setHoverHelpText("Moving Part: " + movingPart.getName()
						+ "\n\nThis tab selects a moving part of the selected armor piece.");
				partTab.selected = partIndex + 1 == selectedSubTabIndex;
				tabButtons[armorIndex][partIndex + 1] = partTab;

				ModelMovingPart modelPart = movingPart.getModelMovingPart();
				for (int overlayIndex = 0; overlayIndex < 2; overlayIndex++)
				{
					boolean overlay = overlayIndex == 1;
					String name = overlay ? modelPart.getOverlayName() : modelPart.getName();
					GuiButtonTextured checkBox = GuiButtonTextured.createCheckBox(
							1200 + partIndex + concealmentCheckBoxes[0].length * overlayIndex,
							leftPos + 29 + (overlay ? 14 : 0),
							topPos + 153 + partIndex * 25, 12, 12,
							"Hide player model " + name);
					checkBox.setHoverHelpText("Model Moving Part" + (overlay ? " Overlay" : "")
							+ ": " + name + "\n\nPrevents this player-model part from rendering "
							+ "when the armor is worn in a vanity slot.");
					concealmentCheckBoxes[armorIndex][partIndex][overlayIndex] =
							addActionButton(checkBox);
				}
			}

			DataChiseledArmorPiece piece = armorPieces[armorIndex];
			globalPreGlLists[armorIndex] =
					createGuiListGlOperation(piece, GlOperationListType.GLOBAL_PRE);
			globalPostGlLists[armorIndex] =
					createGuiListGlOperation(piece, GlOperationListType.GLOBAL_POST);
			for (int partIndex = 0; partIndex < armorItemLists[armorIndex].length; partIndex++)
			{
				if (tabButtons[armorIndex][partIndex + 1] == null)
					continue;
				armorItemLists[armorIndex][partIndex] = new GuiListArmorItem(this, height,
						topPos + 24, topPos + 124, 20, 38, 49, piece, partIndex);
				List<GuiListGlOperation<?>> operationLists = new ArrayList<>();
				for (int itemIndex = 0; itemIndex < piece.getArmorItemsForPart(partIndex).size(); itemIndex++)
					operationLists.add(createGuiListGlOperation(piece, GlOperationListType.ARMOR_ITEM,
							partIndex, itemIndex));
				armorItemGlLists[armorIndex][partIndex] = operationLists;
			}
		}

		for (int setIndex = 0; setIndex < ChiseledArmorSlotsHandler.COUNT_SETS + 1; setIndex++)
		{
			String hoverText = setIndex == 0 ? "Main Armor Set" : "Vanity Armor Set " + setIndex;
			GuiButtonTab tab = addActionButton(new GuiButtonTab(1100 + setIndex,
					leftPos + imageWidth - 24, topPos + 23 + setIndex * 25,
					24, 25, hoverText, false, ItemStack.EMPTY,
					183, 230, 3, 512, TEXTURE_GUI));
			tab.active = setHasArmor(setIndex);
			tab.selected = setIndex == indexArmorSet;
			tab.setMessage(Component.literal(setIndex == 0 ? "M" : "V" + setIndex));
			tab.setHoverHelpText(hoverText, " ",
					setIndex == 0 ? "The player's standard armor set."
							: "Vanity armor renders "
									+ (setIndex < 2 ? "in place of" : "in addition to")
									+ " the main armor.");
			tabButtonsArmorSet[setIndex] = tab;
		}
	}

	private static String abbreviation(String name)
	{
		StringBuilder result = new StringBuilder(2);
		for (String word : name.split(" "))
			if (!word.isEmpty() && result.length() < 2)
				result.append(word.charAt(0));
		return result.toString();
	}

	private <T extends GuiButtonBase> T addActionButton(T button)
	{
		button.setPressAction(this::handleButton);
		return addCustomButton(button);
	}

	private <T extends GuiButtonBase> T addCustomButton(T button)
	{
		customButtons.add(button);
		return addRenderableWidget(button);
	}

	private boolean setHasArmor(int setIndex)
	{
		return ChiseledArmorSlotsHandler.setHasArmor(setIndex);
	}

	private ItemChiseledArmor getArmorItem(ArmorType armorType)
	{
		return switch (armorType)
		{
			case HELMET -> (ItemChiseledArmor) ItemsExtraBitManipulation.chiseledHelmetDiamond;
			case CHESTPLATE -> (ItemChiseledArmor) ItemsExtraBitManipulation.chiseledChestplateDiamond;
			case LEGGINGS -> (ItemChiseledArmor) ItemsExtraBitManipulation.chiseledLeggingsDiamond;
			case BOOTS -> (ItemChiseledArmor) ItemsExtraBitManipulation.chiseledBootsDiamond;
		};
	}

	public static String getPointMain(String point)
	{
		return ChatFormatting.AQUA + point + ChatFormatting.RESET;
	}

	public static String getPointSub(String point)
	{
		return "    " + ChatFormatting.GREEN + point + ChatFormatting.RESET;
	}

	public static String getPointExample()
	{
		return ChatFormatting.YELLOW + "Ex:" + ChatFormatting.RESET;
	}

	public static String underlineText(String text)
	{
		return ChatFormatting.UNDERLINE + text + ChatFormatting.RESET;
	}

	private ArmorType getArmorSlot(int index)
	{
		return ArmorType.values()[index];
	}

	private ItemStack getArmorStack(int index)
	{
		return ItemStackHelper.getChiseledArmorStack(minecraft.player, getArmorSlot(index), indexArmorSet);
	}

	private GuiListGlOperation<?> createGuiListGlOperation(@Nullable DataChiseledArmorPiece armorPiece)
	{
		return createGuiListGlOperation(armorPiece,
				buttonGlItems.selected ? GlOperationListType.ARMOR_ITEM
						: buttonGlPre.selected ? GlOperationListType.GLOBAL_PRE
								: GlOperationListType.GLOBAL_POST,
				selectedSubTabIndex - 1, getSelectedGuiListArmorItem().getSelectListEntryIndex());
	}

	private GuiListGlOperation<?> createGuiListGlOperation(
			@Nullable DataChiseledArmorPiece armorPiece, GlOperationListType type)
	{
		return createGuiListGlOperation(armorPiece, type, 0, 0);
	}

	private GuiListGlOperation<?> createGuiListGlOperation(@Nullable DataChiseledArmorPiece armorPiece,
			GlOperationListType type, int partIndex, int armorItemIndex)
	{
		return type == GlOperationListType.ARMOR_ITEM
				? new GuiListGlOperationItem(this, height, topPos + 24, topPos + 124,
						16, 91, 220, armorPiece, partIndex, armorItemIndex)
				: new GuiListGlOperationGlobal(this, height, topPos + 24, topPos + 124,
						16, 91, 220, armorPiece, type == GlOperationListType.GLOBAL_PRE);
	}

	private GuiButtonSelectTextured createButtonAddGlOperation(
			int offsetX, int offsetY, Identifier texture, int titleIndex)
	{
		GuiButtonSelectTextured button = createButtonToggled(offsetX, offsetY, 52, 48,
				GL_OPERATION_TITLES[titleIndex], glOperationHoverHelpText,
				0xFFFF6A00, 0xFFFF6A00, texture);
		button.visible = false;
		return button;
	}

	private GuiButtonSelectTextured createButtonListInteraction(int offsetX, int offsetY,
			Identifier texture, String hoverText, String hoverHelpText)
	{
		return createButtonToggled(offsetX, offsetY, 12, 12, hoverText, hoverHelpText,
				0xFF0094FF, 0xFF0094FF, texture);
	}

	private GuiButtonSelectTextured createButtonToggled(int offsetX, int offsetY,
			Identifier texture, String hoverText, String hoverHelpText)
	{
		return createButtonToggled(offsetX, offsetY, 12, 12, hoverText,
				hoverText + "\n\n" + hoverHelpText, 0xFF00C800, 0xFF787878, texture);
	}

	private GuiButtonSelectTextured createButtonToggled(int offsetX, int offsetY, int width,
			int height, String hoverText, String hoverHelpText, int colorSelected,
			int colorDeselected, Identifier texture)
	{
		GuiButtonSelectTextured button = new GuiButtonSelectTextured(100,
				leftPos + offsetX, topPos + offsetY, width, height, "", hoverText,
				colorSelected, colorDeselected, texture);
		button.setHoverHelpText(hoverHelpText);
		return button;
	}

	private GuiButtonSelect createButtonGlobalGl(int id, int offsetX, int offsetY, String text)
	{
		return createButtonGl(id, offsetX, offsetY, text,
				"Performed " + text.toLowerCase() + " each item's GL operations",
				"Rendering order:\n" + getPointMain("1") + " global pre-operations\n"
						+ getPointMain("2") + " each item's operations\n"
						+ getPointMain("3") + " global post-operations\n"
						+ getPointMain("4") + " render the item");
	}

	private GuiButtonSelect createButtonGl(int id, int offsetX, int offsetY, String text,
			String hoverText, String hoverHelpText)
	{
		GuiButtonSelect button = new GuiButtonSelect(id, leftPos + offsetX, topPos + offsetY,
				font.width(text) + 3, 12, text, hoverText, 0xFF00C800, 0);
		button.setHoverHelpText(hoverHelpText);
		return button;
	}

	private GuiListArmorItem getSelectedGuiListArmorItem()
	{
		return armorItemLists[selectedTabIndex][selectedSubTabIndex - 1];
	}

	private GuiListGlOperation<?> getSelectedGuiListGlOperation()
	{
		if (!buttonGlItems.selected)
			return buttonGlPre.selected ? globalPreGlLists[selectedTabIndex]
					: globalPostGlLists[selectedTabIndex];
		List<GuiListGlOperation<?>> lists = getSelectedGuiListArmorItemGlOperations();
		int itemIndex = getSelectedGuiListArmorItem().getSelectListEntryIndex();
		return itemIndex >= 0 && itemIndex < lists.size() ? lists.get(itemIndex) : emptyGlList;
	}

	private List<GuiListGlOperation<?>> getSelectedGuiListArmorItemGlOperations()
	{
		return armorItemGlLists[selectedTabIndex][selectedSubTabIndex - 1];
	}

	public boolean scalePixel()
	{
		return buttonScalePixel.selected;
	}

	public void refreshListsAndSelectEntry(int selectedEntry, boolean armorItem,
			boolean scrollToEnd, int glListRemovalIndex)
	{
		GuiListChiseledArmor<?> list =
				armorItem ? getSelectedGuiListArmorItem() : getSelectedGuiListGlOperation();
		if (glListRemovalIndex >= 0
				&& glListRemovalIndex < getSelectedGuiListArmorItemGlOperations().size())
			getSelectedGuiListArmorItemGlOperations().remove(glListRemovalIndex);
		if (selectedEntry >= 0)
			list.selectListEntry(selectedEntry);
		if (armorItem && scrollToEnd)
		{
			List<GuiListGlOperation<?>> operationLists = getSelectedGuiListArmorItemGlOperations();
			int itemIndex = getSelectedGuiListArmorItem().getSelectListEntryIndex();
			while (itemIndex >= operationLists.size())
				operationLists.add(createGuiListGlOperation(getSelectedGuiListArmorItem().armorPiece));
		}
		refreshLists(true);
		if (scrollToEnd)
			list.setScrollAmount(Double.MAX_VALUE);
		waitingForServerResponse = false;
		updateButtons();
	}

	private void refreshLists(boolean onlySelected)
	{
		for (int armorIndex = 0; armorIndex < armorItemLists.length; armorIndex++)
		{
			ItemStack stack = getArmorStack(armorIndex);
			if (armorPieces[armorIndex] != null && ItemStackHelper.isChiseledArmorStack(stack))
				armorPieces[armorIndex].loadFromNBT(ItemStackHelper.getNBTOrNew(stack));
			for (int partIndex = 0; partIndex < armorItemLists[armorIndex].length; partIndex++)
			{
				GuiListArmorItem armorList = armorItemLists[armorIndex][partIndex];
				if (armorList == null)
					continue;
				armorList.refreshList();
				if (onlySelected && armorIndex != selectedTabIndex)
					continue;
				for (int itemIndex = 0; itemIndex < armorItemGlLists[armorIndex][partIndex].size();
						itemIndex++)
				{
					GuiListGlOperation<?> operationList =
							armorItemGlLists[armorIndex][partIndex].get(itemIndex);
					if (operationList instanceof GuiListGlOperationItem itemList)
						itemList.refreshList(itemIndex);
					else
						operationList.refreshList();
				}
			}
			if (armorPieces[armorIndex] != null && (!onlySelected || armorIndex == selectedTabIndex))
			{
				globalPreGlLists[armorIndex].refreshList();
				globalPostGlLists[armorIndex].refreshList();
			}
		}
	}

	@Override
	public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		lastMouseX = mouseX;
		lastMouseY = mouseY;
		super.extractContents(graphics, mouseX, mouseY, partialTick);
		if (selectedTabIndex < 0)
			return;
		GuiListArmorItem armorList = getSelectedGuiListArmorItem();
		GuiListGlOperation<?> operationList = getSelectedGuiListGlOperation();
		operationList.setDrawEntries(!buttonAddRotation.visible);
		armorList.extractRenderState(graphics, mouseX, mouseY, partialTick);
		operationList.extractRenderState(graphics, mouseX, mouseY, partialTick);
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick)
	{
		super.extractBackground(graphics, mouseX, mouseY, partialTick);
		graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE_GUI, leftPos + 24, topPos,
				0, 0, imageWidth, imageHeight, 512, 512);
		extractPlayerPreview(graphics, mouseX, mouseY);
		if (buttonHelp != null && buttonHelp.selected)
			extractHelpHighlights(graphics);
	}

	private void extractPlayerPreview(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
	{
		if (minecraft.player == null || buttonPlayerFollowCursor == null)
			return;
		EntityRenderState state =
				minecraft.getEntityRenderDispatcher().extractEntity(minecraft.player, 1.0F);
		if (!(state instanceof LivingEntityRenderState living))
			return;
		float yaw;
		float pitch;
		if (buttonPlayerFollowCursor.selected)
		{
			float entityX = leftPos + 266 + (float) playerTranslation.x;
			float eyesY = topPos + 216 + (float) playerTranslation.y
					- PLAYER_HEIGHT_EYES * playerScale + 3.0F;
			yaw = (float) Math.atan((entityX - mouseX) / 40.0F) * 20.0F;
			pitch = (float) Math.atan((eyesY - mouseY) / 40.0F) * 20.0F;
		}
		else
		{
			yaw = (float) playerRotation.y;
			pitch = (float) playerRotation.x;
		}
		living.bodyRot = 180.0F + yaw;
		living.yRot = yaw;
		living.xRot = -pitch;
		living.boundingBoxWidth /= living.scale;
		living.boundingBoxHeight /= living.scale;
		living.scale = 1.0F;
		if (buttonFullIlluminationOn.selected)
			living.lightCoords = FULL_BRIGHT;
		state.shadowPieces.clear();
		state.outlineColor = 0;

		float renderScale = 40.0F * playerScale;
		Vector3f offset = new Vector3f((float) playerTranslation.x / renderScale,
				living.boundingBoxHeight / 2.0F + 0.0625F
						+ (float) playerTranslation.y / renderScale, 0.0F);
		Quaternionf cameraRotation = new Quaternionf().rotateX((float) Math.toRadians(pitch));
		Quaternionf modelRotation = new Quaternionf().rotateZ((float) Math.PI).mul(cameraRotation);
		graphics.enableScissor((int) boxPlayer.minX, (int) boxPlayer.minY,
				(int) boxPlayer.maxX, (int) boxPlayer.maxY);
		graphics.entity(state, renderScale, offset, modelRotation, cameraRotation,
				(int) boxPlayer.minX, (int) boxPlayer.minY,
				(int) boxPlayer.maxX, (int) boxPlayer.maxY);
		graphics.disableScissor();
	}

	private void extractHelpHighlights(GuiGraphicsExtractor graphics)
	{
		fillBox(graphics, boxTitleItems);
		fillBox(graphics, boxTitleGlOperations);
		for (AABB box : boxesData)
			fillBox(graphics, box);
		for (int armorIndex = 0; armorIndex < concealmentCheckBoxes.length; armorIndex++)
			for (int partIndex = 0; partIndex < concealmentCheckBoxes[armorIndex].length; partIndex++)
				for (int overlay = 0; overlay < concealmentCheckBoxes[armorIndex][partIndex].length; overlay++)
				{
					GuiButtonTextured checkBox =
							concealmentCheckBoxes[armorIndex][partIndex][overlay];
					if (checkBox == null || !checkBox.visible)
						continue;
					int left = checkBox.getX()
							- (overlay == 1 || partIndex == selectedSubTabIndex - 1 ? 4 : 2);
					graphics.fill(left, checkBox.getY() - 1,
							checkBox.getRight() + (overlay == 0 ? -2 : 1),
							checkBox.getBottom() + 3, HELP_TEXT_BACKGROUNG_COLOR);
				}
	}

	private static void fillBox(GuiGraphicsExtractor graphics, AABB box)
	{
		graphics.fill((int) box.minX, (int) box.minY, (int) box.maxX, (int) box.maxY,
				HELP_TEXT_BACKGROUNG_COLOR);
	}

	@Override
	protected void extractLabels(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
	{
		graphics.text(font, "Items", 43, 13, 0xFF404040, false);
		graphics.text(font, "GL Operations", 96, 13, 0xFF404040, false);
		String[] components = {"x", "y", "z", "α"};
		for (int index = 0; index < components.length; index++)
			graphics.text(font, components[index], 128 + index * 45 - (index == 3 ? 7 : 0),
					25, 0xFFFFFFFF, false);
		if (buttonAddRotation != null && buttonAddRotation.visible)
		{
			graphics.text(font, GL_OPERATION_TITLES[0], 116, 103, 0xFF404040, false);
			graphics.text(font, GL_OPERATION_TITLES[1], 168, 103, 0xFF404040, false);
			graphics.text(font, GL_OPERATION_TITLES[2], 244, 103, 0xFF404040, false);
		}
	}

	@Override
	protected void extractTooltip(GuiGraphicsExtractor graphics, int mouseX, int mouseY)
	{
		if (selectedTabIndex >= 0 && !playerDragging && !buttonAddRotation.visible)
		{
			GuiListGlOperation<?> operationList = getSelectedGuiListGlOperation();
			if (operationList.contains(mouseX, mouseY))
				for (int index = 0; index < operationList.size(); index++)
				{
					GuiListEntryGlOperation entry =
							(GuiListEntryGlOperation) operationList.getListEntry(index);
					if (entry != null && entry.isElementHovered(buttonHelp.selected))
					{
						setTextTooltip(graphics,
								entry.getElementHoverText(buttonHelp.selected
										? glOperationHoverHelpText : null),
								mouseX, mouseY);
						return;
					}
				}

			GuiListArmorItem armorList = getSelectedGuiListArmorItem();
			if (armorList.contains(mouseX, mouseY))
				for (int index = 0; index < armorList.size(); index++)
				{
					GuiListEntryArmorItem entry =
							(GuiListEntryArmorItem) armorList.getListEntry(index);
					if (entry == null || !entry.isSlotHovered())
						continue;
					if (buttonHelp.selected)
						setTextTooltip(graphics, getArmorItemSlotHoverHelpText("These slots"),
								mouseX, mouseY);
					else if (!entry.getStack().isEmpty())
						graphics.setTooltipForNextFrame(font, entry.getStack(), mouseX, mouseY);
					return;
				}
		}
		if (selectedTabIndex >= 0 && buttonHelp != null && buttonHelp.selected)
		{
			if (inside(boxTitleItems, mouseX, mouseY))
			{
				setTextTooltip(graphics,
						getArmorItemSlotHoverHelpText("The slots of the list below"), mouseX, mouseY);
				return;
			}
			if (inside(boxTitleGlOperations, mouseX, mouseY))
			{
				setTextTooltip(graphics,
						"Rendered moving-part items can have rotation, translation, and scale operations. "
								+ "Global pre/post operations affect all items; item operations affect one."
								+ glOperationHoverKeysHelpText,
						mouseX, mouseY);
				return;
			}
			for (int index = 0; index < boxesData.length; index++)
				if (inside(boxesData[index], mouseX, mouseY))
				{
					setTextTooltip(graphics,
							GL_OPERATION_DATA_TITLES[index] + " of the GL operations below",
							mouseX, mouseY);
					return;
				}
		}
		super.extractTooltip(graphics, mouseX, mouseY);
	}

	private void setTextTooltip(GuiGraphicsExtractor graphics, String text, int mouseX, int mouseY)
	{
		graphics.setTooltipForNextFrame(font, font.split(Component.literal(text), 280), mouseX, mouseY);
	}

	private String getArmorItemSlotHoverHelpText(String prefix)
	{
		ItemChiseledArmor armor = (ItemChiseledArmor) getArmorStack(selectedTabIndex).getItem();
		return prefix + " contain items for the selected " + armor.MOVING_PARTS[selectedSubTabIndex - 1].getName()
				+ " of the " + ArmorType.values()[selectedTabIndex].getName()
				+ ".\n\n" + getPointMain("1") + " Click with a cursor item to copy it into the slot.\n"
				+ getPointMain("2") + " Shift-click to clear it.\n"
				+ getPointMain("3") + " Creative middle-click to pick it up.\n\n"
				+ getPointMain("Control + C") + " copy slot and operations\n"
				+ getPointMain("Control + V") + " paste\n"
				+ getPointMain("Delete") + " delete";
	}

	private static boolean inside(AABB box, double x, double y)
	{
		return box != null && x >= box.minX && x < box.maxX && y >= box.minY && y < box.maxY;
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY,
			double horizontalAmount, double verticalAmount)
	{
		if (selectedTabIndex >= 0 && verticalAmount != 0.0D && inside(boxPlayer, mouseX, mouseY))
		{
			float oldScale = playerScale;
			playerScale = Mth.clamp(playerScale + (float) (verticalAmount * 0.6F * playerScale),
					0.1F, 5.0F);
			if (oldScale != playerScale)
			{
				float centerX = (float) ((boxPlayer.minX + boxPlayer.maxX) * 0.5)
						+ (float) playerTranslation.x;
				float centerY = (float) ((boxPlayer.minY + boxPlayer.maxY) * 0.5)
						+ (float) playerTranslation.y;
				float factor = playerScale / oldScale - 1.0F;
				playerTranslation = playerTranslation.add(
						-(mouseX - centerX) * factor, -(mouseY - centerY) * factor, 0);
			}
			return true;
		}
		if (selectedTabIndex >= 0 && !buttonAddRotation.visible)
		{
			GuiListArmorItem armorList = getSelectedGuiListArmorItem();
			if (armorList.contains(mouseX, mouseY)
					&& armorList.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount))
				return true;
			GuiListGlOperation<?> operationList = getSelectedGuiListGlOperation();
			if (operationList.contains(mouseX, mouseY)
					&& operationList.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount))
				return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick)
	{
		if (buttonAddRotation.visible)
		{
			super.mouseClicked(event, doubleClick);
			boolean overChoice = overAddOperationButton(event.x(), event.y());
			if (!buttonGlAdd.isMouseOver(event.x(), event.y())
					&& (!inside(boxGlOperation, event.x(), event.y()) || overChoice))
				hideAddGlButtons();
			if (!overChoice && inside(boxPlayer, event.x(), event.y())
					&& (event.button() == 0 || event.button() == 1))
			{
				startPlayerDrag(event);
				return true;
			}
			return true;
		}
		if (selectedTabIndex >= 0)
		{
			GuiListArmorItem armorList = getSelectedGuiListArmorItem();
			if (armorList.contains(event.x(), event.y())
					&& armorList.mouseClicked(event, doubleClick))
			{
				updateButtons();
				return true;
			}
			GuiListGlOperation<?> operationList = getSelectedGuiListGlOperation();
			if (operationList.contains(event.x(), event.y())
					&& operationList.mouseClicked(event, doubleClick))
			{
				updateButtons();
				return true;
			}
			if (inside(boxPlayer, event.x(), event.y())
					&& (event.button() == 0 || event.button() == 1))
			{
				startPlayerDrag(event);
				return true;
			}
		}
		return super.mouseClicked(event, doubleClick);
	}

	private void startPlayerDrag(MouseButtonEvent event)
	{
		playerDragging = true;
		playerDragButton = event.button();
		dragStartX = event.x();
		dragStartY = event.y();
		dragStartTranslation = playerTranslation;
	}

	private boolean overAddOperationButton(double mouseX, double mouseY)
	{
		return buttonAddRotation.isMouseOver(mouseX, mouseY)
				|| buttonAddTranslation.isMouseOver(mouseX, mouseY)
				|| buttonAddScale.isMouseOver(mouseX, mouseY);
	}

	@Override
	public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY)
	{
		if (playerDragging)
		{
			double deltaX = dragStartX - event.x();
			double deltaY = dragStartY - event.y();
			if (playerDragButton == 0)
			{
				dragStartX = event.x();
				dragStartY = event.y();
				if (event.hasShiftDown() || event.hasControlDown())
					playerScale = Mth.clamp(playerScale
							+ (float) (deltaY * 0.05F * playerScale), 0.1F, 5.0F);
				else if (buttonPlayerRotate.selected)
					playerRotation = new Vec3(
							Mth.clamp((float) playerRotation.x
									- (float) (deltaY / playerScale * 2.0F), -90.0F, 90.0F),
							playerRotation.y - deltaX / playerScale * 3.0F, 0);
			}
			else
				playerTranslation = dragStartTranslation.add(-deltaX, -deltaY, 0);
			return true;
		}
		if (selectedTabIndex >= 0 && !buttonAddRotation.visible)
		{
			if (getSelectedGuiListArmorItem().mouseDragged(event, dragX, dragY))
				return true;
			if (getSelectedGuiListGlOperation().mouseDragged(event, dragX, dragY))
				return true;
		}
		return super.mouseDragged(event, dragX, dragY);
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event)
	{
		boolean handled = playerDragging;
		playerDragging = false;
		if (selectedTabIndex >= 0 && !buttonAddRotation.visible)
			handled |= getSelectedGuiListArmorItem().mouseReleased(event)
					| getSelectedGuiListGlOperation().mouseReleased(event);
		return handled || super.mouseReleased(event);
	}

	@Override
	public boolean keyPressed(KeyEvent event)
	{
		boolean cPressed = event.key() == InputConstants.KEY_C;
		if (buttonAddRotation.visible)
		{
			if (event.isEscape() || minecraft.options.keyInventory.matches(event))
				hideAddGlButtons();
			return true;
		}
		if (!event.hasControlDown() && (cPressed || event.key() == InputConstants.KEY_R))
		{
			if (!cPressed)
			{
				playerRotation = new Vec3(30, -45, 0);
				playerScale = 1.0F;
			}
			playerTranslation = Vec3.ZERO;
			return true;
		}
		if (selectedTabIndex < 0)
			return super.keyPressed(event);

		boolean overGlList = inside(boxGlOperation, lastMouseX, lastMouseY);
		GuiListGlOperation<?> operationList = getSelectedGuiListGlOperation();
		if (overGlList && operationList.getSelectedListEntry() instanceof GuiListEntryGlOperation entry
				&& entry.fieldIsFocused())
			return operationList.keyPressed(event) || super.keyPressed(event);

		if (!waitingForServerResponse && overGlList && (event.isUp() || event.isDown()))
		{
			moveGlOperationInList(event.isUp());
			return true;
		}

		boolean overArmorList = inside(boxArmorItem, lastMouseX, lastMouseY);
		boolean delete = event.key() == InputConstants.KEY_DELETE;
		boolean copy = event.isCopy();
		boolean paste = event.isPaste();
		if (!waitingForServerResponse && (overGlList || overArmorList)
				&& (delete || copy || paste))
		{
			if (copy)
				copySelectedEntry(overGlList);
			else if (paste)
				pasteSelectedEntry(overGlList);
			else
				deleteSelectedEntry(overGlList);
			return true;
		}
		return operationList.keyPressed(event) || super.keyPressed(event);
	}

	@Override
	public boolean charTyped(CharacterEvent event)
	{
		return selectedTabIndex >= 0 && getSelectedGuiListGlOperation().charTyped(event)
				|| super.charTyped(event);
	}

	private void copySelectedEntry(boolean glOperation)
	{
		if (glOperation)
		{
			GuiListEntryChiseledArmor<GlOperation> entry =
					getSelectedGuiListGlOperation().getSelectedListEntry();
			if (entry != null)
			{
				copiedGlOperation = new CompoundTag();
				entry.entryObject.saveToNBT(copiedGlOperation);
			}
			return;
		}
		GuiListEntryChiseledArmor<ArmorItem> entry =
				getSelectedGuiListArmorItem().getSelectedListEntry();
		if (entry != null)
		{
			copiedArmorItem = entry.entryObject.getStack().copy();
			copiedArmorItemGlOperations = new CompoundTag();
			GlOperation.saveListToNBT(copiedArmorItemGlOperations,
					NBTKeys.ARMOR_GL_OPERATIONS, entry.entryObject.getGlOperations());
		}
	}

	private void pasteSelectedEntry(boolean glOperation)
	{
		if (glOperation)
		{
			if (copiedGlOperation != null)
				addGlOperationToList(new GlOperation(copiedGlOperation));
			return;
		}
		GuiListArmorItem list = getSelectedGuiListArmorItem();
		pasteArmorItemListData(list, list.size());
	}

	private void deleteSelectedEntry(boolean glOperation)
	{
		if (glOperation)
		{
			removeGlOperationFromListOrEnterAddSelection(false);
			return;
		}
		GuiListArmorItem list = getSelectedGuiListArmorItem();
		if (list.getSelectedListEntry() != null)
		{
			int index = list.getSelectListEntryIndex();
			addOrRemoveArmorItemListData(list,
					index != 0 && index == list.size() - 1 ? index - 1 : -1, false);
		}
	}

	@Override
	protected void slotClicked(Slot slot, int slotId, int mouseButton, ContainerInput input)
	{
		if (input != ContainerInput.PICKUP_ALL)
			super.slotClicked(slot, slotId, mouseButton, input);
	}

	private void handleButton(GuiButtonBase button)
	{
		if (waitingForServerResponse)
			return;
		if (buttonAddRotation.visible)
		{
			if (button == buttonAddRotation)
				addGlOperationToList(new GlOperation(GlOperationType.ROTATION));
			else if (button == buttonAddTranslation)
				addGlOperationToList(new GlOperation(GlOperationType.TRANSLATION));
			else if (button == buttonAddScale)
				addGlOperationToList(new GlOperation(GlOperationType.SCALE, 1, 1, 1));
			return;
		}
		if (button.id < 16)
		{
			int armorIndex = button.id / 4;
			int subTab = button.id % 4;
			GuiButtonTab tab = tabButtons[armorIndex][subTab];
			if (!tab.selected)
			{
				selectedTabIndex = armorIndex;
				selectedSubTabIndex = subTab == 0 ? 1 : subTab;
				if (subTab != 0)
				{
					ItemStack stack = getArmorStack(armorIndex);
					BitToolSettingsHelper.setArmorMovingPart(minecraft.player, stack,
							subTab - 1,
							BitToolSettingsHelper.getArmorMovingPartConfig(
									((ItemChiseledArmor) stack.getItem()).armorType),
							getArmorSlot(armorIndex), indexArmorSet);
				}
			}
			updateButtons();
		}
		else if (button == buttonGlItems || button == buttonGlPre || button == buttonGlPost)
		{
			buttonGlItems.selected = button == buttonGlItems;
			buttonGlPre.selected = button == buttonGlPre;
			buttonGlPost.selected = button == buttonGlPost;
			updateButtons();
		}
		else if (button == buttonScalePixel || button == buttonScaleMeter)
		{
			BitToolSettingsHelper.setArmorPixelTranslation(button == buttonScalePixel);
			updateButtons();
			refreshLists(true);
		}
		else if (button == buttonFullIlluminationOff || button == buttonFullIlluminationOn)
		{
			BitToolSettingsHelper.setArmorFullIllumination(button == buttonFullIlluminationOn);
			updateButtons();
		}
		else if (button == buttonPlayerFollowCursor || button == buttonPlayerRotate)
		{
			BitToolSettingsHelper.setArmorLookAtCursor(button == buttonPlayerFollowCursor);
			updateButtons();
		}
		else if (button == buttonItemAdd)
		{
			GuiListArmorItem list = getSelectedGuiListArmorItem();
			addOrRemoveArmorItemListData(list, list.size(), true);
		}
		else if (button == buttonItemDelete)
			deleteSelectedEntry(false);
		else if (button == buttonGlAdd || button == buttonGlDelete)
			removeGlOperationFromListOrEnterAddSelection(button == buttonGlAdd);
		else if (button == buttonGlMoveUp || button == buttonGlMoveDown)
			moveGlOperationInList(button == buttonGlMoveUp);
		else if (button == buttonScale)
		{
			int scale = (getArmorScale() + 1) % ItemChiseledArmor.SCALE_TITLES.length;
			BitToolSettingsHelper.setArmorScale(minecraft.player,
					getArmorStack(selectedTabIndex), scale, Configs.armorScale,
					getArmorSlot(selectedTabIndex), indexArmorSet);
			updateButtons();
		}
		else if (button.id >= 1100
				&& button.id <= 1100 + ChiseledArmorSlotsHandler.COUNT_SETS)
		{
			int setIndex = button.id - 1100;
			if (setHasArmor(setIndex))
			{
				BitToolSettingsHelper.setArmorSetTabIndex(setIndex);
				PacketRegistration.sendToServer(new PacketOpenChiseledArmorGui());
			}
			else
				button.active = false;
		}
		else if (button.id >= 1200
				&& button.id < 1200 + concealmentCheckBoxes[0].length * 2)
		{
			GuiButtonTextured checkBox = (GuiButtonTextured) button;
			int partIndex = button.id - 1200;
			int partCount = concealmentCheckBoxes[0].length;
			PacketRegistration.sendToServer(new PacketSetModelPartConcealed(
					getArmorSlot(selectedTabIndex), indexArmorSet,
					getModelMovingPart(partIndex % partCount),
					partIndex / partCount == 1, checkBox.selected));
			checkBox.selected = !checkBox.selected;
		}
	}

	private void removeGlOperationFromListOrEnterAddSelection(boolean add)
	{
		if (buttonGlItems.selected && getSelectedGuiListArmorItem().size() == 0)
			return;
		GuiListGlOperation<?> list = getSelectedGuiListGlOperation();
		if (add)
		{
			buttonAddRotation.visible = buttonAddTranslation.visible = buttonAddScale.visible = true;
			return;
		}
		if (list.size() == 0)
			return;
		int index = list.getSelectListEntryIndex();
		List<GlOperation> operations = list.removeGlOperation(index);
		setGlOperationListData(operations,
				ArmorGuiListState.clampSelection(index, operations.size()), true);
	}

	private void addGlOperationToList(GlOperation operation)
	{
		if (getSelectedGuiListGlOperation() == emptyGlList)
		{
			List<GuiListGlOperation<?>> lists = getSelectedGuiListArmorItemGlOperations();
			int itemIndex = getSelectedGuiListArmorItem().getSelectListEntryIndex();
			while (itemIndex >= lists.size())
				lists.add(createGuiListGlOperation(getSelectedGuiListArmorItem().armorPiece));
		}
		GuiListGlOperation<?> list = getSelectedGuiListGlOperation();
		int index = ArmorGuiListState.insertionIndex(list.getSelectListEntryIndex(), list.size());
		setGlOperationListData(list.addGlOperation(index, operation), index, true);
	}

	private void moveGlOperationInList(boolean moveUp)
	{
		GuiListGlOperation<?> list = getSelectedGuiListGlOperation();
		int index = list.getSelectListEntryIndex();
		int destination = ArmorGuiListState.movedIndex(index, list.size(), moveUp);
		if (destination != index)
			setGlOperationListData(list.moveGlOperation(index, moveUp), destination, true);
	}

	private int getArmorScale()
	{
		return BitToolSettingsHelper.getArmorScale(
				ItemStackHelper.getNBTOrNew(getArmorStack(selectedTabIndex)));
	}

	private void addOrRemoveArmorItemListData(GuiListArmorItem list,
			int selectedArmorItem, boolean add)
	{
		CompoundTag operations = new CompoundTag();
		if (add)
		{
			int scale = getArmorScale();
			if (scale > 0)
			{
				float factor = (float) (1 / Math.pow(2, scale));
				GlOperation.saveListToNBT(operations, NBTKeys.ARMOR_GL_OPERATIONS,
						Collections.singletonList(GlOperation.createScale(factor, factor, factor)));
			}
			setArmorItemListData(list, selectedArmorItem, ListOperation.ADD,
					ItemStack.EMPTY, operations);
		}
		else
			setArmorItemListData(list, selectedArmorItem, ListOperation.REMOVE,
					ItemStack.EMPTY, operations);
	}

	private void pasteArmorItemListData(GuiListArmorItem list, int selectedArmorItem)
	{
		if (copiedArmorItem == null || copiedArmorItemGlOperations == null)
			return;
		setArmorItemListData(list, selectedArmorItem, ListOperation.ADD,
				copiedArmorItem.copy(), copiedArmorItemGlOperations.copy());
	}

	public void modifyArmorItemListData(int selectedArmorItem, ItemStack stack)
	{
		setArmorItemListData(getSelectedGuiListArmorItem(), selectedArmorItem,
				ListOperation.MODIFY, stack, new CompoundTag());
	}

	private void setArmorItemListData(GuiListArmorItem list, int selectedArmorItem,
			ListOperation operation, ItemStack stack, CompoundTag operations)
	{
		PacketRegistration.sendToServer(new PacketChangeArmorItemList(
				getArmorSlot(selectedTabIndex), indexArmorSet, selectedSubTabIndex - 1,
				list.getSelectListEntryIndex(), selectedArmorItem, operation,
				stack, operations, true));
		waitingForServerResponse = true;
	}

	public void setGlOperationListData(int selectedGlOperation, boolean refreshLists)
	{
		setGlOperationListData(getSelectedGuiListGlOperation().getGlOperations(),
				selectedGlOperation, refreshLists);
		waitingForServerResponse = false;
	}

	private void setGlOperationListData(List<GlOperation> operations,
			int selectedGlOperation, boolean refreshLists)
	{
		String key = buttonGlItems.selected ? NBTKeys.ARMOR_GL_OPERATIONS
				: buttonGlPre.selected ? NBTKeys.ARMOR_GL_OPERATIONS_PRE
						: NBTKeys.ARMOR_GL_OPERATIONS_POST;
		CompoundTag nbt = new CompoundTag();
		GlOperation.saveListToNBT(nbt, key, operations);
		PacketRegistration.sendToServer(new PacketChangeGlOperationList(nbt, key,
				getArmorSlot(selectedTabIndex), indexArmorSet, selectedSubTabIndex - 1,
				getSelectedGuiListArmorItem().getSelectListEntryIndex(),
				selectedGlOperation, refreshLists));
		waitingForServerResponse = true;
	}

	private void updateButtons()
	{
		if (selectedTabIndex < 0)
			return;
		for (int armorIndex = 0; armorIndex < tabButtons.length; armorIndex++)
		{
			GuiButtonTab armorTab = tabButtons[armorIndex][0];
			if (armorTab == null)
				continue;
			armorTab.selected = armorIndex == selectedTabIndex;
			CompoundTag nbt = ItemStackHelper.getNBTOrNew(getArmorStack(armorIndex));
			if (armorIndex == selectedTabIndex)
			{
				int subTab = BitToolSettingsHelper.getArmorMovingPart(
						nbt, (ItemChiseledArmor) getArmorStack(armorIndex).getItem()).getPartIndex();
				selectedSubTabIndex = subTab + 1;
			}
			for (int partIndex = 1; partIndex < tabButtons[armorIndex].length; partIndex++)
			{
				GuiButtonTab tab = tabButtons[armorIndex][partIndex];
				if (tab != null)
				{
					tab.selected = partIndex == selectedSubTabIndex;
					tab.visible = armorIndex == selectedTabIndex;
				}
			}
			ModelPartConcealer concealer = ModelPartConcealer.loadFromNBT(nbt);
			for (int partIndex = 0; partIndex < concealmentCheckBoxes[armorIndex].length;
					partIndex++)
				for (int overlay = 0; overlay < 2; overlay++)
				{
					GuiButtonTextured checkBox =
							concealmentCheckBoxes[armorIndex][partIndex][overlay];
					if (checkBox == null)
						continue;
					checkBox.visible = armorIndex == selectedTabIndex;
					if (checkBox.visible)
						checkBox.selected = concealer != null
								&& concealer.contains(getModelMovingPart(partIndex), overlay == 1);
				}
		}
		BitToolSettingsHelper.setArmorTabIndex(selectedTabIndex);
		BitToolSettingsHelper.setArmorSetTabIndex(indexArmorSet);
		boolean pixels = BitToolSettingsHelper.getArmorPixelTranslation();
		buttonScalePixel.selected = pixels;
		buttonScaleMeter.selected = !pixels;
		boolean followCursor = BitToolSettingsHelper.getArmorLookAtCursor();
		buttonPlayerFollowCursor.selected = followCursor;
		buttonPlayerRotate.selected = !followCursor;
		boolean fullBright = BitToolSettingsHelper.getArmorFullIllumination();
		buttonFullIlluminationOn.selected = fullBright;
		buttonFullIlluminationOff.selected = !fullBright;
		String suffix = buttonGlItems.selected ? "the selected item"
				: "the global " + (buttonGlPre.selected ? "pre" : "post") + "-operations list";
		buttonGlAdd.setHoverText("Add GL operation to " + suffix);
		buttonGlDelete.setHoverText("Remove GL operation from " + suffix);
		buttonScale.setMessage(Component.literal(ItemChiseledArmor.SCALE_TITLES[getArmorScale()]));
		String scaleText = buttonScale.getMessage().getString();
		buttonItemAdd.setHoverText("Add item"
				+ (scaleText.equals("1:1") ? "" : " at " + scaleText + " scale"));

		GuiListArmorItem armorList = getSelectedGuiListArmorItem();
		GuiListGlOperation<?> operationList = getSelectedGuiListGlOperation();
		int operationIndex = operationList.getSelectListEntryIndex();
		buttonItemDelete.active = armorList.size() > 0;
		buttonGlAdd.active = !buttonGlItems.selected || armorList.size() > 0;
		buttonGlDelete.active = operationList.size() > 0;
		buttonGlMoveUp.active = operationIndex > 0;
		buttonGlMoveDown.active =
				operationIndex >= 0 && operationIndex < operationList.size() - 1;
	}

	private ModelMovingPart getModelMovingPart(int subTabIndex)
	{
		return getArmorItem(ArmorType.values()[selectedTabIndex])
				.MOVING_PARTS[subTabIndex].getModelMovingPart();
	}

	ItemStack getCarriedStack()
	{
		return menu.getCarried();
	}

	void setCarriedStack(ItemStack stack)
	{
		menu.setCarried(stack);
		PacketRegistration.sendToServer(new PacketCursorStack(stack));
	}

	boolean isCreative()
	{
		return minecraft.player != null && minecraft.player.getAbilities().instabuild;
	}

	private boolean hideAddGlButtons()
	{
		boolean hidden = buttonAddRotation.visible || buttonAddTranslation.visible || buttonAddScale.visible;
		buttonAddRotation.visible = buttonAddTranslation.visible = buttonAddScale.visible = false;
		return hidden;
	}

	@Override
	protected void containerTick()
	{
		if (minecraft.player == null || !menu.stillValid(minecraft.player))
		{
			onClose();
			return;
		}
		if (selectedTabIndex >= 0)
			getSelectedGuiListGlOperation().tickEntries();
		super.containerTick();
	}

	private enum GlOperationListType
	{
		ARMOR_ITEM,
		GLOBAL_PRE,
		GLOBAL_POST
	}
}
