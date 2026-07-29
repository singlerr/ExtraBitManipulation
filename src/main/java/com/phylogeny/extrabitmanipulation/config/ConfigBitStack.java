package com.phylogeny.extrabitmanipulation.config;

import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** A bit-stack setting whose persisted form is a namespaced block-state descriptor. */
public class ConfigBitStack extends ConfigBitToolSettingBase<ItemStack>
{
	private final BlockState stateDefault;
	private final BlockState stateFallback;
	private final BlockState valueState;
	private final String configuredDefaultState;
	private final String configuredValueState;

	public ConfigBitStack(ItemStack bitStackDefault)
	{
		super("", false, false);
		defaultValue = bitStackDefault.copy();
		value = bitStackDefault.copy();
		stateDefault = null;
		stateFallback = null;
		valueState = null;
		configuredDefaultState = "minecraft:air";
		configuredValueState = "minecraft:air";
	}

	public ConfigBitStack(String name, BlockState stateDefault, BlockState stateFallback,
			String configuredDefaultState, BlockState valueState)
	{
		this(name, false, false, stateDefault, stateFallback, configuredDefaultState,
				configuredDefaultState, valueState);
	}

	public ConfigBitStack(String name, boolean perTool, boolean displayInChat, BlockState stateDefault,
			BlockState stateFallback, String configuredDefaultState, BlockState valueState)
	{
		this(name, perTool, displayInChat, stateDefault, stateFallback, configuredDefaultState,
				configuredDefaultState, valueState);
	}

	public ConfigBitStack(String name, boolean perTool, boolean displayInChat,
			String configuredDefaultState, String fallbackState, String configuredValueState)
	{
		this(name, perTool, displayInChat,
				LegacyBlockStateMigration.resolveState(configuredDefaultState),
				LegacyBlockStateMigration.resolveState(fallbackState),
				configuredDefaultState,
				configuredValueState,
				LegacyBlockStateMigration.resolveState(configuredValueState));
	}

	private ConfigBitStack(String name, boolean perTool, boolean displayInChat, BlockState stateDefault,
			BlockState stateFallback, String configuredDefaultState, String configuredValueState,
			BlockState valueState)
	{
		super(name, perTool, displayInChat);
		this.stateDefault = stateDefault;
		this.stateFallback = stateFallback;
		this.valueState = valueState;
		this.configuredDefaultState = configuredDefaultState;
		this.configuredValueState = configuredValueState;
	}

	public void init()
	{
		defaultValue = getBitStack(getDefaultState());
		value = getBitStack(valueState);
	}

	private static ItemStack getBitStack(BlockState state)
	{
		if (state == null || state.isAir())
			return ItemStack.EMPTY;
		try
		{
			return IChiselAndBitsAPI.getInstance().getBitItem(state);
		}
		catch (InvalidBitItem error)
		{
			return ItemStack.EMPTY;
		}
	}

	public BlockState getDefaultState()
	{
		return stateDefault != null ? stateDefault : stateFallback;
	}

	/** Kept for source compatibility with the 1.12 API typo. */
	public String getStringDeafult()
	{
		return configuredDefaultState;
	}

	public String getConfiguredValueState()
	{
		return configuredValueState;
	}

	@Override
	public boolean isAtDefaultValue()
	{
		return super.isAtDefaultValue() || ItemStack.matches(value, defaultValue);
	}
}
