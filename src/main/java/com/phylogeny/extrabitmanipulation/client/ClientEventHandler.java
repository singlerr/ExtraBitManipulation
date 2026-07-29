package com.phylogeny.extrabitmanipulation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.config.ConfigShapeRender;
import com.phylogeny.extrabitmanipulation.config.ConfigShapeRenderPair;
import com.phylogeny.extrabitmanipulation.helper.BitAreaHelper;
import com.phylogeny.extrabitmanipulation.helper.BitAreaHelper.ModelingBoxSet;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ArmorBodyPartTemplateBoxData;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ArmorCollectionData;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ModelReadData;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.SculptingData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.init.RenderLayersExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.packet.PacketCollectArmorBlocks;
import com.phylogeny.extrabitmanipulation.packet.PacketCycleBitWrenchMode;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenBitMappingGui;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenChiseledArmorGui;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenInventoryGui;
import com.phylogeny.extrabitmanipulation.packet.PacketReadBlockStates;
import com.phylogeny.extrabitmanipulation.packet.PacketSculpt;
import com.phylogeny.extrabitmanipulation.packet.PacketSetCollectionBox;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import mod.chiselsandbits.api.APIExceptions.CannotBeChiseled;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IBitLocation;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelExtractionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

/** Client input and extracted world-preview rendering for the bit tools. */
@Environment(EnvType.CLIENT)
public final class ClientEventHandler
{
	private static final Identifier ARROW_HEAD = ExtraBitManipulation.id("textures/overlays/arrow_head.png");
	private static final Identifier ARROW_BIDIRECTIONAL = ExtraBitManipulation.id("textures/overlays/arrow_bidirectional.png");
	private static final Identifier ARROW_CYCLICAL = ExtraBitManipulation.id("textures/overlays/arrow_cyclical.png");
	private static final Identifier CIRCLE = ExtraBitManipulation.id("textures/overlays/circle.png");
	private static final Identifier INVERSION = ExtraBitManipulation.id("textures/overlays/inversion.png");
	private static final int[] DIRECTION_FORWARD = {2, 0, 5, 4, 1, 3};
	private static final int[] DIRECTION_BACKWARD = {1, 4, 0, 5, 3, 2};
	private static final int[] AXIS_FORWARD = {2, 3, 4, 5, 0, 1};
	private static final int[] AXIS_BACKWARD = {4, 5, 0, 1, 2, 3};
	private static final int[] SHAPE_CURVED = {1, 2, 0, 0, 0, 0, 0};
	private static final int[] SHAPE_FLAT = {3, 3, 3, 6, 3, 3, 3};
	private static final double BOX_OFFSET = 0.0020000000949949026D;
	private static final int FULL_BRIGHT = 0x00F000F0;
	private static boolean registered;
	private static Vec3 drawnStartPoint;
	private static Vec3i drawnStartPointModelingTool;
	private static volatile PreviewSnapshot preview = PreviewSnapshot.EMPTY;

	private ClientEventHandler() {}

	public static void register()
	{
		if (registered)
			return;
		registered = true;

		ClientPlayConnectionEvents.JOIN.register((handler, sender, minecraft) -> resetTransientState());
		ClientPlayConnectionEvents.DISCONNECT.register((handler, minecraft) -> resetTransientState());
		ClientTickEvents.END_CLIENT_TICK.register(ClientEventHandler::handleClientTick);
		LevelExtractionEvents.END_EXTRACTION.register(ClientEventHandler::extractPreview);
		LevelRenderEvents.COLLECT_SUBMITS.register(ClientEventHandler::submitLines);
		LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(ClientEventHandler::submitSurfaces);
		LevelRenderEvents.BEFORE_BLOCK_OUTLINE.register((context, outline) -> !suppressVanillaOutline());
	}

	private static void resetTransientState()
	{
		drawnStartPoint = null;
		drawnStartPointModelingTool = null;
		preview = PreviewSnapshot.EMPTY;
		ClientHelper.clearTransientState();
		RenderLayersExtraBitManipulation.clearRenderMaps();
	}

	private static void handleClientTick(Minecraft minecraft)
	{
		boolean openArmor = KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_GUI
				.getKeyBinding().consumeClick();
		boolean openArmorSlots = KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_SLOTS_GUI
				.getKeyBinding().consumeClick();
		if (minecraft.player == null || minecraft.gui.screen() != null)
			return;

		if (openArmor)
		{
			if (ChiseledArmorSlotsHandler.findNextArmorSetIndex(ChiseledArmorSlotsHandler.COUNT_SETS) >= 0)
				PacketRegistration.sendToServer(new PacketOpenChiseledArmorGui());
			else
				ClientHelper.printChatMessageWithDeletion("You must be wearing at least one piece of Chiseled Armor to open the Chiseled Armor GUI.");
		}
		if (openArmorSlots)
			PacketRegistration.sendToServer(new PacketOpenInventoryGui(false));
	}

	/** Called by {@code MouseHandlerMixin}; returns true when vanilla input must be cancelled. */
	public static boolean handleMouseScroll(double amount)
	{
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.gui.screen() != null || amount == 0.0D)
			return false;

		ItemStack stack = player.getMainHandItem();
		clearInactiveDrawnState(stack);
		boolean forward = amount < 0.0D;
		if (ItemStackHelper.isBitToolStack(stack))
		{
			if (KeyBindingsExtraBitManipulation.SHIFT.isKeyDown()
					&& (ItemStackHelper.isBitWrenchStack(stack)
							|| ItemStackHelper.isSculptingToolStack(stack)))
			{
				if (ItemStackHelper.isBitWrenchStack(stack))
					PacketRegistration.sendToServer(new PacketCycleBitWrenchMode(forward));
				else
					cycleSemiDiameter(player, stack, forward);
				return true;
			}
			if (ItemStackHelper.isSculptingToolStack(stack))
			{
				if (KeyBindingsExtraBitManipulation.CONTROL.isKeyDown())
				{
					cycleDirection(player, stack, forward);
					return true;
				}
				if (KeyBindingsExtraBitManipulation.ALT.isKeyDown())
				{
					cycleWallThickness(player, stack, forward);
					return true;
				}
			}
		}
		boolean armor = ItemStackHelper.isChiseledArmorStack(stack);
		if (armor || ItemStackHelper.isModelingToolStack(stack))
		{
			boolean control = KeyBindingsExtraBitManipulation.CONTROL.isKeyDown();
			boolean secondary = armor ? KeyBindingsExtraBitManipulation.ALT.isKeyDown()
					: KeyBindingsExtraBitManipulation.SHIFT.isKeyDown();
			if (control)
			{
				if (armor)
					cycleArmorScale(player, stack, forward);
				else
					cycleModelSnapMode(player, stack, forward);
				return true;
			}
			if (secondary)
			{
				if (armor)
					cycleArmorMovingPart(player, stack, forward);
				else
					cycleModelAreaMode(player, stack, forward);
				return true;
			}
		}
		return false;
	}

	/** Called by {@code MouseHandlerMixin}; button 0 is left and button 1 is right. */
	public static boolean handleMouseButton(int button, boolean pressed)
	{
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null || minecraft.gui.screen() != null)
			return false;

		ItemStack stack = player.getMainHandItem();
		clearInactiveDrawnState(stack);
		Item item = stack.getItem();
		if (pressed && (KeyBindingsExtraBitManipulation.CONTROL.isKeyDown()
				|| KeyBindingsExtraBitManipulation.ALT.isKeyDown()))
		{
			boolean control = KeyBindingsExtraBitManipulation.CONTROL.isKeyDown();
			if (item instanceof ItemSculptingTool sculptingTool)
			{
				if (control)
				{
					if (button == 1)
						cycleShapeType(player, stack, sculptingTool);
					else if (button == 0)
						toggleBitGridTargeted(player, stack);
				}
				else
				{
					if (button == 1)
						toggleHollowShape(player, stack, sculptingTool);
					else if (button == 0)
						toggleOpenEnds(player, stack);
				}
				return true;
			}

			boolean armor = item instanceof ItemChiseledArmor;
			if (armor || ItemStackHelper.isModelingToolStack(stack) && control)
			{
				if (button == 1)
				{
					if (armor)
					{
						if (control)
							toggleArmorMode(player, stack);
						else
							toggleArmorBitsTargeted(player, stack);
					}
					else
					{
						toggleModelGuiOpen(player, stack);
					}
				}
				return true;
			}
		}

		if (button == 0)
			return handleLeftClick(player, stack, pressed);
		if (button == 1 && pressed)
		{
			if (ItemStackHelper.isModelingToolStack(stack)
					&& ItemStackHelper.hasKey(stack, NBTKeys.SAVED_STATES)
					&& KeyBindingsExtraBitManipulation.SHIFT.isKeyDown())
			{
				PacketRegistration.sendToServer(new PacketOpenBitMappingGui());
				return true;
			}
			if (ItemStackHelper.isSculptingToolStack(stack))
			{
				cycleSculptMode(player, stack, !KeyBindingsExtraBitManipulation.SHIFT.isKeyDown());
				return false;
			}
		}
		return false;
	}

	private static boolean handleLeftClick(LocalPlayer player, ItemStack stack, boolean pressed)
	{
		if (!player.mayBuild())
			return false;

		Item item = stack.getItem();
		HitResult hitResult = Minecraft.getInstance().hitResult;
		HitResult.Type targetType = ClientInputTarget.typeOf(hitResult);
		BlockHitResult target = targetType == HitResult.Type.BLOCK && hitResult instanceof BlockHitResult block
				? block : null;
		if (pressed && item instanceof ItemChiseledArmor armor)
		{
			CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
			if (BitToolSettingsHelper.getArmorMode(nbt) == 0 && target != null)
			{
				PacketRegistration.sendToServer(new PacketSetCollectionBox(player.getYRot(),
						player.isShiftKeyDown(), player.getDirection().getOpposite(), target.getBlockPos(),
						target.getDirection(), target.getLocation()));
				ClientHelper.printChatMessageWithDeletion("Set collection reference area for a "
						+ ItemChiseledArmor.getPartAndScaleText(
								BitToolSettingsHelper.getArmorMovingPart(nbt, armor),
								BitToolSettingsHelper.getArmorScale(nbt)));
				return true;
			}
		}

		if (ItemStackHelper.isBitWrenchStack(stack))
			return pressed;

		boolean armorCollection = item instanceof ItemChiseledArmor
				&& BitToolSettingsHelper.getArmorMode(ItemStackHelper.getNBTOrNew(stack)) == 1;
		if (armorCollection || item instanceof ItemSculptingTool)
			return handleSculptOrArmor(player, stack, target, targetType, pressed, armorCollection);
		if (ItemStackHelper.isModelingToolStack(stack))
			return handleModeling(player, stack, target, targetType, pressed);
		return false;
	}

	private static boolean handleSculptOrArmor(LocalPlayer player, ItemStack stack,
			BlockHitResult target, HitResult.Type targetType, boolean pressed, boolean armor)
	{
		Item item = stack.getItem();
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		boolean drawnMode = armor || BitToolSettingsHelper.getSculptMode(nbt) == 2;
		if (!drawnMode)
			drawnStartPoint = null;
		if (!pressed && (!drawnMode || drawnStartPoint == null))
			return false;

		boolean removeBits = armor || ((ItemSculptingTool) item).removeBits();
		boolean shift = KeyBindingsExtraBitManipulation.SHIFT.isKeyDown();
		if (target == null)
		{
			if (targetType != HitResult.Type.MISS)
				return false;
			if (pressed && shift && removeBits && !armor)
			{
				BitToolSettingsHelper.setBitStack(player, stack, true, null, Configs.sculptSetBitWire);
				if (Configs.sculptSetBitWire.shouldDisplayInChat())
					ClientHelper.printChatMessageWithDeletion("Removing any/all bits");
				return false;
			}
			if (drawnMode)
				drawnStartPoint = null;
			return false;
		}

		if (drawnMode && pressed && drawnStartPoint != null)
			return true;

		BlockPos pos = target.getBlockPos();
		Direction side = target.getDirection();
		Vec3 hit = target.getLocation();
		if ((armor || !shift) && drawnMode && pressed)
		{
			if (armor && !nbt.contains(NBTKeys.ARMOR_HIT))
			{
				ClientHelper.printChatMessageWithDeletion("You must set a bodypart template reference area in 'Template Creation' mode before collecting block copies.");
				return true;
			}
			drawnStartPoint = bitPoint(pos, side, hit, removeBits);
			if (drawnStartPoint != null && armor && player.isShiftKeyDown())
			{
				double amount = BitToolSettingsHelper.areArmorBitsTargeted(nbt) ? Utility.PIXEL_D : 1.0D;
				drawnStartPoint = drawnStartPoint.add(side.getStepX() * amount,
						side.getStepY() * amount, side.getStepZ() * amount);
			}
			if (drawnStartPoint != null)
				player.swing(InteractionHand.MAIN_HAND);
			return true;
		}

		if (shift && !armor)
		{
			boolean selected = selectSculptBit(player, stack, pos, side, hit, removeBits);
			if (drawnMode && !pressed)
				drawnStartPoint = null;
			if (selected)
				player.swing(InteractionHand.MAIN_HAND);
			return true;
		}

		boolean changed = false;
		if (!shift || removeBits || drawnMode)
		{
			if (armor)
			{
				ArmorCollectionData data = new ArmorCollectionData(nbt, (ItemChiseledArmor) item,
						getDrawnArmorCollectionBox(player, nbt, side, pos, hit));
				changed = ItemChiseledArmor.collectArmorBlocks(player, data);
				PacketRegistration.sendToServer(new PacketCollectArmorBlocks(data));
			}
			else
			{
				SculptingData data = new SculptingData(nbt, (ItemSculptingTool) item);
				changed = ((ItemSculptingTool) item).sculptBlocks(stack, player, player.level(),
						pos, side, hit, drawnStartPoint, data);
				PacketRegistration.sendToServer(new PacketSculpt(pos, side, hit, drawnStartPoint, data));
			}
		}
		if (drawnMode && !pressed)
			drawnStartPoint = null;
		if (changed)
			player.swing(InteractionHand.MAIN_HAND);
		return true;
	}

	private static boolean selectSculptBit(LocalPlayer player, ItemStack stack, BlockPos pos,
			Direction side, Vec3 hit, boolean removeBits)
	{
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		IBitLocation bitLoc = api.getBitPos((float) hit.x - pos.getX(), (float) hit.y - pos.getY(),
				(float) hit.z - pos.getZ(), side, pos, false);
		if (bitLoc == null)
			return true;
		try
		{
			IBitAccess access = api.getBitAccess(player.level(), pos);
			IBitBrush bit = access.getBitAt(bitLoc.getBitX(), bitLoc.getBitY(), bitLoc.getBitZ());
			BitToolSettingsHelper.setBitStack(player, stack, removeBits, bit,
					removeBits ? Configs.sculptSetBitWire : Configs.sculptSetBitSpade);
			if ((removeBits ? Configs.sculptSetBitWire : Configs.sculptSetBitSpade).shouldDisplayInChat())
				ClientHelper.printChatMessageWithDeletion((removeBits ? "Removing only " : "Sculpting with ")
						+ BitToolSettingsHelper.getBitName(bit.getItemStack(1)));
			return true;
		}
		catch (CannotBeChiseled ignored)
		{
			return false;
		}
	}

	private static boolean handleModeling(LocalPlayer player, ItemStack stack,
			BlockHitResult target, HitResult.Type targetType, boolean pressed)
	{
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		boolean drawnMode = BitToolSettingsHelper.getModelAreaMode(nbt) == 2;
		if (!drawnMode)
			drawnStartPointModelingTool = null;
		if (!pressed && (!drawnMode || drawnStartPointModelingTool == null))
			return false;
		if (target == null)
		{
			if (drawnMode && targetType == HitResult.Type.MISS)
				drawnStartPointModelingTool = null;
			return false;
		}
		if (drawnMode && pressed && drawnStartPointModelingTool != null)
			return true;

		BlockPos pos = target.getBlockPos();
		Vec3 hit = target.getLocation();
		boolean shift = KeyBindingsExtraBitManipulation.SHIFT.isKeyDown();
		if (!shift && drawnMode && pressed)
		{
			drawnStartPointModelingTool = new Vec3i(pos.getX(), pos.getY(), pos.getZ());
			player.swing(InteractionHand.MAIN_HAND);
			return true;
		}
		if (!shift || drawnMode)
		{
			ModelReadData data = new ModelReadData(nbt);
			boolean changed = BitAreaHelper.readBlockStates(stack, player, player.level(), pos, hit,
					drawnStartPointModelingTool, data);
			PacketRegistration.sendToServer(new PacketReadBlockStates(pos, hit,
					drawnStartPointModelingTool, data));
			if (changed)
				player.swing(InteractionHand.MAIN_HAND);
		}
		else if (pressed)
		{
			player.swing(InteractionHand.MAIN_HAND);
		}
		if (drawnMode && !pressed)
			drawnStartPointModelingTool = null;
		return true;
	}

	private static BlockHitResult blockHit()
	{
		HitResult hit = Minecraft.getInstance().hitResult;
		return ClientInputTarget.typeOf(hit) == HitResult.Type.BLOCK && hit instanceof BlockHitResult block
				? block : null;
	}

	private static void clearInactiveDrawnState(ItemStack stack)
	{
		CompoundTag nbt = ItemStackHelper.getNBT(stack);
		Item item = stack.getItem();
		boolean sculptDraw = item instanceof ItemSculptingTool
				&& BitToolSettingsHelper.getSculptMode(nbt) == 2;
		boolean armorDraw = item instanceof ItemChiseledArmor
				&& BitToolSettingsHelper.getArmorMode(nbt) == 1;
		if (!sculptDraw && !armorDraw)
			drawnStartPoint = null;
		if (!ItemStackHelper.isModelingToolStack(stack)
				|| BitToolSettingsHelper.getModelAreaMode(nbt) != 2)
			drawnStartPointModelingTool = null;
	}

	private static Vec3 bitPoint(BlockPos pos, Direction side, Vec3 hit, boolean removeBits)
	{
		IBitLocation bitLoc = ChiselsAndBitsAPIAccess.apiInstance.getBitPos(
				(float) hit.x - pos.getX(), (float) hit.y - pos.getY(), (float) hit.z - pos.getZ(),
				side, pos, false);
		if (bitLoc == null)
			return null;
		double x = pos.getX() + bitLoc.getBitX() * Utility.PIXEL_D;
		double y = pos.getY() + bitLoc.getBitY() * Utility.PIXEL_D;
		double z = pos.getZ() + bitLoc.getBitZ() * Utility.PIXEL_D;
		return removeBits ? new Vec3(x, y, z) : new Vec3(x, y, z).add(
				side.getStepX() * Utility.PIXEL_D, side.getStepY() * Utility.PIXEL_D,
				side.getStepZ() * Utility.PIXEL_D);
	}

	private static void toggleArmorMode(Player player, ItemStack stack)
	{
		drawnStartPoint = null;
		int mode = BitToolSettingsHelper.cycleData(BitToolSettingsHelper.getArmorMode(
				ItemStackHelper.getNBT(stack)), true, ItemChiseledArmor.MODE_TITLES.length);
		BitToolSettingsHelper.setArmorMode(player, stack, mode, Configs.armorMode);
		if (Configs.armorMode.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getArmorModeText(mode));
	}

	private static void toggleArmorBitsTargeted(Player player, ItemStack stack)
	{
		boolean value = !BitToolSettingsHelper.areArmorBitsTargeted(ItemStackHelper.getNBT(stack));
		BitToolSettingsHelper.setArmorBitsTargeted(player, stack, value, Configs.armorTargetBits);
		if (Configs.armorTargetBits.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getArmorBitsTargetedText(value));
	}

	private static void cycleArmorScale(Player player, ItemStack stack, boolean forward)
	{
		int value = BitToolSettingsHelper.cycleData(BitToolSettingsHelper.getArmorScale(
				ItemStackHelper.getNBT(stack)), forward, ItemChiseledArmor.SCALE_TITLES.length);
		BitToolSettingsHelper.setArmorScale(player, stack, value, Configs.armorScale);
		if (Configs.armorScale.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getArmorScaleText(value));
	}

	private static void cycleArmorMovingPart(Player player, ItemStack stack, boolean forward)
	{
		ItemChiseledArmor armor = (ItemChiseledArmor) stack.getItem();
		int value = BitToolSettingsHelper.getArmorMovingPart(ItemStackHelper.getNBT(stack), armor).getPartIndex();
		value = BitToolSettingsHelper.cycleData(value, forward, armor.MOVING_PART_TITLES.length);
		BitToolSettingsHelper.setArmorMovingPart(player, stack, armor, value);
		if (BitToolSettingsHelper.getArmorMovingPartConfig(armor.armorType).shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(
					BitToolSettingsHelper.getArmorMovingPartText(armor.MOVING_PARTS[value], armor));
	}

	private static void cycleModelAreaMode(Player player, ItemStack stack, boolean forward)
	{
		drawnStartPointModelingTool = null;
		int value = BitToolSettingsHelper.cycleData(BitToolSettingsHelper.getModelAreaMode(
				ItemStackHelper.getNBT(stack)), forward, ItemModelingTool.AREA_MODE_TITLES.length);
		BitToolSettingsHelper.setModelAreaMode(player, stack, value, Configs.modelAreaMode);
		if (Configs.modelAreaMode.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getModelAreaModeText(value));
	}

	private static void cycleModelSnapMode(Player player, ItemStack stack, boolean forward)
	{
		drawnStartPointModelingTool = null;
		int value = BitToolSettingsHelper.cycleData(BitToolSettingsHelper.getModelSnapMode(
				ItemStackHelper.getNBT(stack)), forward, ItemModelingTool.SNAP_MODE_TITLES.length);
		BitToolSettingsHelper.setModelSnapMode(player, stack, value, Configs.modelSnapMode);
		if (Configs.modelSnapMode.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getModelSnapModeText(value));
	}

	private static void toggleModelGuiOpen(Player player, ItemStack stack)
	{
		boolean value = !BitToolSettingsHelper.getModelGuiOpen(ItemStackHelper.getNBT(stack));
		BitToolSettingsHelper.setModelGuiOpen(player, stack, value, Configs.modelGuiOpen);
		if (Configs.modelGuiOpen.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getModelGuiOpenText(value));
	}

	private static void cycleSculptMode(Player player, ItemStack stack, boolean forward)
	{
		drawnStartPoint = null;
		int value = BitToolSettingsHelper.cycleData(BitToolSettingsHelper.getSculptMode(
				ItemStackHelper.getNBT(stack)), forward, ItemSculptingTool.MODE_TITLES.length);
		BitToolSettingsHelper.setSculptMode(player, stack, value, Configs.sculptMode);
		if (Configs.sculptMode.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getSculptModeText(value));
	}

	private static void cycleDirection(Player player, ItemStack stack, boolean forward)
	{
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		ItemSculptingTool tool = (ItemSculptingTool) stack.getItem();
		int direction = BitToolSettingsHelper.getDirection(nbt);
		int shape = BitToolSettingsHelper.getShapeType(nbt, tool.isCurved());
		int rotation = direction / 6;
		direction %= 6;
		if (!(shape == 4 && (forward ? rotation != 1 : rotation != 0))
				&& !(shape == 5 && (forward ? rotation != 3 : rotation != 0)))
		{
			direction = shape == 2 || shape > 3
					? (forward ? DIRECTION_FORWARD[direction] : DIRECTION_BACKWARD[direction])
					: (forward ? AXIS_FORWARD[direction] : AXIS_BACKWARD[direction]);
			rotation = forward ? 0 : shape == 4 ? 1 : 3;
		}
		else
		{
			rotation = shape == 4 ? rotation == 0 ? 1 : 0
					: BitToolSettingsHelper.cycleData(rotation, forward, 4);
		}
		direction += 6 * rotation;
		BitToolSettingsHelper.setDirection(player, stack, direction, Configs.sculptDirection);
		if (Configs.sculptDirection.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(
					BitToolSettingsHelper.getDirectionText(direction, shape == 4 || shape == 5));
	}

	private static void cycleShapeType(Player player, ItemStack stack, ItemSculptingTool tool)
	{
		boolean curved = tool.isCurved();
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		int value = BitToolSettingsHelper.getShapeType(nbt, curved);
		value = curved ? SHAPE_CURVED[value] : SHAPE_FLAT[value];
		BitToolSettingsHelper.setShapeType(player, stack, curved, value,
				curved ? Configs.sculptShapeTypeCurved : Configs.sculptShapeTypeFlat);
		if ((curved ? Configs.sculptShapeTypeCurved : Configs.sculptShapeTypeFlat).shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getShapeTypeText(value));
	}

	private static void toggleBitGridTargeted(Player player, ItemStack stack)
	{
		boolean value = !BitToolSettingsHelper.isBitGridTargeted(ItemStackHelper.getNBT(stack));
		BitToolSettingsHelper.setBitGridTargeted(player, stack, value, Configs.sculptTargetBitGridVertexes);
		if (Configs.sculptTargetBitGridVertexes.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getBitGridTargetedText(value));
	}

	private static void cycleSemiDiameter(Player player, ItemStack stack, boolean forward)
	{
		int value = BitToolSettingsHelper.cycleData(BitToolSettingsHelper.getSemiDiameter(
				ItemStackHelper.getNBT(stack)), forward, Configs.maxSemiDiameter);
		BitToolSettingsHelper.setSemiDiameter(player, stack, value, Configs.sculptSemiDiameter);
		if (Configs.sculptSemiDiameter.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(
					BitToolSettingsHelper.getSemiDiameterText(ItemStackHelper.getNBT(stack), value));
	}

	private static void toggleHollowShape(Player player, ItemStack stack, ItemSculptingTool tool)
	{
		boolean wire = tool.removeBits();
		boolean value = !BitToolSettingsHelper.isHollowShape(ItemStackHelper.getNBT(stack), wire);
		BitToolSettingsHelper.setHollowShape(player, stack, wire, value,
				wire ? Configs.sculptHollowShapeWire : Configs.sculptHollowShapeSpade);
		if ((wire ? Configs.sculptHollowShapeWire : Configs.sculptHollowShapeSpade).shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getHollowShapeText(value));
	}

	private static void toggleOpenEnds(Player player, ItemStack stack)
	{
		boolean value = !BitToolSettingsHelper.areEndsOpen(ItemStackHelper.getNBT(stack));
		BitToolSettingsHelper.setEndsOpen(player, stack, value, Configs.sculptOpenEnds);
		if (Configs.sculptOpenEnds.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getOpenEndsText(value));
	}

	private static void cycleWallThickness(Player player, ItemStack stack, boolean forward)
	{
		int value = BitToolSettingsHelper.cycleData(BitToolSettingsHelper.getWallThickness(
				ItemStackHelper.getNBT(stack)), forward, Configs.maxWallThickness);
		BitToolSettingsHelper.setWallThickness(player, stack, value, Configs.sculptWallThickness);
		if (Configs.sculptWallThickness.shouldDisplayInChat())
			ClientHelper.printChatMessageWithDeletion(BitToolSettingsHelper.getWallThicknessText(value));
	}

	private static boolean suppressVanillaOutline()
	{
		ItemStack stack = ClientHelper.getHeldItemMainhand();
		return ItemStackHelper.isSculptingToolStack(stack)
				&& BitToolSettingsHelper.getSculptMode(ItemStackHelper.getNBT(stack)) == 1;
	}

	private static void extractPreview(LevelExtractionContext context)
	{
		Minecraft minecraft = Minecraft.getInstance();
		LocalPlayer player = minecraft.player;
		if (player == null)
		{
			preview = PreviewSnapshot.EMPTY;
			return;
		}

		PreviewBuilder builder = new PreviewBuilder();
		ItemStack stack = player.getMainHandItem();
		Item item = stack.getItem();
		BlockHitResult target = blockHit();
		if (item instanceof ItemChiseledArmor armor)
			extractArmorPreview(builder, player, stack, armor, target);
		else if (target != null && ItemStackHelper.isBitWrenchStack(stack))
			extractWrenchPreview(builder, context.level(), stack, target);
		else if (target != null && item instanceof ItemSculptingTool tool)
			extractSculptPreview(builder, player, stack, tool, target);
		else if (target != null && ItemStackHelper.isModelingToolStack(stack))
			extractModelPreview(builder, player, stack, target);
		preview = builder.build();
	}

	private static void extractModelPreview(PreviewBuilder builder, Player player,
			ItemStack stack, BlockHitResult target)
	{
		BlockPos pos = target.getBlockPos();
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		ModelingBoxSet boxes = BitAreaHelper.getModelingToolBoxSet(player, pos.getX(), pos.getY(), pos.getZ(),
				target.getLocation(), drawnStartPointModelingTool, true,
				BitToolSettingsHelper.getModelAreaMode(nbt), BitToolSettingsHelper.getModelSnapMode(nbt));
		if (!boxes.isEmpty() && boxes.getBoundingBox() != null)
			builder.box(boxes.getBoundingBox().inflate(BOX_OFFSET), 0x73FFFFFF, 2.0F);
		if (boxes.hasPoint())
			builder.box(boxes.getPoint().inflate(BOX_OFFSET), 0x9BFFFFFF, 2.0F);
	}

	private static void extractArmorPreview(PreviewBuilder builder, Player player, ItemStack stack,
			ItemChiseledArmor armor, BlockHitResult target)
	{
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		if (nbt.contains(NBTKeys.ARMOR_HIT))
		{
			ArmorBodyPartTemplateBoxData stored = new ArmorBodyPartTemplateBoxData(nbt, armor);
			if (stored.getBox() != null)
				builder.bodyTemplate(stored.getBox(), stored.getFacingBox(), 0x9B00FF00);
		}
		if (target == null)
			return;

		if (BitToolSettingsHelper.getArmorMode(nbt) == 0)
		{
			AABB box = ItemChiseledArmor.getBodyPartTemplateBox(player, target.getDirection(),
					target.getBlockPos(), target.getLocation(), BitToolSettingsHelper.getArmorScale(nbt),
					BitToolSettingsHelper.getArmorMovingPart(nbt, armor));
			if (box != null)
				builder.bodyTemplate(box, player.getDirection().getOpposite(), 0x9BFFFFFF);
		}
		else
		{
			builder.box(getDrawnArmorCollectionBox(player, nbt, target.getDirection(),
					target.getBlockPos(), target.getLocation()).inflate(BOX_OFFSET), 0x9B000000, 2.0F);
		}
	}

	private static void extractWrenchPreview(PreviewBuilder builder, ClientLevel level,
			ItemStack stack, BlockHitResult target)
	{
		if (Configs.disableOverlays || !ChiselsAndBitsAPIAccess.apiInstance
				.isBlockChiseled(level, target.getBlockPos()))
			return;

		AABB box = blockShape(level, target.getBlockPos()).inflate(BOX_OFFSET);
		int mode = Math.floorMod(ItemStackHelper.getNBTOrNew(stack).getIntOr(NBTKeys.WRENCH_MODE, 0), 4);
		double time = System.nanoTime() / 1_000_000.0D;
		boolean invert = KeyBindingsExtraBitManipulation.SHIFT.isKeyDown();
		Direction selectedFace = target.getDirection();
		Direction operationDirection = invert ? selectedFace.getOpposite() : selectedFace;
		if (mode == 0)
		{
			double period = Math.max(1, Configs.rotationPeriod);
			double angle = (time % period) / period * 360.0D * (invert ? -1.0D : 1.0D);
			for (Direction face : Direction.values())
			{
				boolean axial = face == selectedFace || face == selectedFace.getOpposite();
				Vec3 travel = planeDirection(face, operationDirection, Minecraft.getInstance().player);
				double faceAngle = axial ? angle : faceAngle(faceFrame(box, face), travel);
				builder.textured(axial ? ARROW_CYCLICAL : ARROW_HEAD,
						faceQuad(box, face, faceAngle, Vec3.ZERO, 1.0D), 0xEFFFFFFF);
			}
		}
		else if (mode == 1)
		{
			double period = Math.max(1, Configs.mirrorPeriod);
			double travel = Configs.mirrorAmplitude * Math.cos(Math.PI * 2.0D * time / period);
			for (Direction face : Direction.values())
			{
				Vec3 axis = planeDirection(face, operationDirection, Minecraft.getInstance().player);
				builder.textured(ARROW_BIDIRECTIONAL,
						faceQuad(box, face, faceAngle(faceFrame(box, face), axis), axis.scale(travel), 1.0D),
						0xEFFFFFFF);
			}
		}
		else if (mode == 2)
		{
			double scalePeriod = Math.max(1, Configs.translationScalePeriod);
			double scalePhase = (time % scalePeriod) / scalePeriod;
			double circleScale = Mth.clamp(invert ? scalePhase : 1.0D - scalePhase, 0.02D, 1.0D);
			List<ArrowSample> samples = translationSamples(time);
			for (Direction face : Direction.values())
			{
				if (face == selectedFace || face == selectedFace.getOpposite())
				{
					builder.textured(CIRCLE, faceQuad(box, face, 0.0D, Vec3.ZERO, circleScale),
							0xEFFFFFFF);
					continue;
				}
				Vec3 travel = planeDirection(face, operationDirection, Minecraft.getInstance().player);
				double angle = faceAngle(faceFrame(box, face), travel);
				for (ArrowSample sample : samples)
				{
					int alpha = Mth.clamp(Math.round(sample.alpha() * 255.0F), 0, 255);
					builder.textured(ARROW_HEAD,
							faceQuad(box, face, angle, travel.scale(sample.distance()), 1.0D),
							alpha << 24 | 0x00FFFFFF);
				}
			}
		}
		else
		{
			for (Direction face : Direction.values())
				builder.textured(INVERSION, faceQuad(box, face,
						face == selectedFace.getOpposite() ? 180.0D : 0.0D, Vec3.ZERO, 1.0D),
						0xEFFFFFFF);
		}
	}

	private static List<ArrowSample> translationSamples(double time)
	{
		double distance = Math.max(0.0D, Configs.translationDistance);
		double period = Math.max(1.0D, Configs.translationMovementPeriod);
		if (distance == 0.0D || period <= 1.0D)
			return List.of(new ArrowSample(0.0D, 1.0F));

		double fade = Mth.clamp(Configs.translationFadeDistance, 0.0D, distance * 0.5D);
		double spacing = Math.max(0.0D, Configs.translationOffsetDistance);
		double timeOffset = spacing == 0.0D ? 0.0D
				: Math.min(period / 3.0D, period * spacing / distance);
		int count = spacing == 0.0D ? 1 : 3;
		List<ArrowSample> result = new ArrayList<>(count);
		for (int index = 0; index < count; index++)
		{
			double amount = ((time + timeOffset * index) % period) / period * distance;
			double alpha = 1.0D;
			if (fade > 0.0D)
			{
				if (amount < fade)
					alpha = amount / fade;
				else if (amount > distance - fade)
					alpha = (distance - amount) / fade;
			}
			result.add(new ArrowSample(amount - distance * 0.5D, (float) Mth.clamp(alpha, 0.0D, 1.0D)));
		}
		return List.copyOf(result);
	}

	private static void extractSculptPreview(PreviewBuilder builder, Player player, ItemStack stack,
			ItemSculptingTool tool, BlockHitResult target)
	{
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		SculptingData data = new SculptingData(nbt, tool);
		if (tool.removeBits() && data.getSculptMode() == 0
				&& !ChiselsAndBitsAPIAccess.apiInstance.canBeChiseled(player.level(), target.getBlockPos()))
			return;
		BlockPos pos = target.getBlockPos();
		Direction side = target.getDirection();
		Vec3 hit = target.getLocation();
		boolean inside = ItemSculptingTool.wasInsideClicked(side, hit, pos);

		IBitLocation bitLoc = ChiselsAndBitsAPIAccess.apiInstance.getBitPos(
				(float) hit.x - pos.getX(), (float) hit.y - pos.getY(), (float) hit.z - pos.getZ(),
				side, pos, false);
		if (bitLoc == null)
			return;

		double x = pos.getX() + bitLoc.getBitX() * Utility.PIXEL_D;
		double y = pos.getY() + bitLoc.getBitY() * Utility.PIXEL_D;
		double z = pos.getZ() + bitLoc.getBitZ() * Utility.PIXEL_D;
		if (!tool.removeBits())
		{
			x += side.getStepX() * Utility.PIXEL_D;
			y += side.getStepY() * Utility.PIXEL_D;
			z += side.getStepZ() * Utility.PIXEL_D;
		}
		if (data.isShapeOffset() && !tool.removeBits())
		{
			double amount = data.getSemiDiameter() * Utility.PIXEL_D;
			x += side.getStepX() * amount;
			y += side.getStepY() * amount;
			z += side.getStepZ() * amount;
		}
		if (data.isBitGridTargeted())
		{
			Vec3 grid = BitAreaHelper.getBitGridOffset(side, inside, (float) hit.x - pos.getX(),
					(float) hit.y - pos.getY(), (float) hit.z - pos.getZ(), tool.removeBits());
			x += grid.x * Utility.PIXEL_D * 0.5D;
			y += grid.y * Utility.PIXEL_D * 0.5D;
			z += grid.z * Utility.PIXEL_D * 0.5D;
		}

		AABB shapeBox;
		boolean drawnMode = data.getSculptMode() == 2;
		boolean drawn = drawnMode && drawnStartPoint != null;
		if (drawn)
		{
			double padding = data.getSemiDiameterPadding() * Utility.PIXEL_D;
			shapeBox = new AABB(Math.min(x, drawnStartPoint.x) - padding,
					Math.min(y, drawnStartPoint.y) - padding, Math.min(z, drawnStartPoint.z) - padding,
					Math.max(x, drawnStartPoint.x) + Utility.PIXEL_D + padding,
					Math.max(y, drawnStartPoint.y) + Utility.PIXEL_D + padding,
					Math.max(z, drawnStartPoint.z) + Utility.PIXEL_D + padding);
		}
		else
		{
			double radius = drawnMode ? 0.0D
					: (data.getSemiDiameter() + data.getSemiDiameterPadding()) * Utility.PIXEL_D;
			Vec3 center = new Vec3(x + Utility.PIXEL_D * 0.5D, y + Utility.PIXEL_D * 0.5D,
					z + Utility.PIXEL_D * 0.5D);
			shapeBox = AABB.ofSize(center, radius * 2.0D + Utility.PIXEL_D,
					radius * 2.0D + Utility.PIXEL_D, radius * 2.0D + Utility.PIXEL_D);
		}
		if (data.getSculptMode() == 0)
		{
			BlockPos clipPos = !tool.removeBits() && !inside ? pos.relative(side) : pos;
			AABB mask = tool.removeBits() ? blockShape(player.level(), clipPos) : new AABB(clipPos);
			shapeBox = clipped(shapeBox, mask);
			if (shapeBox == null)
				return;
		}

		ConfigShapeRenderPair pair = Configs.itemShapeMap.get(tool);
		if (pair == null)
			pair = new ConfigShapeRenderPair(Configs.itemShapes[tool.removeBits() ? 0 : 1],
					Configs.itemShapes[tool.removeBits() ? 2 : 3]);
		addConfiguredBox(builder, shapeBox.inflate(BOX_OFFSET), pair.boundingBox);
		addConfiguredShape(builder, shapeBox, data.getShapeType(), data.getDirection(),
				data.areEndsOpen() && data.isHollowShape(), pair.envelopedShape);
		if (data.isHollowShape())
		{
			double wall = data.getWallThickness() * Utility.PIXEL_D;
			if (wall > 0.0D && !(drawnMode && !drawn)
					&& shapeBox.getXsize() > wall * 2.0D && shapeBox.getYsize() > wall * 2.0D
					&& shapeBox.getZsize() > wall * 2.0D)
				addConfiguredShape(builder, shapeBox.deflate(wall), data.getShapeType(),
						data.getDirection(), data.areEndsOpen(), pair.envelopedShape);
		}
	}

	private static AABB clipped(AABB box, AABB mask)
	{
		double minX = Math.max(box.minX, mask.minX);
		double minY = Math.max(box.minY, mask.minY);
		double minZ = Math.max(box.minZ, mask.minZ);
		double maxX = Math.min(box.maxX, mask.maxX);
		double maxY = Math.min(box.maxY, mask.maxY);
		double maxZ = Math.min(box.maxZ, mask.maxZ);
		return minX < maxX && minY < maxY && minZ < maxZ
				? new AABB(minX, minY, minZ, maxX, maxY, maxZ) : null;
	}

	private static void addConfiguredBox(PreviewBuilder builder, AABB box, ConfigShapeRender config)
	{
		if (config.renderOuterShape)
			builder.box(box, argb(config.red, config.green, config.blue,
					config.outerShapeAlpha), config.lineWidth, false);
		if (config.renderInnerShape)
			builder.box(box, argb(config.red, config.green, config.blue,
					config.innerShapeAlpha), config.lineWidth, true);
	}

	private static void addConfiguredShape(PreviewBuilder builder, AABB box, int shape,
			int direction, boolean open, ConfigShapeRender config)
	{
		if (config.renderOuterShape)
			addShape(builder, box, shape, direction, open,
					argb(config.red, config.green, config.blue, config.outerShapeAlpha),
					config.lineWidth, false);
		if (config.renderInnerShape)
			addShape(builder, box, shape, direction, open,
					argb(config.red, config.green, config.blue, config.innerShapeAlpha),
					config.lineWidth, true);
	}

	private static void addShape(PreviewBuilder builder, AABB box, int shape, int direction,
			boolean open, int color, float width, boolean inner)
	{
		if (shape == 3)
		{
			builder.box(box, color, width, inner);
			return;
		}
		if (shape >= 4)
		{
			Prism prism = new Prism(shape > 4, shape == 4 || shape == 5);
			for (Prism.Segment segment : prism.segments(1.0F, open))
			{
				Vector3f a = segment.from();
				Vector3f b = segment.to();
				builder.line(shapePoint(box, a.x, a.z - 1.0D, a.y, direction),
						shapePoint(box, b.x, b.z - 1.0D, b.y, direction), color, width, inner);
			}
			return;
		}

		int segments = 32;
		if (shape == 0)
		{
			for (int stack = 0; stack <= segments; stack++)
			{
				double latitude = -Math.PI * 0.5D + Math.PI * stack / segments;
				for (int slice = 0; slice < segments; slice++)
				{
					double longitude = Math.PI * 2.0D * slice / segments;
					double nextLongitude = Math.PI * 2.0D * (slice + 1) / segments;
					Vec3 point = spherePoint(box, latitude, longitude, direction);
					if (stack > 0 && stack < segments)
						builder.line(point, spherePoint(box, latitude, nextLongitude, direction),
								color, width, inner);
					if (stack < segments)
					{
						double nextLatitude = -Math.PI * 0.5D + Math.PI * (stack + 1) / segments;
						builder.line(point, spherePoint(box, nextLatitude, longitude, direction),
								color, width, inner);
					}
				}
			}
			return;
		}

		for (int stack = 0; stack <= segments; stack++)
		{
			double height = -1.0D + 2.0D * stack / segments;
			double radius = shape == 2 ? (double) stack / segments : 1.0D;
			for (int slice = 0; slice < segments; slice++)
			{
				double angle = Math.PI * 2.0D * slice / segments;
				double nextAngle = Math.PI * 2.0D * (slice + 1) / segments;
				Vec3 point = shapePoint(box, Math.cos(angle) * radius, height,
						Math.sin(angle) * radius, direction);
				if (radius > 0.0D)
					builder.line(point, shapePoint(box, Math.cos(nextAngle) * radius, height,
							Math.sin(nextAngle) * radius, direction), color, width, inner);
				if (stack < segments)
				{
					double nextRadius = shape == 2 ? (double) (stack + 1) / segments : 1.0D;
					double nextHeight = -1.0D + 2.0D * (stack + 1) / segments;
					builder.line(point, shapePoint(box, Math.cos(angle) * nextRadius, nextHeight,
							Math.sin(angle) * nextRadius, direction), color, width, inner);
				}
			}
		}
		if (!open)
		{
			if (shape == 1)
				addDiskMesh(builder, box, -1.0D, direction, color, width, inner);
			addDiskMesh(builder, box, 1.0D, direction, color, width, inner);
		}
	}

	private static Vec3 spherePoint(AABB box, double latitude, double longitude, int direction)
	{
		double radius = Math.cos(latitude);
		return shapePoint(box, Math.cos(longitude) * radius, Math.sin(latitude),
				Math.sin(longitude) * radius, direction);
	}

	private static void addDiskMesh(PreviewBuilder builder, AABB box, double height, int direction,
			int color, float width, boolean inner)
	{
		int segments = 32;
		for (int ring = 0; ring <= segments; ring++)
		{
			double radius = (double) ring / segments;
			for (int slice = 0; slice < segments; slice++)
			{
				double angle = Math.PI * 2.0D * slice / segments;
				double nextAngle = Math.PI * 2.0D * (slice + 1) / segments;
				Vec3 point = shapePoint(box, Math.cos(angle) * radius, height,
						Math.sin(angle) * radius, direction);
				if (ring > 0)
					builder.line(point, shapePoint(box, Math.cos(nextAngle) * radius, height,
							Math.sin(nextAngle) * radius, direction), color, width, inner);
				if (ring < segments)
				{
					double nextRadius = (double) (ring + 1) / segments;
					builder.line(point, shapePoint(box, Math.cos(angle) * nextRadius, height,
							Math.sin(angle) * nextRadius, direction), color, width, inner);
				}
			}
		}
	}

	private static Vec3 shapePoint(AABB box, double x, double y, double z, int encodedDirection)
	{
		int rotation = Math.floorDiv(encodedDirection, 6);
		double angle = rotation * Math.PI * 0.5D;
		double rotatedX = x * Math.cos(angle) - z * Math.sin(angle);
		double rotatedZ = x * Math.sin(angle) + z * Math.cos(angle);
		Direction direction = Direction.from3DDataValue(Math.floorMod(encodedDirection, 6));
		double worldX;
		double worldY;
		double worldZ;
		switch (direction)
		{
			case UP -> { worldX = rotatedX; worldY = y; worldZ = rotatedZ; }
			case DOWN -> { worldX = rotatedX; worldY = -y; worldZ = -rotatedZ; }
			case NORTH -> { worldX = rotatedX; worldY = rotatedZ; worldZ = -y; }
			case SOUTH -> { worldX = rotatedX; worldY = -rotatedZ; worldZ = y; }
			case WEST -> { worldX = -y; worldY = rotatedX; worldZ = rotatedZ; }
			case EAST -> { worldX = y; worldY = -rotatedX; worldZ = rotatedZ; }
			default -> throw new IllegalStateException("Unexpected direction " + direction);
		}
		Vec3 center = box.getCenter();
		return new Vec3(center.x + worldX * box.getXsize() * 0.5D,
				center.y + worldY * box.getYsize() * 0.5D,
				center.z + worldZ * box.getZsize() * 0.5D);
	}

	private static AABB getDrawnArmorCollectionBox(Player player, CompoundTag nbt,
			Direction side, BlockPos pos, Vec3 hit)
	{
		boolean targetBits = BitToolSettingsHelper.areArmorBitsTargeted(nbt);
		Vec3 current;
		if (targetBits)
		{
			current = bitPoint(pos, side, hit, true);
			if (current == null)
				current = Vec3.atLowerCornerOf(pos);
			if (player.isShiftKeyDown())
				current = current.add(side.getStepX() * Utility.PIXEL_D,
						side.getStepY() * Utility.PIXEL_D, side.getStepZ() * Utility.PIXEL_D);
		}
		else
		{
			current = Vec3.atLowerCornerOf(pos);
			if (player.isShiftKeyDown())
				current = current.add(side.getStepX(), side.getStepY(), side.getStepZ());
		}
		Vec3 start = drawnStartPoint == null ? current : drawnStartPoint;
		if (!targetBits)
			start = new Vec3(Math.floor(start.x), Math.floor(start.y), Math.floor(start.z));
		double unit = targetBits ? Utility.PIXEL_D : 1.0D;
		double minX = Math.min(start.x, current.x);
		double minY = Math.min(start.y, current.y);
		double minZ = Math.min(start.z, current.z);
		double maxX = Math.max(start.x, current.x) + unit;
		double maxY = Math.max(start.y, current.y) + unit;
		double maxZ = Math.max(start.z, current.z) + unit;
		return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
	}

	private static AABB blockShape(Level level, BlockPos pos)
	{
		var shape = level.getBlockState(pos).getShape(level, pos);
		return shape.isEmpty() ? new AABB(pos) : shape.bounds().move(pos);
	}

	private static List<Vec3> faceQuad(AABB box, Direction face, double angleDegrees, double slide)
	{
		FaceFrame frame = faceFrame(box, face);
		return faceQuad(box, face, angleDegrees, frame.u().scale(slide * frame.halfU()), 1.0D);
	}

	private static List<Vec3> faceQuad(AABB box, Direction face, double angleDegrees,
			Vec3 offset, double scale)
	{
		FaceFrame frame = faceFrame(box, face);
		Vec3 center = frame.center().add(offset);
		double halfU = frame.halfU() * scale;
		double halfV = frame.halfV() * scale;
		double angle = Math.toRadians(angleDegrees);
		double cos = Math.cos(angle);
		double sin = Math.sin(angle);
		List<Vec3> result = new ArrayList<>(4);
		for (int index = 0; index < 4; index++)
		{
			double su = index == 0 || index == 3 ? -1.0D : 1.0D;
			double sv = index < 2 ? -1.0D : 1.0D;
			double ru = su * cos - sv * sin;
			double rv = su * sin + sv * cos;
			result.add(center.add(frame.u().scale(ru * halfU)).add(frame.v().scale(rv * halfV)));
		}
		return List.copyOf(result);
	}

	private static FaceFrame faceFrame(AABB box, Direction face)
	{
		Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
		Vec3 center = box.getCenter().add(normal.x * (face.getAxis() == Direction.Axis.X ? box.getXsize() * 0.5D : BOX_OFFSET),
				normal.y * (face.getAxis() == Direction.Axis.Y ? box.getYsize() * 0.5D : BOX_OFFSET),
				normal.z * (face.getAxis() == Direction.Axis.Z ? box.getZsize() * 0.5D : BOX_OFFSET));
		Vec3 u;
		Vec3 v;
		double halfU;
		double halfV;
		if (face.getAxis() == Direction.Axis.Y)
		{
			u = new Vec3(1.0D, 0.0D, 0.0D);
			v = new Vec3(0.0D, 0.0D, 1.0D);
			halfU = box.getXsize() * 0.45D;
			halfV = box.getZsize() * 0.45D;
		}
		else if (face.getAxis() == Direction.Axis.X)
		{
			u = new Vec3(0.0D, 1.0D, 0.0D);
			v = new Vec3(0.0D, 0.0D, 1.0D);
			halfU = box.getYsize() * 0.45D;
			halfV = box.getZsize() * 0.45D;
		}
		else
		{
			u = new Vec3(1.0D, 0.0D, 0.0D);
			v = new Vec3(0.0D, 1.0D, 0.0D);
			halfU = box.getXsize() * 0.45D;
			halfV = box.getYsize() * 0.45D;
		}
		return new FaceFrame(center, u, v, halfU, halfV);
	}

	private static Vec3 planeDirection(Direction face, Direction operation, Player player)
	{
		Vec3 normal = new Vec3(face.getStepX(), face.getStepY(), face.getStepZ());
		Vec3 direction = new Vec3(operation.getStepX(), operation.getStepY(), operation.getStepZ());
		Vec3 projected = direction.subtract(normal.scale(direction.dot(normal)));
		if (projected.lengthSqr() < 1.0E-9D)
		{
			Direction fallback = face.getAxis() == Direction.Axis.Y && player != null
					? player.getDirection() : Direction.UP;
			direction = new Vec3(fallback.getStepX(), fallback.getStepY(), fallback.getStepZ());
			projected = direction.subtract(normal.scale(direction.dot(normal)));
		}
		if (projected.lengthSqr() < 1.0E-9D)
			projected = faceFrame(new AABB(0.0D, 0.0D, 0.0D, 1.0D, 1.0D, 1.0D), face).u();
		return projected.normalize();
	}

	private static double faceAngle(FaceFrame frame, Vec3 direction)
	{
		return Math.toDegrees(Math.atan2(direction.dot(frame.v()), direction.dot(frame.u())));
	}

	private static int argb(float red, float green, float blue, float alpha)
	{
		int a = Mth.clamp(Math.round(alpha * 255.0F), 0, 255);
		int r = Mth.clamp(Math.round(red * 255.0F), 0, 255);
		int g = Mth.clamp(Math.round(green * 255.0F), 0, 255);
		int b = Mth.clamp(Math.round(blue * 255.0F), 0, 255);
		return a << 24 | r << 16 | g << 8 | b;
	}

	private static void submitLines(LevelRenderContext context)
	{
		PreviewSnapshot snapshot = preview;
		if (snapshot.outerLines().isEmpty() && snapshot.innerLines().isEmpty())
			return;
		PoseStack poses = context.poseStack();
		Vec3 camera = context.levelState().cameraRenderState.pos;
		poses.pushPose();
		poses.translate(-camera.x, -camera.y, -camera.z);
		if (!snapshot.outerLines().isEmpty())
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.lines(),
					(pose, vertices) -> snapshot.outerLines().forEach(line -> emitLine(pose, vertices, line)));
		if (!snapshot.innerLines().isEmpty())
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.linesTranslucent(),
					(pose, vertices) -> snapshot.innerLines().forEach(line -> emitLine(pose, vertices, line)));
		poses.popPose();
	}

	private static void submitSurfaces(LevelRenderContext context)
	{
		PreviewSnapshot snapshot = preview;
		if (snapshot.quads().isEmpty() && snapshot.texturedQuads().isEmpty())
			return;
		PoseStack poses = context.poseStack();
		Vec3 camera = context.levelState().cameraRenderState.pos;
		poses.pushPose();
		poses.translate(-camera.x, -camera.y, -camera.z);
		if (!snapshot.quads().isEmpty())
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.debugQuads(),
					(pose, vertices) -> snapshot.quads().forEach(quad -> emitQuad(pose, vertices, quad)));
		for (Map.Entry<Identifier, List<TexturedQuad>> entry : snapshot.texturedQuads().entrySet())
			context.submitNodeCollector().submitCustomGeometry(poses, RenderTypes.entityTranslucent(entry.getKey()),
					(pose, vertices) -> entry.getValue().forEach(quad -> emitTexturedQuad(pose, vertices, quad)));
		poses.popPose();
	}

	private static void emitLine(PoseStack.Pose pose, VertexConsumer vertices, Line line)
	{
		Vec3 normal = line.to().subtract(line.from()).normalize();
		vertices.addVertex(pose, (float) line.from().x, (float) line.from().y, (float) line.from().z)
				.setColor(line.color()).setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z)
				.setLineWidth(line.width());
		vertices.addVertex(pose, (float) line.to().x, (float) line.to().y, (float) line.to().z)
				.setColor(line.color()).setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z)
				.setLineWidth(line.width());
	}

	private static void emitQuad(PoseStack.Pose pose, VertexConsumer vertices, Quad quad)
	{
		for (Vec3 point : quad.points())
			vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(quad.color());
		for (int index = quad.points().size() - 1; index >= 0; index--)
		{
			Vec3 point = quad.points().get(index);
			vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(quad.color());
		}
	}

	private static void emitTexturedQuad(PoseStack.Pose pose, VertexConsumer vertices, TexturedQuad quad)
	{
		Vec3 normal = quad.points().get(1).subtract(quad.points().get(0))
				.cross(quad.points().get(3).subtract(quad.points().get(0))).normalize();
		float[][] uv = {{0.0F, 0.0F}, {1.0F, 0.0F}, {1.0F, 1.0F}, {0.0F, 1.0F}};
		for (int index = 0; index < 4; index++)
			emitTexturedVertex(pose, vertices, quad.points().get(index), quad.color(), uv[index], normal);
		for (int index = 3; index >= 0; index--)
			emitTexturedVertex(pose, vertices, quad.points().get(index), quad.color(), uv[index], normal.scale(-1.0D));
	}

	private static void emitTexturedVertex(PoseStack.Pose pose, VertexConsumer vertices, Vec3 point,
			int color, float[] uv, Vec3 normal)
	{
		vertices.addVertex(pose, (float) point.x, (float) point.y, (float) point.z).setColor(color)
				.setUv(uv[0], uv[1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(FULL_BRIGHT)
				.setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
	}

	private record Line(Vec3 from, Vec3 to, int color, float width) {}
	private record Quad(List<Vec3> points, int color) {}
	private record TexturedQuad(List<Vec3> points, int color) {}
	private record FaceFrame(Vec3 center, Vec3 u, Vec3 v, double halfU, double halfV) {}
	private record ArrowSample(double distance, float alpha) {}

	private record PreviewSnapshot(List<Line> outerLines, List<Line> innerLines, List<Quad> quads,
			Map<Identifier, List<TexturedQuad>> texturedQuads)
	{
		private static final PreviewSnapshot EMPTY = new PreviewSnapshot(
				List.of(), List.of(), List.of(), Map.of());
	}

	private static final class PreviewBuilder
	{
		private final List<Line> outerLines = new ArrayList<>();
		private final List<Line> innerLines = new ArrayList<>();
		private final List<Quad> quads = new ArrayList<>();
		private final Map<Identifier, List<TexturedQuad>> texturedQuads = new HashMap<>();

		void line(Vec3 from, Vec3 to, int color, float width)
		{
			line(from, to, color, width, false);
		}

		void line(Vec3 from, Vec3 to, int color, float width, boolean inner)
		{
			if (from != null && to != null && from.distanceToSqr(to) > 1.0E-12D)
				(inner ? innerLines : outerLines).add(new Line(from, to, color, width));
		}

		void box(AABB box, int color, float width)
		{
			box(box, color, width, false);
			box(box, color & 0x00FFFFFF | 0x1C000000, width, true);
		}

		void box(AABB box, int color, float width, boolean inner)
		{
			Vec3 p000 = new Vec3(box.minX, box.minY, box.minZ);
			Vec3 p100 = new Vec3(box.maxX, box.minY, box.minZ);
			Vec3 p010 = new Vec3(box.minX, box.maxY, box.minZ);
			Vec3 p110 = new Vec3(box.maxX, box.maxY, box.minZ);
			Vec3 p001 = new Vec3(box.minX, box.minY, box.maxZ);
			Vec3 p101 = new Vec3(box.maxX, box.minY, box.maxZ);
			Vec3 p011 = new Vec3(box.minX, box.maxY, box.maxZ);
			Vec3 p111 = new Vec3(box.maxX, box.maxY, box.maxZ);
			line(p000, p100, color, width, inner); line(p100, p110, color, width, inner);
			line(p110, p010, color, width, inner); line(p010, p000, color, width, inner);
			line(p001, p101, color, width, inner); line(p101, p111, color, width, inner);
			line(p111, p011, color, width, inner); line(p011, p001, color, width, inner);
			line(p000, p001, color, width, inner); line(p100, p101, color, width, inner);
			line(p010, p011, color, width, inner); line(p110, p111, color, width, inner);
		}

		void bodyTemplate(AABB source, Direction front, int lineColor)
		{
			AABB box = source.inflate(BOX_OFFSET);
			box(box, lineColor, 2.0F);
			for (Direction face : Direction.values())
				quads.add(new Quad(faceQuad(box, face, 0.0D, 0.0D),
						face == front ? 0x800000FF : 0x80FFFFFF));
		}

		void textured(Identifier texture, List<Vec3> points, int color)
		{
			texturedQuads.computeIfAbsent(texture, ignored -> new ArrayList<>())
					.add(new TexturedQuad(points, color));
		}

		PreviewSnapshot build()
		{
			if (outerLines.isEmpty() && innerLines.isEmpty()
					&& quads.isEmpty() && texturedQuads.isEmpty())
				return PreviewSnapshot.EMPTY;
			Map<Identifier, List<TexturedQuad>> textures = new HashMap<>();
			texturedQuads.forEach((texture, values) -> textures.put(texture, List.copyOf(values)));
			return new PreviewSnapshot(List.copyOf(outerLines), List.copyOf(innerLines),
					List.copyOf(quads), Map.copyOf(textures));
		}
	}
}
