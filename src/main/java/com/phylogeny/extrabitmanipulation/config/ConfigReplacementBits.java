package com.phylogeny.extrabitmanipulation.config;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.FriendlyByteBuf;

/** Replacement order used when a modeling operation cannot use the requested bit. */
public class ConfigReplacementBits
{
	private ConfigBitStack defaultReplacementBit;
	private boolean useDefaultReplacementBit;
	private boolean useAnyBitsAsReplacements;
	private boolean useAirAsReplacement;

	public ConfigReplacementBits()
	{
	}

	public ConfigReplacementBits(ConfigBitStack defaultReplacementBit, boolean useDefaultReplacementBit,
			boolean useAnyBitsAsReplacements, boolean useAirAsReplacement)
	{
		this.defaultReplacementBit = defaultReplacementBit;
		this.useDefaultReplacementBit = useDefaultReplacementBit;
		this.useAnyBitsAsReplacements = useAnyBitsAsReplacements;
		this.useAirAsReplacement = useAirAsReplacement;
	}

	public void toBytes(ByteBuf buffer)
	{
		FriendlyByteBuf friendlyBuffer = new FriendlyByteBuf(buffer);
		friendlyBuffer.writeUtf(defaultReplacementBit.getConfiguredValueState());
		friendlyBuffer.writeBoolean(useDefaultReplacementBit);
		friendlyBuffer.writeBoolean(useAnyBitsAsReplacements);
		friendlyBuffer.writeBoolean(useAirAsReplacement);
	}

	public void fromBytes(ByteBuf buffer)
	{
		FriendlyByteBuf friendlyBuffer = new FriendlyByteBuf(buffer);
		String state = friendlyBuffer.readUtf();
		defaultReplacementBit = new ConfigBitStack("", false, false, state, "minecraft:redstone_block", state);
		defaultReplacementBit.init();
		useDefaultReplacementBit = friendlyBuffer.readBoolean();
		useAnyBitsAsReplacements = friendlyBuffer.readBoolean();
		useAirAsReplacement = friendlyBuffer.readBoolean();
	}

	public void initDefaultReplacementBit()
	{
		defaultReplacementBit.init();
	}

	public ConfigBitStack getDefaultReplacementBit()
	{
		return defaultReplacementBit;
	}

	public boolean useDefaultReplacementBit()
	{
		return useDefaultReplacementBit;
	}

	public boolean useAnyBitsAsReplacements()
	{
		return useAnyBitsAsReplacements;
	}

	public boolean useAirAsReplacement()
	{
		return useAirAsReplacement;
	}
}
