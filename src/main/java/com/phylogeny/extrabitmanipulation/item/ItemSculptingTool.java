package com.phylogeny.extrabitmanipulation.item;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.config.ConfigProperty;
import com.phylogeny.extrabitmanipulation.helper.BitAreaHelper;
import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.SculptingData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import com.phylogeny.extrabitmanipulation.shape.AsymmetricalShape;
import com.phylogeny.extrabitmanipulation.shape.Cone;
import com.phylogeny.extrabitmanipulation.shape.ConeElliptic;
import com.phylogeny.extrabitmanipulation.shape.Cube;
import com.phylogeny.extrabitmanipulation.shape.Cuboid;
import com.phylogeny.extrabitmanipulation.shape.Cylinder;
import com.phylogeny.extrabitmanipulation.shape.CylinderElliptic;
import com.phylogeny.extrabitmanipulation.shape.Ellipsoid;
import com.phylogeny.extrabitmanipulation.shape.PrismIsoscelesTriangular;
import com.phylogeny.extrabitmanipulation.shape.PyramidIsoscelesTriangular;
import com.phylogeny.extrabitmanipulation.shape.PyramidRectangular;
import com.phylogeny.extrabitmanipulation.shape.PyramidSquare;
import com.phylogeny.extrabitmanipulation.shape.Shape;
import com.phylogeny.extrabitmanipulation.shape.Sphere;
import com.phylogeny.extrabitmanipulation.shape.SymmetricalShape;
import mod.chiselsandbits.api.APIExceptions.CannotBeChiseled;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.APIExceptions.SpaceOccupied;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IBitLocation;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ItemSculptingTool extends ItemBitToolBase
{
	public static final String[] MODE_TITLES = new String[]{"Local", "Global", "Drawn"};
	private final boolean curved;
	private final boolean removeBits;

	public ItemSculptingTool(boolean curved, boolean removeBits, String name)
	{
		super(name);
		this.curved = curved;
		this.removeBits = removeBits;
	}

	public boolean isCurved()
	{
		return curved;
	}

	public boolean removeBits()
	{
		return removeBits;
	}

	@Override
	public boolean isBarVisible(ItemStack stack)
	{
		CompoundTag nbt = ItemStackHelper.getNBT(stack);
		return nbt != null && nbt.contains(NBTKeys.REMAINING_USES)
				&& nbt.getIntOr(NBTKeys.REMAINING_USES, getConfiguredMaxDamage()) < getConfiguredMaxDamage();
	}

	@Override
	public int getBarWidth(ItemStack stack)
	{
		return Math.round(Item.MAX_BAR_WIDTH * (float) Mth.clamp(getDurability(stack), 0, 1));
	}

	@Override
	public int getBarColor(ItemStack stack)
	{
		return Mth.hsvToRgb((float) (Math.max(0, getDurability(stack)) / 3.0), 1.0F, 1.0F);
	}

	private double getDurability(ItemStack stack)
	{
		return ItemStackHelper.getNBTOrNew(stack).getIntOr(NBTKeys.REMAINING_USES, 0)
				/ (double) getConfiguredMaxDamage();
	}

	private int getConfiguredMaxDamage()
	{
		ConfigProperty property = (ConfigProperty) Configs.itemPropertyMap.get(this);
		return property == null ? 1 : Math.max(1, property.maxDamage);
	}

	@Override
	public boolean initialize(ItemStack stack)
	{
		boolean initialized = super.initialize(stack);
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		initInt(nbt, NBTKeys.REMAINING_USES, getConfiguredMaxDamage());
		ItemStackHelper.setNBT(stack, nbt);
		return initialized;
	}

	public CompoundTag initialize(ItemStack stack, SculptingData sculptingData)
	{
		CompoundTag nbt = ItemStackHelper.initNBT(stack);
		initInt(nbt, NBTKeys.REMAINING_USES, getConfiguredMaxDamage());
		initInt(nbt, NBTKeys.SCULPT_MODE, sculptingData.getSculptMode());
		initInt(nbt, NBTKeys.SCULPT_SEMI_DIAMETER, sculptingData.getSemiDiameter());
		initInt(nbt, NBTKeys.DIRECTION, sculptingData.getDirection());
		initBoolean(nbt, NBTKeys.TARGET_BIT_GRID_VERTEXES, sculptingData.isBitGridTargeted());
		initInt(nbt, NBTKeys.SHAPE_TYPE, sculptingData.getShapeType());
		initBoolean(nbt, NBTKeys.SCULPT_HOLLOW_SHAPE, sculptingData.isHollowShape());
		initBoolean(nbt, NBTKeys.OPEN_ENDS, sculptingData.areEndsOpen());
		initInt(nbt, NBTKeys.WALL_THICKNESS, sculptingData.getWallThickness());
		if (!nbt.contains(NBTKeys.SET_BIT) && !sculptingData.getBitStack().isEmpty())
			ItemStackHelper.saveStackToNBT(nbt, sculptingData.getBitStack(), NBTKeys.SET_BIT);
		initBoolean(nbt, NBTKeys.OFFSET_SHAPE, sculptingData.isShapeOffset());
		ItemStackHelper.setNBT(stack, nbt);
		return nbt;
	}

	public boolean sculptBlocks(ItemStack stack, Player player, Level level, BlockPos pos,
			Direction side, Vec3 hit, Vec3 drawnStartPoint, SculptingData sculptingData)
	{
		ItemStack setBitStack = sculptingData.getBitStack();
		if (setBitStack.isEmpty() && !removeBits)
			return false;

		if (!level.isClientSide())
		{
			initialize(stack);
			player.containerMenu.broadcastChanges();
		}
		CompoundTag nbt = initialize(stack, sculptingData);
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		boolean inside = wasInsideClicked(side, hit, pos);
		if (!removeBits && !inside)
			pos = pos.relative(side);

		boolean globalMode = sculptingData.getSculptMode() == 1;
		if (drawnStartPoint == null && !globalMode && !isValidBlock(api, level, pos))
			return false;

		float hitX = (float) hit.x - pos.getX();
		float hitY = (float) hit.y - pos.getY();
		float hitZ = (float) hit.z - pos.getZ();
		IBitLocation bitLoc = api.getBitPos(hitX, hitY, hitZ, side, pos, false);
		if (bitLoc == null)
			return false;

		int direction = sculptingData.getDirection();
		int shapeType = sculptingData.getShapeType();
		boolean hollowShape = sculptingData.isHollowShape();
		boolean openEnds = sculptingData.areEndsOpen();
		float wallThickness = sculptingData.getWallThickness() * Utility.PIXEL_F;
		float padding = sculptingData.getSemiDiameterPadding();
		int x = pos.getX();
		int y = pos.getY();
		int z = pos.getZ();
		float x2 = x + bitLoc.getBitX() * Utility.PIXEL_F;
		float y2 = y + bitLoc.getBitY() * Utility.PIXEL_F;
		float z2 = z + bitLoc.getBitZ() * Utility.PIXEL_F;
		Shape shape;
		AABB box;
		if (shapeType != 4 && shapeType != 5)
			direction %= 6;

		if (drawnStartPoint != null)
		{
			shape = switch (shapeType)
			{
				case 1 -> new CylinderElliptic();
				case 2 -> new ConeElliptic();
				case 3 -> new Cuboid();
				case 4 -> new PrismIsoscelesTriangular();
				case 5 -> new PyramidIsoscelesTriangular();
				case 6 -> new PyramidRectangular();
				default -> new Ellipsoid();
			};
			float x3 = (float) drawnStartPoint.x;
			float y3 = (float) drawnStartPoint.y;
			float z3 = (float) drawnStartPoint.z;
			float minX = addPaddingToMin(x2, x3, padding);
			float minY = addPaddingToMin(y2, y3, padding);
			float minZ = addPaddingToMin(z2, z3, padding);
			float maxX = addPaddingToMax(x2, x3, padding);
			float maxY = addPaddingToMax(y2, y3, padding);
			float maxZ = addPaddingToMax(z2, z3, padding);
			box = new AABB(Math.floor(minX), Math.floor(minY), Math.floor(minZ),
					Math.ceil(maxX), Math.ceil(maxY), Math.ceil(maxZ));
			float f = 0.5F;
			minX *= f;
			minY *= f;
			minZ *= f;
			maxX *= f;
			maxY *= f;
			maxZ *= f;
			((AsymmetricalShape) shape).init(maxX + minX, maxY + minY, maxZ + minZ,
					maxX - minX, maxY - minY, maxZ - minZ, direction, hollowShape, wallThickness, openEnds);
		}
		else
		{
			shape = switch (shapeType)
			{
				case 1 -> new Cylinder();
				case 2 -> new Cone();
				case 3 -> new Cube();
				case 4 -> new PrismIsoscelesTriangular();
				case 5 -> new PyramidIsoscelesTriangular();
				case 6 -> new PyramidSquare();
				default -> new Sphere();
			};
			int semiDiameter = sculptingData.getSemiDiameter();
			int blockSemiDiameter = globalMode ? (int) Math.ceil(semiDiameter / 16.0) : 0;
			if (sculptingData.isShapeOffset() && !removeBits)
			{
				int offsetX = side.getStepX();
				int offsetY = side.getStepY();
				int offsetZ = side.getStepZ();
				x2 += offsetX * Utility.PIXEL_F * semiDiameter;
				y2 += offsetY * Utility.PIXEL_F * semiDiameter;
				z2 += offsetZ * Utility.PIXEL_F * semiDiameter;
				x += offsetX * blockSemiDiameter;
				y += offsetY * blockSemiDiameter;
				z += offsetZ * blockSemiDiameter;
			}
			box = new AABB(x - blockSemiDiameter, y - blockSemiDiameter, z - blockSemiDiameter,
					x + blockSemiDiameter, y + blockSemiDiameter, z + blockSemiDiameter);
			float f = 0;
			Vec3 vecOffset = Vec3.ZERO;
			if (sculptingData.isBitGridTargeted())
			{
				f = Utility.PIXEL_F * 0.5F;
				vecOffset = BitAreaHelper.getBitGridOffset(side, inside, hitX, hitY, hitZ, removeBits);
			}
			if (shapeType == 4 || shapeType == 5)
			{
				AsymmetricalShape asymmetricalShape = (AsymmetricalShape) shape;
				asymmetricalShape.setEquilateral(true);
				float radius = addPadding(semiDiameter, padding) - f;
				asymmetricalShape.init(x2 + f * (float) vecOffset.x, y2 + f * (float) vecOffset.y,
						z2 + f * (float) vecOffset.z, radius, radius, radius, direction, hollowShape, wallThickness, openEnds);
			}
			else
			{
				((SymmetricalShape) shape).init(x2 + f * (float) vecOffset.x, y2 + f * (float) vecOffset.y,
						z2 + f * (float) vecOffset.z, addPadding(semiDiameter, padding) - f,
						direction, hollowShape, wallThickness, openEnds);
			}
		}

		boolean creativeMode = player.getAbilities().instabuild;
		Map<BlockState, Integer> bitTypes = removeBits && !level.isClientSide() && !creativeMode ? new HashMap<>() : null;
		int initialPossibleUses = Integer.MAX_VALUE;
		IBitBrush setBit = null;
		try
		{
			setBit = api.createBrush(setBitStack);
			if (!removeBits && !creativeMode)
				initialPossibleUses = BitInventoryHelper.countInventoryBits(api, player, setBitStack);
		}
		catch (InvalidBitItem ignored)
		{
		}
		int remainingUses = nbt.getIntOr(NBTKeys.REMAINING_USES, getConfiguredMaxDamage());
		if (!creativeMode && initialPossibleUses > remainingUses)
			initialPossibleUses = remainingUses;

		int possibleUses = initialPossibleUses;
		boolean changed;
		try
		{
			api.beginUndoGroup(player);
			for (int i = (int) box.minX; i <= box.maxX; i++)
				for (int j = (int) box.minY; j <= box.maxY; j++)
					for (int k = (int) box.minZ; k <= box.maxZ && possibleUses > 0; k++)
						possibleUses = sculptBlock(api, player, level, new BlockPos(i, j, k), shape,
								bitTypes, possibleUses, setBit);
		}
		finally
		{
			api.endUndoGroup(player);
			if (!level.isClientSide() && !Configs.dropBitsPerBlock)
				BitInventoryHelper.giveOrDropStacks(player, level, pos, shape, api, bitTypes);

			int change = initialPossibleUses - possibleUses;
			ConfigProperty property = (ConfigProperty) Configs.itemPropertyMap.get(this);
			int newRemainingUses = remainingUses - (property != null && property.takesDamage ? change : 0);
			if (!level.isClientSide() && !creativeMode)
			{
				nbt.putInt(NBTKeys.REMAINING_USES, newRemainingUses);
				ItemStackHelper.setNBT(stack, nbt);
				if (!removeBits)
					BitInventoryHelper.removeOrAddInventoryBits(api, player, setBitStack, change, false);
				if (newRemainingUses <= 0)
					player.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
				player.containerMenu.broadcastChanges();
			}
			if (!creativeMode && newRemainingUses <= 0)
				player.onEquippedItemBroken(stack.getItem(), EquipmentSlot.MAINHAND);

			changed = possibleUses < initialPossibleUses;
			if (changed)
				playPlacementSound(player, level, pos, 8.0F);
		}
		return changed;
	}

	public static void playPlacementSound(Player player, Level level, BlockPos pos, float volumeReduction)
	{
		SoundType sound = Blocks.STONE.defaultBlockState().getSoundType();
		level.playSound(player, pos, sound.getPlaceSound(), SoundSource.BLOCKS,
				sound.getVolume() / volumeReduction, sound.getPitch() * 0.8F);
	}

	private float addPadding(float value, float padding)
	{
		return (value + padding) * Utility.PIXEL_F;
	}

	private float addPaddingToMin(float value1, float value2, float padding)
	{
		return Math.min(value1, value2) - padding * Utility.PIXEL_F;
	}

	private float addPaddingToMax(float value1, float value2, float padding)
	{
		return Math.max(value1, value2) + padding * Utility.PIXEL_F;
	}

	public static boolean wasInsideClicked(Direction direction, Vec3 hit, BlockPos pos)
	{
		if (hit == null)
			return false;
		return switch (direction)
		{
			case DOWN -> hit.y > pos.getY();
			case UP -> hit.y < pos.getY() + 1;
			case NORTH -> hit.z > pos.getZ();
			case SOUTH -> hit.z < pos.getZ() + 1;
			case WEST -> hit.x > pos.getX();
			case EAST -> hit.x < pos.getX() + 1;
		};
	}

	private int sculptBlock(IChiselAndBitsAPI api, Player player, Level level, BlockPos pos, Shape shape,
			Map<BlockState, Integer> bitTypes, int remainingUses, IBitBrush setBit)
	{
		if (!isValidBlock(api, level, pos))
			return remainingUses;

		IBitAccess bitAccess;
		try
		{
			bitAccess = api.getBitAccess(level, pos);
		}
		catch (CannotBeChiseled ignored)
		{
			return remainingUses;
		}
		boolean bypassBitChecks = shape.isBlockInsideShape(pos);
		int initialRemainingUses = remainingUses;
		for (int i = 0; i < 16; i++)
		{
			for (int j = 0; j < 16; j++)
			{
				for (int k = 0; k < 16; k++)
				{
					IBitBrush bit = bitAccess.getBitAt(i, j, k);
					boolean applicable = removeBits
							? !bit.isAir() && !(setBit != null && !setBit.isAir() && !setBit.getState().equals(bit.getState()))
							: bit.isAir();
					if (!applicable || (!bypassBitChecks && !shape.isPointInsideShape(pos, i, j, k)))
						continue;

					if (bitTypes != null)
					{
						BlockState state = bit.getState();
						if (state != null)
							bitTypes.merge(state, 1, Integer::sum);
					}
					try
					{
						bitAccess.setBitAt(i, j, k, removeBits ? null : setBit);
						remainingUses--;
					}
					catch (SpaceOccupied ignored)
					{
					}
					if (remainingUses == 0)
					{
						bitAccess.commitChanges(true);
						return 0;
					}
				}
			}
		}
		if (!level.isClientSide() && Configs.dropBitsPerBlock)
			BitInventoryHelper.giveOrDropStacks(player, level, pos, shape, api, bitTypes);
		if (remainingUses < initialRemainingUses)
			bitAccess.commitChanges(true);
		return remainingUses;
	}

	private boolean isValidBlock(IChiselAndBitsAPI api, Level level, BlockPos pos)
	{
		return api.canBeChiseled(level, pos) && (!removeBits || !level.isEmptyBlock(pos));
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> builder, TooltipFlag flag)
	{
		List<String> tooltip = new ArrayList<>();
		boolean shiftDown = Minecraft.getInstance().hasShiftDown();
		boolean ctrlDown = Minecraft.getInstance().hasControlDown();
		addColorInformation(tooltip, shiftDown);
		CompoundTag nbt = ItemStackHelper.getNBT(stack);
		int mode = BitToolSettingsHelper.getSculptMode(nbt);
		if (shiftDown)
			tooltip.add(colorSettingText(BitToolSettingsHelper.getSculptModeText(mode), Configs.sculptMode));

		ItemStack setBitStack = BitToolSettingsHelper.getBitStack(nbt, removeBits);
		if (!ctrlDown || shiftDown)
		{
			String bitType = "Bit Type To " + (removeBits ? "Remove" : "Add") + ": ";
			bitType += setBitStack.isEmpty() ? removeBits ? "any" : "none" : setBitStack.getHoverName().getString();
			tooltip.add(colorSettingText(bitType, removeBits ? Configs.sculptSetBitWire : Configs.sculptSetBitSpade));
		}
		if (shiftDown)
		{
			int shapeType = BitToolSettingsHelper.getShapeType(nbt, curved);
			tooltip.add(colorSettingText(BitToolSettingsHelper.getDirectionText(nbt, shapeType == 4 || shapeType == 5),
					Configs.sculptDirection));
			tooltip.add(colorSettingText(BitToolSettingsHelper.getShapeTypeText(shapeType),
					removeBits ? Configs.sculptShapeTypeCurved : Configs.sculptShapeTypeFlat));
			boolean targetBits = BitToolSettingsHelper.isBitGridTargeted(nbt);
			tooltip.add(colorSettingText(BitToolSettingsHelper.getBitGridTargetedText(targetBits),
					Configs.sculptTargetBitGridVertexes) + (targetBits ? " (corners)" : " (centers)"));
			tooltip.add(colorSettingText(BitToolSettingsHelper.getSemiDiameterText(nbt), Configs.sculptSemiDiameter));
			if (!removeBits)
				tooltip.add(colorSettingText(BitToolSettingsHelper.getOffsetShapeText(nbt), Configs.sculptOffsetShape));
			tooltip.add(colorSettingText(BitToolSettingsHelper.getHollowShapeText(nbt, this),
					removeBits ? Configs.sculptHollowShapeWire : Configs.sculptHollowShapeSpade));
			tooltip.add(colorSettingText("  - " + BitToolSettingsHelper.getOpenEndsText(nbt), Configs.sculptOpenEnds));
			tooltip.add(colorSettingText("  - " + BitToolSettingsHelper.getWallThicknessText(nbt), Configs.sculptWallThickness));
		}
		else if (ctrlDown)
		{
			String shiftText = getColoredKeyBindText(KeyBindingsExtraBitManipulation.SHIFT);
			String removeAddText = removeBits ? "remove" : "add";
			String toFromText = removeBits ? "from" : "to";
			if (mode == 2)
			{
				tooltip.add("Left click point on block, drag");
				tooltip.add("    to another point, then");
				tooltip.add("    release to " + removeAddText + " bits " + toFromText);
				tooltip.add("    all intersecting blocks.");
			}
			else
			{
				String shapeControlText = "Left click block to " + removeAddText + " bits";
				if (mode == 0)
					shapeControlText += ".";
				tooltip.add(shapeControlText);
				if (mode != 0)
					tooltip.add("    " + toFromText + " all intersecting blocks.");
			}
			tooltip.add("Right click to cycle modes.");
			if (!removeBits)
				tooltip.add(shiftText + " left click bit to set bit type.");
			tooltip.add(shiftText + " mouse wheel to change");
			tooltip.add("    " + (removeBits ? "removal" : "addition")
					+ (Configs.displayNameDiameter ? " " : " semi-") + "diameter.");
			tooltip.add("");
			String controlText = getColoredKeyBindText(KeyBindingsExtraBitManipulation.CONTROL);
			tooltip.add(controlText + " right click to");
			tooltip.add("    change shape.");
			tooltip.add(controlText + " left click to toggle");
			tooltip.add("    target between");
			tooltip.add("    bits & vertecies.");
			tooltip.add(controlText + " mouse wheel to");
			tooltip.add("    change direction.");
			tooltip.add("");
			String altText = getColoredKeyBindText(KeyBindingsExtraBitManipulation.ALT);
			tooltip.add(altText + " right click to toggle");
			tooltip.add("    shapes solid or hollow.");
			tooltip.add(altText + " left click to toggle hollow");
			tooltip.add("    shapes open or closed.");
			tooltip.add(altText + " mouse wheel to change hollow");
			tooltip.add("    shape wall thickness.");
			addKeybindReminders(tooltip, KeyBindingsExtraBitManipulation.SHIFT,
					KeyBindingsExtraBitManipulation.CONTROL, KeyBindingsExtraBitManipulation.ALT);
		}
		else
		{
			addKeyInformation(tooltip, true);
		}
		tooltip.forEach(line -> builder.accept(Component.literal(line)));
	}
}
