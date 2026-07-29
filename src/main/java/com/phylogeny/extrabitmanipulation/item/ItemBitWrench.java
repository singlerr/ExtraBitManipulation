package com.phylogeny.extrabitmanipulation.item;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Consumer;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.helper.BitInventoryHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.packet.PacketUseWrench;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.shape.Cube;
import mod.chiselsandbits.api.APIExceptions.CannotBeChiseled;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.APIExceptions.SpaceOccupied;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class ItemBitWrench extends ItemBitToolBase
{
	private static final String[] MODE_TITLES = new String[]{"Rotation", "Mirroring", "Translation", "Inversion"};
	public static final String[] MODE_TEXT = new String[]{"Rotate", "Mirror", "Translate", "Invert"};

	public ItemBitWrench(String name)
	{
		super(name);
	}

	public void cycleModes(ItemStack stack, boolean forward)
	{
		initialize(stack);
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		nbt.putInt(NBTKeys.WRENCH_MODE,
				BitToolSettingsHelper.cycleData(nbt.getIntOr(NBTKeys.WRENCH_MODE, 0), forward, MODE_TITLES.length));
		ItemStackHelper.setNBT(stack, nbt);
	}

	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		Player player = context.getPlayer();
		if (player == null)
			return InteractionResult.PASS;

		Level level = context.getLevel();
		if (level.isClientSide())
		{
			boolean invertDirection = KeyBindingsExtraBitManipulation.SHIFT.isKeyDown();
			useWrench(context.getItemInHand(), player, level, context.getClickedPos(), context.getClickedFace(),
					Configs.oneBitTypeInversionRequirement, invertDirection);
			PacketRegistration.sendToServer(new PacketUseWrench(context.getClickedPos(), context.getClickedFace(),
					Configs.oneBitTypeInversionRequirement, invertDirection));
		}
		return InteractionResult.SUCCESS;
	}

	public InteractionResult useWrench(ItemStack stack, Player player, Level level, BlockPos pos,
			Direction side, boolean oneBitTypeInversionRequirement, boolean invertDirection)
	{
		initialize(stack);
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		int mode = getMode(stack);
		if (!api.isBlockChiseled(level, pos))
			return InteractionResult.FAIL;

		IBitAccess bitAccess;
		try
		{
			bitAccess = api.getBitAccess(level, pos);
		}
		catch (CannotBeChiseled ignored)
		{
			return InteractionResult.FAIL;
		}

		IBitBrush[][][] bitArray = new IBitBrush[16][16][16];
		int increment = 1;
		Direction operationDirection = invertDirection
				? (mode == 1 ? side.getClockWise((side.getAxis().isHorizontal() ? Direction.UP : player.getDirection()).getAxis())
						: side.getOpposite())
				: side;
		int s = operationDirection.get3DDataValue();
		boolean canTranslate = true;
		boolean canInvert = false;
		int bitCountEmpty = 0;
		int bitCountTake = 0;
		IBitBrush invertBit = null;
		ItemStack invertBitStack = ItemStack.EMPTY;
		int removalLayer = s % 2 == 1 ? -1 : 16;
		boolean creativeMode = player.getAbilities().instabuild;
		Map<BlockState, Integer> inversionBitTypes = new HashMap<>();

		for (int i = 0; i < 16; i++)
		{
			for (int j = 0; j < 16; j++)
			{
				for (int k = 0; k < 16; k++)
				{
					IBitBrush bit = bitAccess.getBitAt(i, j, k);
					bitArray[i][j][k] = bit;
					boolean isAir = bit.isAir();
					if (mode == 2)
					{
						if (!isAir && ((s == 4 && i == 16 - increment) || (s == 0 && j == 16 - increment)
								|| (s == 2 && k == 16 - increment) || (s == 5 && i == increment - 1)
								|| (s == 1 && j == increment - 1) || (s == 3 && k == increment - 1)))
							canTranslate = false;

						if (!isAir)
						{
							if ((s == 4 && i < removalLayer) || (s == 5 && i > removalLayer))
								removalLayer = i;
							else if ((s == 0 && j < removalLayer) || (s == 1 && j > removalLayer))
								removalLayer = j;
							else if ((s == 2 && k < removalLayer) || (s == 3 && k > removalLayer))
								removalLayer = k;
						}
					}
					else if (mode == 3)
					{
						if (isAir)
						{
							canInvert = true;
							bitCountEmpty++;
						}
						else
						{
							invertBit = bit;
							BlockState state = bit.getState();
							if (state != null)
								inversionBitTypes.merge(state, 1, Integer::sum);
						}
					}
				}
			}
		}

		if (oneBitTypeInversionRequirement && mode == 3 && inversionBitTypes.size() > 1)
			canInvert = false;

		if (canInvert)
		{
			if (inversionBitTypes.isEmpty())
			{
				canInvert = false;
			}
			else
			{
				Integer max = Collections.max(inversionBitTypes.values());
				for (Entry<BlockState, Integer> entry : inversionBitTypes.entrySet())
				{
					if (!entry.getValue().equals(max))
						continue;

					try
					{
						invertBit = api.createBrushFromState(entry.getKey());
					}
					catch (InvalidBitItem ignored)
					{
						canInvert = false;
					}
					break;
				}
			}
		}

		if (!creativeMode && canInvert && invertBit != null)
		{
			BlockState invertBitState = invertBit.getState();
			if (invertBitState == null)
			{
				canInvert = false;
			}
			else
			{
				int existingCount = inversionBitTypes.getOrDefault(invertBitState, 0);
				bitCountTake = bitCountEmpty - existingCount;
				inversionBitTypes.put(invertBitState, Math.max(0, existingCount - bitCountEmpty));
				if (bitCountTake > 0)
				{
					invertBitStack = invertBit.getItemStack(1);
					if (invertBitStack.isEmpty()
							|| BitInventoryHelper.countInventoryBits(api, player, invertBitStack) < bitCountTake)
						canInvert = false;
				}
			}
		}

		int increment2 = invertDirection ? -increment : increment;
		if ((mode == 2 && !canTranslate) || (mode == 3 && !canInvert))
			return InteractionResult.FAIL;

		for (int i = 0; i < 16; i++)
		{
			for (int j = 0; j < 16; j++)
			{
				for (int k = 0; k < 16; k++)
				{
					IBitBrush bit = bitArray[i][j][k];
					int x = i;
					int y = j;
					int z = k;
					switch (mode)
					{
						case 0:
							switch (s)
							{
								case 0 -> { x = k; y = j; z = 15 - i; }
								case 1 -> { x = 15 - k; y = j; z = i; }
								case 2 -> { x = 15 - j; y = i; z = k; }
								case 3 -> { x = j; y = 15 - i; z = k; }
								case 4 -> { x = i; y = 15 - k; z = j; }
								case 5 -> { x = i; y = k; z = 15 - j; }
							}
							break;
						case 1:
							if (s <= 1)
								y = 15 - j;
							else if (s <= 3)
								z = 15 - k;
							else
								x = 15 - i;
							break;
						case 2:
							int i2 = i + side.getStepX() * increment2;
							int j2 = j + side.getStepY() * increment2;
							int k2 = k + side.getStepZ() * increment2;
							if (i2 >= 0 && j2 >= 0 && k2 >= 0 && i2 < 16 && j2 < 16 && k2 < 16)
								bit = bitArray[i2][j2][k2];

							if ((s == 4 && i < removalLayer + increment) || (s == 5 && i > removalLayer - increment)
									|| (s == 0 && j < removalLayer + increment) || (s == 1 && j > removalLayer - increment)
									|| (s == 2 && k < removalLayer + increment) || (s == 3 && k > removalLayer - increment))
								bit = null;
							break;
						case 3:
							bit = bit.isAir() ? invertBit : null;
							break;
						default:
							return InteractionResult.FAIL;
					}

					try
					{
						bitAccess.setBitAt(x, y, z, bit);
					}
					catch (SpaceOccupied ignored)
					{
						if (bit != null && !bit.isAir() && bitAccess.getBitAt(x, y, z).isAir())
							return InteractionResult.FAIL;
					}
				}
			}
		}
		bitAccess.commitChanges(true);

		damageTool(stack, player);
		if (!creativeMode && !level.isClientSide() && canInvert)
		{
			if (bitCountTake > 0)
				BitInventoryHelper.removeOrAddInventoryBits(api, player, invertBitStack, bitCountTake, false);

			if (mode == 3)
			{
				Cube cube = new Cube();
				float f = 0.5F;
				cube.init(pos.getX() + f, pos.getY() + f, pos.getZ() + f, f, 0, false, 0, false);
				BitInventoryHelper.giveOrDropStacks(player, level, pos, cube, api, inversionBitTypes);
			}
			player.containerMenu.broadcastChanges();
		}
		return InteractionResult.SUCCESS;
	}

	@Override
	@Environment(EnvType.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext context, TooltipDisplay display,
			Consumer<Component> builder, TooltipFlag flag)
	{
		List<String> tooltip = new ArrayList<>();
		int mode = getMode(stack);
		String text = MODE_TEXT[mode].toLowerCase();
		if (Minecraft.getInstance().hasControlDown())
		{
			String shiftText = getColoredKeyBindText(KeyBindingsExtraBitManipulation.SHIFT);
			tooltip.add("Right click blocks to " + text + (mode == 0 ? " CW." : mode == 1 ? " front-to-back."
					: mode == 2 ? " front-to-back." : " their bits."));
			if (mode != 3)
				tooltip.add(shiftText + " right click blocks to " + text
						+ (mode == 0 ? " CCW." : mode == 1 ? " left-to-right." : " towards you."));

			tooltip.add(shiftText + " mouse wheel to cycle modes.");
			addKeybindReminders(tooltip, KeyBindingsExtraBitManipulation.SHIFT);
		}
		else
		{
			addKeyInformation(tooltip, false);
		}
		tooltip.forEach(line -> builder.accept(Component.literal(line)));
	}

	@Override
	public Component getName(ItemStack stack)
	{
		return Component.translatable(getDescriptionId()).append(" - " + MODE_TITLES[getMode(stack)]);
	}

	private int getMode(ItemStack stack)
	{
		return Math.floorMod(ItemStackHelper.getNBTOrNew(stack).getIntOr(NBTKeys.WRENCH_MODE, 0), MODE_TITLES.length);
	}
}
