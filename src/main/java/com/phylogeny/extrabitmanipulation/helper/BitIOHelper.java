package com.phylogeny.extrabitmanipulation.helper;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.ObjectInputFilter;
import java.io.ObjectInputStream;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Map.Entry;
import java.util.zip.InflaterInputStream;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.config.LegacyBlockStateMigration;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;

import io.netty.buffer.ByteBuf;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.IMultiStateBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.ByteArrayTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class BitIOHelper
{
	private static final int BLOCK_VOLUME = 16 * 16 * 16;
	private static final int MAX_MAP_ENTRIES = 65_536;
	private static final int MAX_LEGACY_ARRAY_LENGTH = MAX_MAP_ENTRIES * 2;

	private BitIOHelper()
	{
	}

	public static Map<BlockState, IBitBrush> getModelBitMapFromEntryStrings(String[] entryStrings)
	{
		Map<BlockState, IBitBrush> bitMap = new HashMap<>();
		for (String entryString : entryStrings)
		{
			StatePair pair = parseEntry(entryString);
			if (pair == null || isAir(pair.key()))
				continue;
			try
			{
				bitMap.put(pair.key(), ChiselsAndBitsAPIAccess.apiInstance.createBrushFromState(pair.value()));
			}
			catch (InvalidBitItem ignored)
			{
			}
		}
		return bitMap;
	}

	public static String[] getEntryStringsFromModelBitMap(Map<BlockState, IBitBrush> bitMap)
	{
		String[] entryStrings = new String[bitMap.size()];
		int index = 0;
		for (Entry<BlockState, IBitBrush> entry : bitMap.entrySet())
			entryStrings[index++] = getModelBitMapEntryString(entry);
		return entryStrings;
	}

	public static void stateToBitMapToBytes(ByteBuf buffer, Map<BlockState, IBitBrush> stateToBitMap)
	{
		if (!notNullToBuffer(buffer, stateToBitMap))
			return;
		if (stateToBitMap.size() > MAX_MAP_ENTRIES)
			throw new IllegalArgumentException("Bit map is too large: " + stateToBitMap.size());

		buffer.writeInt(stateToBitMap.size());
		for (Entry<BlockState, IBitBrush> entry : stateToBitMap.entrySet())
		{
			buffer.writeInt(Block.getId(entry.getKey()));
			buffer.writeInt(entry.getValue().getStateID());
		}
	}

	public static Map<BlockState, IBitBrush> stateToBitMapFromBytes(ByteBuf buffer)
	{
		Map<BlockState, IBitBrush> stateToBitMap = new HashMap<>();
		if (!buffer.readBoolean())
			return stateToBitMap;

		int size = buffer.readInt();
		if (size < 0 || size > MAX_MAP_ENTRIES)
			throw new IllegalArgumentException("Invalid bit map size: " + size);
		for (int i = 0; i < size; i++)
			putStateMapping(stateToBitMap, Block.stateById(buffer.readInt()), Block.stateById(buffer.readInt()),
					ChiselsAndBitsAPIAccess.apiInstance);
		return stateToBitMap;
	}

	private static int[] stateToBitMapToStateIdArray(Map<BlockState, IBitBrush> stateToBitMap)
	{
		int[] mapArray = new int[stateToBitMap.size() * 2];
		int index = 0;
		for (Entry<BlockState, IBitBrush> entry : stateToBitMap.entrySet())
		{
			mapArray[index++] = Block.getId(entry.getKey());
			mapArray[index++] = entry.getValue().getStateID();
		}
		return mapArray;
	}

	private static void stateToBitMapFromStateIdArray(Map<BlockState, IBitBrush> stateToBitMap, int[] mapArray,
			IChiselAndBitsAPI api)
	{
		for (int i = 0; i + 1 < mapArray.length; i += 2)
			putStateMapping(stateToBitMap, Block.stateById(mapArray[i]), Block.stateById(mapArray[i + 1]), api);
	}

	private static void putStateMapping(Map<BlockState, IBitBrush> bitMap, BlockState key, BlockState value,
			IChiselAndBitsAPI api)
	{
		if (isAir(key) || value == null)
			return;
		try
		{
			bitMap.put(key, api.createBrushFromState(value));
		}
		catch (InvalidBitItem ignored)
		{
		}
	}

	public static void writeStateToBitMapToNBT(ItemStack bitStack, String key,
			Map<BlockState, IBitBrush> stateToBitMap, boolean saveStatesById)
	{
		if (stateToBitMap.size() > MAX_MAP_ENTRIES)
			throw new IllegalArgumentException("Bit map is too large: " + stateToBitMap.size());

		CompoundTag nbt = ItemStackHelper.getNBTOrNew(bitStack);
		clearMapKeys(nbt, key);
		if (saveStatesById)
		{
			nbt.putIntArray(key + 0, stateToBitMapToStateIdArray(stateToBitMap));
		}
		else
		{
			ListTag entries = new ListTag();
			for (String entry : getEntryStringsFromModelBitMap(stateToBitMap))
				entries.add(StringTag.valueOf(entry));
			nbt.put(key + 1, entries);
		}
		ItemStackHelper.setNBT(bitStack, nbt);
	}

	public static Map<BlockState, IBitBrush> readStateToBitMapFromNBT(IChiselAndBitsAPI api,
			ItemStack bitStack, String key)
	{
		Map<BlockState, IBitBrush> bitMap = new HashMap<>();
		CompoundTag nbt = ItemStackHelper.getNBT(bitStack);
		if (nbt == null)
			return bitMap;

		Tag idData = nbt.get(key + 0);
		if (idData instanceof IntArrayTag ids)
		{
			stateToBitMapFromStateIdArray(bitMap, ids.getAsIntArray(), api);
			return bitMap;
		}
		if (idData instanceof ByteArrayTag legacyIds)
		{
			Object decoded = readLegacyObject(legacyIds.getAsByteArray());
			if (decoded instanceof int[] ids)
				stateToBitMapFromStateIdArray(bitMap, ids, api);
			return bitMap;
		}

		Tag entriesData = nbt.get(key + 1);
		if (entriesData instanceof ListTag entries)
		{
			for (int i = 0; i < entries.size(); i++)
			{
				StatePair pair = parseEntry(entries.getStringOr(i, ""));
				if (pair != null)
					putStateMapping(bitMap, pair.key(), pair.value(), api);
			}
			return bitMap;
		}

		readLegacyNamedMap(nbt, key, bitMap, api);
		return bitMap;
	}

	private static void readLegacyNamedMap(CompoundTag nbt, String key, Map<BlockState, IBitBrush> bitMap,
			IChiselAndBitsAPI api)
	{
		Object domainsObject = readLegacyObject(nbt, key + 1);
		Object pathsObject = readLegacyObject(nbt, key + 2);
		Object metadataObject = readLegacyObject(nbt, key + 3);
		if (!(domainsObject instanceof String[] domains) || !(pathsObject instanceof String[] paths)
				|| !(metadataObject instanceof byte[] metadata) || metadata.length == 0)
			return;

		boolean blockMap = key.equals(NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT);
		int pairs = Math.min(domains.length, paths.length) / 2;
		for (int pair = 0; pair < pairs; pair++)
		{
			int index = pair * 2;
			BlockState mapKey = legacyState(domains[index], paths[index],
					metadata[Math.min(blockMap ? pair : index, metadata.length - 1)]);
			BlockState value = legacyState(domains[index + 1], paths[index + 1],
					metadata[Math.min(blockMap ? pair : index + 1, metadata.length - 1)]);
			putStateMapping(bitMap, mapKey, value, api);
		}
	}

	private static BlockState legacyState(String namespace, String path, byte metadata)
	{
		return LegacyBlockStateMigration.resolveState(namespace + ":" + path + ":" + Byte.toUnsignedInt(metadata));
	}

	private static Object readLegacyObject(CompoundTag nbt, String key)
	{
		Tag tag = nbt.get(key);
		return tag instanceof ByteArrayTag bytes ? readLegacyObject(bytes.getAsByteArray()) : null;
	}

	private static Object readLegacyObject(byte[] compressed)
	{
		if (compressed.length == 0 || compressed.length > 1_048_576)
			return null;
		try (ObjectInputStream input = new ObjectInputStream(
				new InflaterInputStream(new ByteArrayInputStream(compressed))))
		{
			input.setObjectInputFilter(info ->
			{
				if (info.depth() > 3 || info.references() > MAX_LEGACY_ARRAY_LENGTH
						|| info.arrayLength() > MAX_LEGACY_ARRAY_LENGTH || info.streamBytes() > 8_388_608)
					return ObjectInputFilter.Status.REJECTED;
				Class<?> type = info.serialClass();
				if (type == null)
					return ObjectInputFilter.Status.UNDECIDED;
				return type == int[].class || type == byte[].class || type == String[].class || type == String.class
						? ObjectInputFilter.Status.ALLOWED : ObjectInputFilter.Status.REJECTED;
			});
			return input.readObject();
		}
		catch (IOException | ClassNotFoundException | RuntimeException ignored)
		{
			return null;
		}
	}

	public static void readStatesFromNBT(CompoundTag nbt, Map<BlockState, Integer> stateMap,
			BlockState[][][] stateArray)
	{
		int[] stateIds = readStateIds(nbt, NBTKeys.SAVED_STATES);
		for (int n = 0; n < BLOCK_VOLUME; n++)
		{
			int i = n / 256;
			int remainder = n % 256;
			int j = remainder / 16;
			int k = remainder % 16;
			BlockState state = n < stateIds.length ? Block.stateById(stateIds[n]) : Blocks.AIR.defaultBlockState();
			if (state == null)
				state = Blocks.AIR.defaultBlockState();
			stateArray[i][j][k] = state;
			if (!state.isAir())
				stateMap.merge(state, 1, Integer::sum);
		}
	}

	private static int[] readStateIds(CompoundTag nbt, String key)
	{
		Tag tag = nbt.get(key);
		if (tag instanceof IntArrayTag ids)
			return ids.getAsIntArray();
		if (tag instanceof ByteArrayTag legacy)
		{
			Object decoded = readLegacyObject(legacy.getAsByteArray());
			if (decoded instanceof int[] ids)
				return ids;
		}
		return new int[0];
	}

	public static void saveBlockStates(IChiselAndBitsAPI api, Player player, Level world, AABB box,
			ItemStack stack, CompoundTag nbt)
	{
		if (world.isClientSide())
			return;

		int[] stateIds = new int[BLOCK_VOLUME];
		int index = 0;
		int diffX = 16 - (int) (box.maxX - box.minX);
		int diffZ = 16 - (int) (box.maxZ - box.minZ);
		int halfDiffX = diffX / 2;
		int halfDiffZ = diffZ / 2;
		int minX = (int) (box.minX - halfDiffX);
		int maxX = (int) (box.maxX + diffX - halfDiffX);
		int minZ = (int) (box.minZ - halfDiffZ);
		int maxZ = (int) (box.maxZ + diffZ - halfDiffZ);
		BlockState air = Blocks.AIR.defaultBlockState();
		for (int x = minX; x < maxX; x++)
		{
			for (int y = (int) box.minY; y < box.minY + 16; y++)
			{
				for (int z = minZ; z < maxZ; z++)
				{
					BlockState state = air;
					if (y <= box.maxY && x >= box.minX && x <= box.maxX && z >= box.minZ && z <= box.maxZ)
					{
						BlockPos pos = new BlockPos(x, y, z);
						state = world.getBlockState(pos);
						if (api.isBlockChiseled(world, pos) && state.getBlock() instanceof IMultiStateBlock multiStateBlock)
							state = multiStateBlock.getPrimaryState(world, pos);
					}
					stateIds[index++] = Block.getId(state);
				}
			}
		}
		nbt.putIntArray(NBTKeys.SAVED_STATES, stateIds);
		ItemStackHelper.setNBT(stack, nbt);
		player.containerMenu.broadcastChanges();
	}

	public static boolean isAir(BlockState state)
	{
		return state == null || state.isAir();
	}

	public static boolean isAir(Block block)
	{
		return block == Blocks.AIR;
	}

	public static void stateToBytes(ByteBuf buffer, BlockState state)
	{
		buffer.writeInt(Block.getId(state));
	}

	public static BlockState stateFromBytes(ByteBuf buffer)
	{
		BlockState state = Block.stateById(buffer.readInt());
		return state == null ? Blocks.AIR.defaultBlockState() : state;
	}

	public static BlockState getStateFromString(String stateString)
	{
		BlockState state = LegacyBlockStateMigration.resolveState(stateString);
		if (state == null)
			LogHelper.getLogger().error("Block state failed to load from the following string: {}", stateString);
		return state;
	}

	public static BlockState getStateFromMeta(Block block, int meta)
	{
		Identifier id = BuiltInRegistries.BLOCK.getKey(block);
		BlockState state = id == null ? null : LegacyBlockStateMigration.resolveState(id + ":" + meta);
		return state == null ? block.defaultBlockState() : state;
	}

	public static String getStringFromState(BlockState state)
	{
		return LegacyBlockStateMigration.toConfigString(state);
	}

	public static boolean hasBitMapsInNbt(ItemStack stack)
	{
		CompoundTag nbt = ItemStackHelper.getNBT(stack);
		if (nbt == null)
			return false;
		for (int i = 0; i < 4; i++)
		{
			if (nbt.contains(NBTKeys.STATE_TO_BIT_MAP_PERMANENT + i)
					|| nbt.contains(NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT + i))
				return true;
		}
		return false;
	}

	public static void clearAllBitMapsFromNbt(ItemStack stack)
	{
		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		clearMapKeys(nbt, NBTKeys.STATE_TO_BIT_MAP_PERMANENT);
		clearMapKeys(nbt, NBTKeys.BLOCK_TO_BIT_MAP_PERMANENT);
		ItemStackHelper.setNBT(stack, nbt);
	}

	private static void clearMapKeys(CompoundTag nbt, String key)
	{
		for (int i = 0; i < 4; i++)
			nbt.remove(key + i);
	}

	public static boolean areSortedBitMapsIdentical(Map<BlockState, IBitBrush> map1,
			Map<BlockState, IBitBrush> map2)
	{
		if (map1.size() != map2.size())
			return false;

		Iterator<Entry<BlockState, IBitBrush>> iterator1 = map1.entrySet().iterator();
		Iterator<Entry<BlockState, IBitBrush>> iterator2 = map2.entrySet().iterator();
		while (iterator1.hasNext() && iterator2.hasNext())
		{
			if (!getModelBitMapEntryString(iterator1.next()).equals(getModelBitMapEntryString(iterator2.next())))
				return false;
		}
		return true;
	}

	private static String getModelBitMapEntryString(Entry<BlockState, IBitBrush> entry)
	{
		return getStringFromState(entry.getKey()) + "-" + getStringFromState(entry.getValue().getState());
	}

	private static StatePair parseEntry(String entry)
	{
		if (entry == null)
			return null;
		for (int separator = entry.indexOf('-'); separator >= 0; separator = entry.indexOf('-', separator + 1))
		{
			BlockState key = LegacyBlockStateMigration.resolveState(entry.substring(0, separator));
			BlockState value = LegacyBlockStateMigration.resolveState(entry.substring(separator + 1));
			if (key != null && value != null)
				return new StatePair(key, value);
		}
		return null;
	}

	public static boolean notNullToBuffer(ByteBuf buffer, Object object)
	{
		boolean notNull = object != null;
		buffer.writeBoolean(notNull);
		return notNull;
	}

	private record StatePair(BlockState key, BlockState value)
	{
	}
}
