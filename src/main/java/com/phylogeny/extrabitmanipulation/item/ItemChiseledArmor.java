package com.phylogeny.extrabitmanipulation.item;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.armor.ArmorItem;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.GlOperation;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.helper.BitAreaHelper;
import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ArmorBodyPartTemplateData;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ArmorCollectionData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.BlocksExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.packet.PacketCreateBodyPartTemplate;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import mod.chiselsandbits.api.APIExceptions.CannotBeChiseled;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.APIExceptions.SpaceOccupied;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IBitLocation;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.ItemType;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.item.v1.FabricItem;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.equipment.ArmorMaterial;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ItemChiseledArmor extends Item implements FabricItem
{
	public static final String[] MODE_TITLES = new String[]{"Template Creation", "Block Collection"};
	public static final String[] SCALE_TITLES = new String[]{"1:1", "1:2", "1:4"};
	public final ArmorMovingPart[] MOVING_PARTS;
	public final String[] MOVING_PART_TITLES;
	public final ArmorType armorType;
	private final ArmorMaterial armorMaterial;
	private final Identifier itemModelLocation;
	
	public ItemChiseledArmor(String name, ArmorMaterial material, ArmorType armorType, ArmorMovingPart... movingParts)
	{
		super(ItemsExtraBitManipulation.properties(name).humanoidArmor(material, armorType.getVanillaType()));
		this.armorType = armorType;
		this.armorMaterial = material;
		this.itemModelLocation = ExtraBitManipulation.id("item/" + name + "_default");
		MOVING_PARTS = movingParts;
		MOVING_PART_TITLES = new String[MOVING_PARTS.length];
		for (int i = 0; i < MOVING_PARTS.length; i++)
			MOVING_PART_TITLES[i] = MOVING_PARTS[i].getName();
	}
	
	public ArmorMaterial getArmorMaterial()
	{
		return armorMaterial;
	}
	
	@Environment(EnvType.CLIENT)
	public Identifier initItemModelLocation()
	{
		return itemModelLocation;
	}
	
	@Environment(EnvType.CLIENT)
	public Identifier getItemModelLocation()
	{
		return itemModelLocation;
	}
	
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged)
	{
		CompoundTag oldTag = ItemStackHelper.getNBT(oldStack);
		CompoundTag newTag = ItemStackHelper.getNBT(newStack);
		return slotChanged || (oldTag == null) != (newTag == null) || (oldTag != null && newTag != null
				&& !ItemStackHelper.getArmorData(oldTag).equals(ItemStackHelper.getArmorData(newTag)));
	}

	@Override
	public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack)
	{
		return shouldCauseReequipAnimation(oldStack, newStack, false);
	}
	
	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		Player player = context.getPlayer();
		Level level = context.getLevel();
		if (player != null && level.isClientSide())
		{
			BlockPos pos = context.getClickedPos();
			Direction facing = context.getClickedFace();
			Vec3 hit = context.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
			ArmorBodyPartTemplateData templateData = new ArmorBodyPartTemplateData(ItemStackHelper.getNBTOrNew(context.getItemInHand()), this);
			if (createBodyPartTemplate(player, level, pos, facing, hit, templateData) == InteractionResult.SUCCESS)
				PacketRegistration.sendToServer(new PacketCreateBodyPartTemplate(pos, facing, hit, templateData));
		}
		return InteractionResult.SUCCESS;
	}
	
	public static InteractionResult createBodyPartTemplate(Player player, Level level, BlockPos pos,
			Direction facing, Vec3 hit, ArmorBodyPartTemplateData templateData)
	{
		ItemStack heldStack = player.getMainHandItem();
		if (!isValidTemplateRequest(player, heldStack, pos, hit, templateData))
			return InteractionResult.FAIL;

		CompoundTag nbt = ItemStackHelper.getNBTOrNew(heldStack);
		if (templateData.getMode() != 0)
			return InteractionResult.PASS;
		
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		IBitBrush bitBodyPartTemplate;
		try
		{
			bitBodyPartTemplate = api.createBrushFromState(BlocksExtraBitManipulation.bodyPartTemplate.defaultBlockState());
		}
		catch (InvalidBitItem e)
		{
			return InteractionResult.FAIL;
		}
		ItemStack bitStack = bitBodyPartTemplate.getItemStack(1);
		hit = hit.add(pos.getX(), pos.getY(), pos.getZ());
		AABB box = getBodyPartTemplateBox(player, facing, pos, hit, templateData.getScale(), templateData.getMovingPart());
		if (box == null)
			return InteractionResult.FAIL;
		boolean creativeMode = player.getAbilities().instabuild;
		if (!creativeMode)
		{
			int bitsMissing = (int) (Math.round((box.maxX - box.minX) / Utility.PIXEL_D) * Math.round((box.maxY - box.minY) / Utility.PIXEL_D)
					* Math.round((box.maxZ - box.minZ) / Utility.PIXEL_D)) - BitInventoryHelper.countInventoryBits(api, player, bitStack.copy())
					- BitInventoryHelper.countInventoryBlocks(player, BlocksExtraBitManipulation.bodyPartTemplate) * 4096;
			if (bitsMissing > 0)
			{
				if (level.isClientSide())
					ClientHelper.printChatMessageWithDeletion("There are insufficient Bodypart Template blocks/bits in your inventory. Obtain " + bitsMissing
							+ " Bodypart Template bits or blocks worth of bits (1 block = 4096 bits).");
				
				return InteractionResult.FAIL;
			}
		}
		int bitsPlaced = 0;
		AABB boxBlocks = new AABB(Math.floor(box.minX), Math.floor(box.minY), Math.floor(box.minZ),
				Math.ceil(box.maxX), Math.ceil(box.maxY), Math.ceil(box.maxZ));
		try
		{
			api.beginUndoGroup(player);
			for (int i = (int) boxBlocks.minX; i <= boxBlocks.maxX; i++)
			{
				for (int j = (int) boxBlocks.minY; j <= boxBlocks.maxY; j++)
				{
					for (int k = (int) boxBlocks.minZ; k <= boxBlocks.maxZ; k++)
						bitsPlaced = placeBodyPartTemplateBits(level, new BlockPos(i, j, k), api, box, bitBodyPartTemplate, bitsPlaced);
				}
			}
		}
		finally
		{
			api.endUndoGroup(player);
			if (!level.isClientSide() && !creativeMode)
			{
				bitsPlaced = BitInventoryHelper.removeOrAddInventoryBits(api, player, bitStack.copy(), bitsPlaced, false);
				BitInventoryHelper.removeBitsFromBlocks(api, player, bitStack, BlocksExtraBitManipulation.bodyPartTemplate, bitsPlaced);
				player.containerMenu.broadcastChanges();
			}
			if (bitsPlaced > 0)
			{
				ItemSculptingTool.playPlacementSound(player, level, pos, 1.0F);
				if (level.isClientSide())
					ClientHelper.printChatMessageWithDeletion("Created a " + getPartAndScaleText(templateData.getMovingPart(), templateData.getScale()) +
							" and set collection reference area" );
			}
		}
		if (!level.isClientSide())
		{
			writeCollectionBoxToNBT(nbt, player.getYRot(), player.isShiftKeyDown(), player.getDirection().getOpposite(), pos, facing, hit);
			ItemStackHelper.setNBT(heldStack, nbt);
		}
		return bitsPlaced > 0 ? InteractionResult.SUCCESS : InteractionResult.FAIL;
	}

	private static boolean isValidTemplateRequest(Player player, ItemStack stack, BlockPos pos, Vec3 hit,
			ArmorBodyPartTemplateData templateData)
	{
		if (!(stack.getItem() instanceof ItemChiseledArmor armor) || !player.isWithinBlockInteractionRange(pos, 1))
			return false;
		if (!Double.isFinite(hit.x) || !Double.isFinite(hit.y) || !Double.isFinite(hit.z)
				|| hit.x < -1.0E-6 || hit.x > 1.000001 || hit.y < -1.0E-6 || hit.y > 1.000001
				|| hit.z < -1.0E-6 || hit.z > 1.000001 || templateData.getScale() < 0 || templateData.getScale() >= SCALE_TITLES.length)
			return false;
		for (ArmorMovingPart part : armor.MOVING_PARTS)
			if (part == templateData.getMovingPart())
				return true;
		return false;
	}
	
	public static String getPartAndScaleText(ArmorMovingPart part, int scale)
	{
		return SCALE_TITLES[scale] + " scale " + part.getBodyPartTemplate().getName().toLowerCase(Locale.ROOT) + " template";
	}
	
	public static void writeCollectionBoxToNBT(CompoundTag nbt, float playerYaw, boolean useBitGrid,
			Direction facingBox, BlockPos pos, Direction facingPlacement, Vec3 hit)
	{
		BitAreaHelper.writeFacingToNBT(facingBox, nbt, NBTKeys.ARMOR_FACING_BOX);
		BitAreaHelper.writeFacingToNBT(facingPlacement, nbt, NBTKeys.ARMOR_FACING_PLACEMENT);
		BitAreaHelper.writeBlockPosToNBT(pos, nbt, NBTKeys.ARMOR_POS);
		BitAreaHelper.writeVecToNBT(hit, nbt, NBTKeys.ARMOR_HIT);
		nbt.putFloat(NBTKeys.ARMOR_YAW_PLAYER, playerYaw);
		nbt.putBoolean(NBTKeys.ARMOR_USE_BIT_GRID, useBitGrid);
	}
	
	private static int placeBodyPartTemplateBits(Level level, BlockPos pos, IChiselAndBitsAPI api, AABB box, IBitBrush bitBodyPartTemplate, int bitsPlaced)
	{
		IBitAccess bitAccess;
		try
		{
			bitAccess = api.getBitAccess(level, pos);
		}
		catch (CannotBeChiseled e)
		{
			return bitsPlaced;
		}
		for (int i = 0; i < 16; i++)
		{
			for (int j = 0; j < 16; j++)
			{
				for (int k = 0; k < 16; k++)
				{
					IBitBrush bit = bitAccess.getBitAt(i, j, k);
					if (!bit.isAir())
						continue;
					
					double x = pos.getX() + i * Utility.PIXEL_D + 0.5 * Utility.PIXEL_D;
					double y = pos.getY() + j * Utility.PIXEL_D + 0.5 * Utility.PIXEL_D;
					double z = pos.getZ() + k * Utility.PIXEL_D + 0.5 * Utility.PIXEL_D;
					if (x < box.minX || x > box.maxX || y < box.minY || y > box.maxY || z < box.minZ || z > box.maxZ)
						continue;
					
					try
					{
						bitAccess.setBitAt(i, j, k, bitBodyPartTemplate);
						bitsPlaced++;
					}
					catch (SpaceOccupied e) {}
				}
			}
		}
		bitAccess.commitChanges(true);
		return bitsPlaced;
	}
	
	public static AABB getBodyPartTemplateBox(Player player, Direction facingPlacement, BlockPos pos, Vec3 hit, int scale, ArmorMovingPart part)
	{
		return getBodyPartTemplateBox(player.getYRot(), player.isShiftKeyDown(), player.getDirection(), facingPlacement, pos, hit, scale, part);
	}
	
	public static AABB getBodyPartTemplateBox(float playerYaw, boolean useBitGrid, Direction facingBox,
			Direction facingPlacement, BlockPos pos, Vec3 hit, int scale, ArmorMovingPart part)
	{
		scale = (int) Math.pow(2, scale);
		BodyPartTemplate bodyPart = part.getBodyPartTemplate();
		boolean isHead = bodyPart == BodyPartTemplate.HEAD;
		double semiDiameterX = (bodyPart == BodyPartTemplate.LIMB ? 2 : 4) * scale * Utility.PIXEL_D;
		double semiDiameterY = (isHead ? 4 : 6) * scale * Utility.PIXEL_D;
		double semiDiameterZ = (isHead ? 4 : 2) * scale * Utility.PIXEL_D;
		if (facingBox.getAxis() == Axis.X)
		{
			double tempX = semiDiameterX;
			semiDiameterX = semiDiameterZ;
			semiDiameterZ = tempX;
		}
		int offsetX = facingPlacement.getStepX();
		int offsetY = facingPlacement.getStepY();
		int offsetZ = facingPlacement.getStepZ();
		double x2, y2, z2;
		AABB box = null;
		if (useBitGrid)
		{
			float hitX = (float) hit.x - pos.getX();
			float hitY = (float) hit.y - pos.getY();
			float hitZ = (float) hit.z - pos.getZ();
			IBitLocation bitLoc = ChiselsAndBitsAPIAccess.apiInstance.getBitPos(hitX, hitY, hitZ, facingPlacement, pos, false);
			if (bitLoc != null)
			{
				x2 = bitLoc.getBitX() * Utility.PIXEL_D;
				y2 = bitLoc.getBitY() * Utility.PIXEL_D;
				z2 = bitLoc.getBitZ() * Utility.PIXEL_D;
				double offset = facingPlacement.getAxisDirection() == AxisDirection.POSITIVE ? Utility.PIXEL_D : 0;
				box = new AABB(x2 - semiDiameterX, y2 - semiDiameterY, z2 - semiDiameterZ, x2 + semiDiameterX, y2 + semiDiameterY,
						z2 + semiDiameterZ).move((semiDiameterX + offset) * offsetX, (semiDiameterY + offset) * offsetY,
							(semiDiameterZ + offset) * offsetZ).move(pos);
			}
		}
		else
		{
			x2 = pos.getX() + 0.5;
			y2 = pos.getY() + 0.5;
			z2 = pos.getZ() + 0.5;
			box = new AABB(x2 - semiDiameterX, y2 - semiDiameterY, z2 - semiDiameterZ, x2 + semiDiameterX, y2 + semiDiameterY,
					z2 + semiDiameterZ).move(0, (semiDiameterY - 0.5) * (offsetY != 0 ? offsetY : 1), 0).move(offsetX, offsetY,offsetZ);
			if (scale == 4 && bodyPart != BodyPartTemplate.LIMB)
			{
				if (facingBox.getAxis() != Axis.X || isHead)
					box = box.move((facingPlacement.getAxis() == Axis.X ? (facingPlacement.getAxisDirection() == AxisDirection.POSITIVE)
							: (playerYaw % 360 > (playerYaw > 0 ? 180 : -180))) ? 0.5 : -0.5, 0, 0);
				if (facingBox.getAxis() == Axis.X || isHead)
					box = box.move(0, 0, (facingPlacement.getAxis() == Axis.Z ? (facingPlacement.getAxisDirection() == AxisDirection.POSITIVE)
							: ((playerYaw - 90) % 360 > (playerYaw > 90 ? 180 : -180))) ? 0.5 : -0.5);
			}																																																			
		}
		return box; 
	}
	
	public static boolean collectArmorBlocks(Player player, ArmorCollectionData collectionData)
	{
		ItemStack stack = player.getMainHandItem();
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		DataChiseledArmorPiece armorPiece = new DataChiseledArmorPiece(nbt, ((ItemChiseledArmor) stack.getItem()).armorType);
		Level level = player.level();
		AABB boxCollection = collectionData.getCollectionBox();
		AABB boxBlocks = new AABB(Math.floor(boxCollection.minX), Math.floor(boxCollection.minY), Math.floor(boxCollection.minZ),
				Math.ceil(boxCollection.maxX), Math.ceil(boxCollection.maxY), Math.ceil(boxCollection.maxZ));
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		ArmorMovingPart movingPart = collectionData.getMovingPart();
		Direction facingBox = collectionData.getFacing();
		Vec3 originBox = collectionData.getOriginBodyPart();
		float scale = 1 / (float) Math.pow(2, collectionData.getScale());
		int blocksCollected = 0;
		for (int i = (int) boxBlocks.minX; i <= boxBlocks.maxX; i++)
		{
			for (int j = (int) boxBlocks.minY; j <= boxBlocks.maxY; j++)
			{
				for (int k = (int) boxBlocks.minZ; k <= boxBlocks.maxZ; k++)
				{
					blocksCollected = collectBits(level, new BlockPos(i, j, k), api, boxCollection,
							facingBox, originBox, scale, armorPiece, movingPart, blocksCollected);
				}
			}
		}
		if (blocksCollected > 0)
		{
			if (level.isClientSide())
			{
				ClientHelper.printChatMessageWithDeletion("Imported " + blocksCollected + " block cop" + (blocksCollected > 1 ? "ies" : "y") +
						" at " + SCALE_TITLES[collectionData.getScale()] + " scale into the "
						+ collectionData.getMovingPart().getName().toLowerCase(Locale.ROOT));
			}
			else
			{
				armorPiece.saveToNBT(nbt);
				ItemStackHelper.setNBT(stack, nbt);
				player.containerMenu.broadcastChanges();
			}
		}
		return blocksCollected > 0;
	}
	
	private static int collectBits(Level level, BlockPos pos, IChiselAndBitsAPI api, AABB boxCollection, Direction facingBox,
			Vec3 originBox, float scale, DataChiseledArmorPiece armorPiece, ArmorMovingPart movingPart, int blocksCollected)
	{
		IBitAccess bitAccess;
		try
		{
			bitAccess = api.getBitAccess(level, pos);
		}
		catch (CannotBeChiseled e)
		{
			return blocksCollected;
		}
		IBitAccess bitAccessNew = api.createBitItem(ItemStack.EMPTY);
		if (bitAccessNew == null)
			return blocksCollected;
		
		boolean bitsCollected = false;
		for (int i = 0; i < 16; i++)
		{
			for (int j = 0; j < 16; j++)
			{
				for (int k = 0; k < 16; k++)
				{
					IBitBrush bit = bitAccess.getBitAt(i, j, k);
					if (bit.isAir() || bit.getState() == BlocksExtraBitManipulation.bodyPartTemplate.defaultBlockState())
						continue;
					
					double x = pos.getX() + i * Utility.PIXEL_D + 0.5 * Utility.PIXEL_D;
					double y = pos.getY() + j * Utility.PIXEL_D + 0.5 * Utility.PIXEL_D;
					double z = pos.getZ() + k * Utility.PIXEL_D + 0.5 * Utility.PIXEL_D;
					if (x < boxCollection.minX || x > boxCollection.maxX || y < boxCollection.minY
							|| y > boxCollection.maxY || z < boxCollection.minZ || z > boxCollection.maxZ)
						continue;
					
					try
					{
						if (!level.isClientSide())
							bitAccessNew.setBitAt(i, j, k, bit);
						
						bitsCollected = true;
					}
					catch (SpaceOccupied e) {}
				}
			}
		}
		if (!level.isClientSide() && bitsCollected)
		{
			ArmorItem armorItem = new ArmorItem(bitAccessNew.getBitsAsItem(null, ItemType.CHISELED_BLOCK, false));
			if (facingBox != Direction.NORTH)
				armorItem.addGlOperation(GlOperation.createRotation((facingBox.toYRot() + 180) % 360, 0, 1, 0));
			
			if (scale != 1)
				armorItem.addGlOperation(GlOperation.createScale(scale, scale, scale));
			
			AABB box = new AABB(pos);
			float x = (float) (box.minX - originBox.x);
			float y = (float) (box.minY - originBox.y);
			float z = (float) (box.minZ - originBox.z);
			if (x != 0 || y != 0 || z != 0)
				armorItem.addGlOperation(GlOperation.createTranslation(x, y, z));
			
			armorPiece.addItemToPart(movingPart.getPartIndex(), armorItem);
		}
		if (bitsCollected)
			blocksCollected++;
		
		return blocksCollected;
	}
	
	@Override
	@Environment(EnvType.CLIENT)
	@SuppressWarnings("deprecation")
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> builder, TooltipFlag flag)
	{
		List<String> tooltip = new ArrayList<>();
		boolean shiftDown = Minecraft.getInstance().hasShiftDown();
		boolean ctrlDown = Minecraft.getInstance().hasControlDown();
		ItemBitToolBase.addColorInformation(tooltip, shiftDown);
		CompoundTag nbt = ItemStackHelper.getNBT(stack);
		int mode = BitToolSettingsHelper.getArmorMode(nbt);
		boolean targetBits = BitToolSettingsHelper.areArmorBitsTargeted(nbt);
		if (shiftDown)
		{
			tooltip.add(ItemBitToolBase.colorSettingText(BitToolSettingsHelper.getArmorModeText(mode), Configs.armorMode));
			tooltip.add(ItemBitToolBase.colorSettingText(BitToolSettingsHelper.getArmorScaleText(nbt), Configs.armorScale));
			tooltip.add(ItemBitToolBase.colorSettingText(BitToolSettingsHelper.getArmorBitsTargetedText(targetBits), Configs.armorTargetBits));
		}
		if (!ctrlDown || shiftDown)
		{
			tooltip.add(ItemBitToolBase.colorSettingText(BitToolSettingsHelper.getArmorMovingPartText(nbt, this),
					BitToolSettingsHelper.getArmorMovingPartConfig(armorType)));
		}
		if (!shiftDown && !ctrlDown)
		{
			ItemBitToolBase.addKeyInformation(tooltip, true);
		}
		else if (!shiftDown && mode == 1)
		{
			String target = targetBits ? "bit" : "block";
			tooltip.add("Left click a " + target + ", drag to another ");
			tooltip.add("    " + target + ", then release to import copies");
			if (targetBits)
			{
				tooltip.add("    of all intersecting bits into the");
				tooltip.add("    selected moving part as blocks.");
			}
			else
			{
				tooltip.add("    of all intersecting blocks into the");
				tooltip.add("    selected moving part.");
			}
		}
		else if (!shiftDown)
		{
			tooltip.add("Left click a block to set the collection");
			tooltip.add("    reference area for the bodypart");
			tooltip.add("    template of the selected moving part.");
			tooltip.add("    (sneaking will allow the area to be");
			tooltip.add("    placed outside of the block grid)");
		}
		if (!shiftDown && ctrlDown && mode == 0)
		{
			tooltip.add("Right click to do so and fill that area");
			tooltip.add("    with bits of bodypart template blocks.");
		}
		if (!shiftDown && ctrlDown)
		{
			tooltip.add("");
			String controlText = ItemBitToolBase.getColoredKeyBindText(KeyBindingsExtraBitManipulation.CONTROL);
			if (KeyBindingsExtraBitManipulation.OPEN_BIT_MAPPING_GUI.getKeyBinding().isDefault())
			{
				tooltip.add(controlText + " right click to toggle mode.");
			}
			else
			{
				tooltip.add(controlText + " right click or press " + KeyBindingsExtraBitManipulation.OPEN_BIT_MAPPING_GUI.getText());
				tooltip.add("    to open mapping/preview GUI.");
			}
			tooltip.add(controlText + " mouse wheel to cycle scale.");
			tooltip.add("");
			String altText = ItemBitToolBase.getColoredKeyBindText(KeyBindingsExtraBitManipulation.ALT);
			tooltip.add(altText + " right click to toggle collection");
			tooltip.add("     target between bits & blocks.");
			tooltip.add(altText + " mouse wheel to cycle moving part.");
			ItemBitToolBase.addKeybindReminders(tooltip, KeyBindingsExtraBitManipulation.SHIFT, KeyBindingsExtraBitManipulation.CONTROL);
		}
		tooltip.forEach(line -> builder.accept(Component.literal(line)));
	}
	
	public static enum ArmorType
	{
		HELMET("Helmet", net.minecraft.world.item.equipment.ArmorType.HELMET, 1),
		CHESTPLATE("Chestplate", net.minecraft.world.item.equipment.ArmorType.CHESTPLATE, 3),
		LEGGINGS("Leggings", net.minecraft.world.item.equipment.ArmorType.LEGGINGS, 3),
		BOOTS("Boots", net.minecraft.world.item.equipment.ArmorType.BOOTS, 2);
		
		private final String name;
		private final int movingpartCount;
		private final net.minecraft.world.item.equipment.ArmorType vanillaType;
		private ItemStack iconStack = ItemStack.EMPTY;
		
		private ArmorType(String name, net.minecraft.world.item.equipment.ArmorType vanillaType, int movingpartCount)
		{
			this.name = name;
			this.movingpartCount = movingpartCount;
			this.vanillaType = vanillaType;
		}
		
		public String getName()
		{
			return name;
		}
		
		public int getMovingpartCount()
		{
			return movingpartCount;
		}
		
		public EquipmentSlot getEquipmentSlot()
		{
			return vanillaType.getSlot();
		}

		public net.minecraft.world.item.equipment.ArmorType getVanillaType()
		{
			return vanillaType;
		}
		
		@Environment(EnvType.CLIENT)
		public void initIconStack(Item item)
		{
			iconStack = new ItemStack(item);
		}
		
		@Environment(EnvType.CLIENT)
		public ItemStack getIconStack()
		{
			return iconStack;
		}
		
		public int getSlotIndex(int indexArmorSet)
		{
			return ordinal() + (indexArmorSet - 1) * ChiseledArmorSlotsHandler.COUNT_TYPES;
		}
		
	}
	
	public static enum BodyPartTemplate
	{
		HEAD("Head"),
		TORSO("Torso"),
		LIMB("Limb");
		
		private final String name;
		
		private BodyPartTemplate(String name)
		{
			this.name = name;
		}
		
		public String getName()
		{
			return name;
		}
		
	}
	
	public static enum ModelMovingPart
	{
		HEAD(BodyPartTemplate.HEAD, 6, 12, "Head"),
		BODY(BodyPartTemplate.TORSO, 1, 13, "Body"),
		ARM_RIGHT(BodyPartTemplate.LIMB, 3, 17, "Right Arm"),
		ARM_LEFT(BodyPartTemplate.LIMB, 2, 16, "Left Arm"),
		LEG_RIGHT(BodyPartTemplate.LIMB, 5, 19, "Right Leg"),
		LEG_LEFT(BodyPartTemplate.LIMB, 4, 18, "Left Leg");
		
		private final BodyPartTemplate template;
		private final int partIndexOverlay, partIndexNoppes;
		private final String name;
		
		private ModelMovingPart(BodyPartTemplate template, int partIndexOverlay, int partIndexNoppes, String name)
		{
			this.template = template;
			this.partIndexOverlay = partIndexOverlay;
			this.partIndexNoppes = partIndexNoppes;
			this.name = name;
		}
		
		public BodyPartTemplate getBodyPartTemplate()
		{
			return template;
		}
		
		public int getPartIndexNoppes()
		{
			return partIndexNoppes;
		}
		
		public String getName()
		{
			return name;
		}
		
		public String getOverlayName()
		{
			return PlayerModelPart.values()[partIndexOverlay].getName().getString();
		}
		
	}
	
	public static enum ArmorMovingPart
	{
		HEAD(ModelMovingPart.HEAD, 0, 1, "Head"),
		TORSO(ModelMovingPart.BODY, 0, 2, "Torso"),
		PELVIS(ModelMovingPart.BODY, 0, 1, "Pelvis"),
		ARM_RIGHT(ModelMovingPart.ARM_RIGHT, 1, 1, "Right Arm"),
		ARM_LEFT(ModelMovingPart.ARM_LEFT, 2, 2, "Left Arm"),
		LEG_RIGHT(ModelMovingPart.LEG_RIGHT, 1, 3, 1, "Right Leg"),
		LEG_LEFT(ModelMovingPart.LEG_LEFT, 2, 2, "Left Leg"),
		FOOT_RIGHT(ModelMovingPart.LEG_RIGHT, 0, 1, "Right Foot"),
		FOOT_LEFT(ModelMovingPart.LEG_LEFT, 1, 2, "Left Foot");
		
		private final ModelMovingPart modelPart;
		private final int partIndex, modelCount, opaqueIndex;
		private final String name;
		private Identifier[] iconModelLocationsDiamond, iconModelLocationsIron;
		
		private ArmorMovingPart(ModelMovingPart modelPart, int partIndex, int modelCount, String name)
		{
			this(modelPart, partIndex, modelCount, 0, name);
		}
		
		private ArmorMovingPart(ModelMovingPart modelPart, int partIndex, int modelCount, int opaqueIndex, String name)
		{
			this.modelPart = modelPart;
			this.partIndex = partIndex;
			this.modelCount = modelCount;
			this.opaqueIndex = opaqueIndex;
			this.name = name;
		}
		
		public ModelMovingPart getModelMovingPart()
		{
			return modelPart;
		}
		
		public BodyPartTemplate getBodyPartTemplate()
		{
			return modelPart.getBodyPartTemplate();
		}
		
		public int getPartIndex()
		{
			return partIndex;
		}
		
		public String getName()
		{
			return name;
		}
		
		@Environment(EnvType.CLIENT)
		public Identifier[] getIconModelLocations(ArmorMaterial material)
		{
			Identifier[] locations = material == ArmorMaterials.DIAMOND ? iconModelLocationsDiamond : iconModelLocationsIron;
			return locations.clone();
		}
		
		@Environment(EnvType.CLIENT)
		public static Identifier[] initAndGetIconModelLocations()
		{
			List<Identifier> modelLocations = new ArrayList<>();
			for (ArmorMovingPart part : ArmorMovingPart.values())
			{
				part.iconModelLocationsDiamond = new Identifier[part.modelCount];
				part.iconModelLocationsIron = new Identifier[part.modelCount];
				for (int i = 0; i < part.modelCount; i++)
				{
					part.iconModelLocationsDiamond[i] = createIconModelLocation(part, i, ArmorMaterials.DIAMOND);
					part.iconModelLocationsIron[i] = createIconModelLocation(part, i, ArmorMaterials.IRON);
					modelLocations.add(part.iconModelLocationsDiamond[i]);
					modelLocations.add(part.iconModelLocationsIron[i]);
				}
			}
			return modelLocations.toArray(Identifier[]::new);
		}
		
		private static Identifier createIconModelLocation(ArmorMovingPart part, int index, ArmorMaterial material)
		{
			String materialName = material == ArmorMaterials.DIAMOND ? "diamond" : "iron";
			return ExtraBitManipulation.id("item/moving_part_" + (index == part.opaqueIndex ? materialName + "_" : "")
					+ part.name.toLowerCase(Locale.ROOT).replace(" ", "_") + "_" + index);
		}
		
	}
	
}
