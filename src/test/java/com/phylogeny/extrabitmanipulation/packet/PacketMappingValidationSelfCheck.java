package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.reference.NBTKeys;

public final class PacketMappingValidationSelfCheck
{
	private PacketMappingValidationSelfCheck()
	{
	}

	public static void main(String[] args)
	{
		require(PacketBitMapIO.isValidMapKey(NBTKeys.STATE_TO_BIT_MAP_PERMANENT),
				"state mapping key must be accepted");
		require(PacketBitMapIO.isValidMapKey(NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT),
				"block mapping key must be accepted");
		require(!PacketBitMapIO.isValidMapKey(NBTKeys.ARMOR_DATA),
				"unrelated item data key must be rejected");
		require(PacketSetTabAndStateBlockButton.isValidTab(0), "first tab must be accepted");
		require(PacketSetTabAndStateBlockButton.isValidTab(3), "last tab must be accepted");
		require(!PacketSetTabAndStateBlockButton.isValidTab(-1), "negative tab must be rejected");
		require(!PacketSetTabAndStateBlockButton.isValidTab(4), "out-of-range tab must be rejected");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
