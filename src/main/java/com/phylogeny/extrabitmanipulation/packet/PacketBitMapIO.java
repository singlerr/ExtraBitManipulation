package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.minecraft.network.FriendlyByteBuf;

public abstract class PacketBitMapIO extends ModPacket
{
	private static final int MAX_NBT_KEY_LENGTH = 128;

	protected String nbtKey;
	protected boolean saveStatesById;

	protected PacketBitMapIO(String nbtKey, boolean saveStatesById)
	{
		this.nbtKey = nbtKey;
		this.saveStatesById = saveStatesById;
	}

	protected PacketBitMapIO(FriendlyByteBuf buffer)
	{
		readBase(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		buffer.writeUtf(nbtKey, MAX_NBT_KEY_LENGTH);
		buffer.writeBoolean(saveStatesById);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		readBase(buffer);
	}

	private void readBase(FriendlyByteBuf buffer)
	{
		nbtKey = buffer.readUtf(MAX_NBT_KEY_LENGTH);
		saveStatesById = buffer.readBoolean();
	}

	protected final boolean hasValidMapKey()
	{
		return isValidMapKey(nbtKey);
	}

	static boolean isValidMapKey(String key)
	{
		return NBTKeys.STATE_TO_BIT_MAP_PERMANENT.equals(key)
				|| NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT.equals(key);
	}
}
