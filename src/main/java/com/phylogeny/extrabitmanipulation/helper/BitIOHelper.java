package com.phylogeny.extrabitmanipulation.helper;

import io.netty.buffer.ByteBuf;
import java.io.*;
import java.util.*;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.IMultiStateBlock;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.Level;

/**
 * BitIOHelper - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * 비트 데이터의 NBT 읽기/쓰기를 담당하는 Helper 클래스
 */
public class BitIOHelper {

	/**
	 * Map을 State ID 배열로 변환
	 */
	private static int[] stateToBitMapToStateIdArray(Map<BlockState, IBitBrush> stateToBitMap) {
		int counter = 0;
		int[] mapArray = new int[stateToBitMap.size() * 2];
		for (Map.Entry<BlockState, IBitBrush> entry : stateToBitMap.entrySet()) {
			mapArray[counter++] = Block.getId(entry.getKey());
			mapArray[counter++] = entry.getValue().getStateID();
		}
		return mapArray;
	}

	/**
	 * State ID 배열에서 Map으로 변환
	 */
	private static void stateToBitMapFromStateIdArray(Map<BlockState, IBitBrush> stateToBitMap,
			int[] mapArray, IChiselAndBitsAPI api) {
		for (int i = 0; i < mapArray.length; i += 2) {
			BlockState state = Block.stateById(mapArray[i]);
			if (!isAir(state)) {
				try {
					stateToBitMap.put(state, api.createBrushFromState(Block.stateById(mapArray[i + 1])));
				} catch (Exception e) {
					// InvalidBitItem
				}
			}
		}
	}

	/**
	 * Map을 NBT에 저장
	 */
	public static void writeStateToBitMapToNBT(ItemStack bitStack, String key,
			Map<BlockState, IBitBrush> stateToBitMap, boolean saveStatesById) {
		if (!bitStack.hasTag()) {
			return;
		}

		CompoundTag nbt = bitStack.getOrCreateTag();
		if (saveStatesById) {
			writeObjectToNBT(nbt, key + 0, stateToBitMapToStateIdArray(stateToBitMap));
			nbt.remove(key + 1);
			nbt.remove(key + 2);
			nbt.remove(key + 3);
		} else {
			// Non-ID based storage: Store as registry name strings for better cross-version compatibility
			// Format: "stateRegistryName1,bitStateId1;stateRegistryName2,bitStateId2;..."
			StringBuilder sb = new StringBuilder();
			for (Map.Entry<BlockState, IBitBrush> entry : stateToBitMap.entrySet()) {
				if (sb.length() > 0) sb.append(";");
				String stateStr = getStringFromState(entry.getKey());
				int bitStateId = entry.getValue() != null ? entry.getValue().getStateID() : 0;
				sb.append(stateStr).append(",").append(bitStateId);
			}
			nbt.putString(key + 2, sb.toString());
			nbt.remove(key + 0);
			nbt.remove(key + 1);
			nbt.remove(key + 3);
		}
	}

	/**
	 * NBT에서 Map 읽기
	 */
	public static Map<BlockState, IBitBrush> readStateToBitMapFromNBT(IChiselAndBitsAPI api,
			ItemStack bitStack, String key) {
		Map<BlockState, IBitBrush> stateToBitMap = new HashMap<>();
		if (!bitStack.hasTag()) {
			return stateToBitMap;
		}

		CompoundTag nbt = bitStack.getOrCreateTag();
		boolean saveStatesById = !nbt.contains(key + 2);

		if (saveStatesById) {
			if (!nbt.contains(key + 0)) {
				return stateToBitMap;
			}

			int[] mapArray = (int[]) readObjectFromNBT(nbt, key + 0);
			if (mapArray == null) {
				return stateToBitMap;
			}

			stateToBitMapFromStateIdArray(stateToBitMap, mapArray, api);
		} else {
			// Non-ID based loading: Parse from registry name strings
			if (!nbt.contains(key + 2)) {
				return stateToBitMap;
			}
			String data = nbt.getString(key + 2);
			if (data.isEmpty()) {
				return stateToBitMap;
			}
			String[] entries = data.split(";");
			for (String entry : entries) {
				String[] parts = entry.split(",");
				if (parts.length >= 2) {
					BlockState state = getStateFromString(parts[0]);
					if (state != null && !isAir(state)) {
						try {
							int bitStateId = Integer.parseInt(parts[1]);
							IBitBrush brush = api.createBrushFromState(Block.stateById(bitStateId));
							stateToBitMap.put(state, brush);
						} catch (Exception e) {
							// Ignore invalid entries
						}
					}
				}
			}
		}
		return stateToBitMap;
	}

	/**
	 * Model BitMap에서 엔트리 문자열 배열 가져오기
	 */
	public static String[] getEntryStringsFromModelBitMap(Map<BlockState, IBitBrush> stateToBitMap) {
		if (stateToBitMap == null || stateToBitMap.isEmpty()) {
			return new String[0];
		}
		List<String> entries = new ArrayList<>();
		for (Map.Entry<BlockState, IBitBrush> entry : stateToBitMap.entrySet()) {
			BlockState state = entry.getKey();
			IBitBrush bit = entry.getValue();
			String stateStr = getStringFromState(state);
			String bitStr = bit != null ? String.valueOf(bit.getStateID()) : "null";
			entries.add(stateStr + "=" + bitStr);
		}
		return entries.toArray(new String[0]);
	}

	/**
	 * 객체 압축
	 */
	private static byte[] compressObject(Object object) throws IOException {
		ByteArrayOutputStream byteStream = new ByteArrayOutputStream();
		ObjectOutputStream objectStream = new ObjectOutputStream(new DeflaterOutputStream(byteStream));
		objectStream.writeObject(object);
		objectStream.close();
		return byteStream.toByteArray();
	}

	/**
	 * 객체 압축 해제
	 */
	private static Object decompressObject(byte[] bytes) throws IOException, ClassNotFoundException {
		return (new ObjectInputStream(new InflaterInputStream(new ByteArrayInputStream(bytes)))).readObject();
	}

	/**
	 * 객체를 NBT에 저장
	 */
	private static void writeObjectToNBT(CompoundTag nbt, String key, Object object) {
		try {
			nbt.putByteArray(key, compressObject(object));
		} catch (IOException e) {
		}
	}

	/**
	 * NBT에서 객체 읽기
	 */
	private static Object readObjectFromNBT(CompoundTag nbt, String key) {
		try {
			return decompressObject(nbt.getByteArray(key));
		} catch (ClassNotFoundException | IOException e) {
		}
		return null;
	}

	/**
	 * ByteBuf에서 객체 읽기
	 */
	@SuppressWarnings("unused")
	private static Object objectFromBytes(ByteBuf buffer) {
		int length = buffer.readInt();
		if (length == 0) {
			return null;
		}

		try {
			byte[] bytes = new byte[length];
			buffer.readBytes(bytes);
			return decompressObject(bytes);
		} catch (ClassNotFoundException | IOException e) {
		}
		return null;
	}

	/**
	 * 객체를 ByteBuf로 쓰기
	 */
	@SuppressWarnings("unused")
	private static void objectToBytes(ByteBuf buffer, Object object) {
		try {
			byte[] bytes = compressObject(object);
			buffer.writeInt(bytes.length);
			buffer.writeBytes(bytes);
		} catch (IOException e) {
			buffer.writeInt(0);
		}
	}

	/**
	 * 블록 상태 저장
	 */
	public static void saveBlockStates(IChiselAndBitsAPI api, Player player, Level level,
			AABB box, CompoundTag nbt) {
		if (level.isClientSide) {
			return;
		}

		int[] stateIDs = new int[4096];
		int index = 0;
		int diffX = 16 - (int) (box.maxX - box.minX);
		int diffZ = 16 - (int) (box.maxZ - box.minZ);
		int halfDiffX = diffX / 2;
		int halfDiffZ = diffZ / 2;
		int minX = (int) (box.minX - halfDiffX);
		int maxX = (int) (box.maxX + (diffX - halfDiffX));
		int minZ = (int) (box.minZ - halfDiffZ);
		int maxZ = (int) (box.maxZ + (diffZ - halfDiffZ));
		BlockState airState = Blocks.AIR.defaultBlockState();

		for (int x = minX; x < maxX; x++) {
			for (int y = (int) box.minY; y < box.minY + 16; y++) {
				for (int z = minZ; z < maxZ; z++) {
					BlockState state;
					if (y <= box.maxY && x >= box.minX && x <= box.maxX && z >= box.minZ && z <= box.maxZ) {
						BlockPos pos = new BlockPos(x, y, z);
						state = level.getBlockState(pos);
						if (api.isBlockChiseled(level, pos) && state.getBlock() instanceof IMultiStateBlock) {
							state = ((IMultiStateBlock) state.getBlock()).getPrimaryState(level, pos);
						}
					} else {
						state = airState;
					}
					stateIDs[index++] = Block.getId(state);
				}
			}
		}

		String key = "SavedStates"; // NBTKeys.SAVED_STATES
		writeObjectToNBT(nbt, key, stateIDs);
	}

	/**
	 * 공기인지 확인
	 */
	public static boolean isAir(BlockState state) {
		return state.isAir();
	}

	/**
	 * 공기인지 확인
	 */
	public static boolean isAir(Block block) {
		return block == Blocks.AIR;
	}

	/**
	 * BlockState를 ByteBuf로 쓰기
	 */
	public static void stateToBytes(ByteBuf buffer, BlockState state) {
		buffer.writeInt(Block.getId(state));
	}

	/**
	 * ByteBuf에서 BlockState 읽기
	 */
	public static BlockState stateFromBytes(ByteBuf buffer) {
		return Block.stateById(buffer.readInt());
	}

	/**
	 * Map<BlockState, IBitBrush>를 ByteBuf로 쓰기
	 */
	public static void stateToBitMapToBytes(ByteBuf buffer, Map<BlockState, IBitBrush> stateToBitMap) {
		if (stateToBitMap == null) {
			buffer.writeInt(0);
			return;
		}
		buffer.writeInt(stateToBitMap.size());
		for (Map.Entry<BlockState, IBitBrush> entry : stateToBitMap.entrySet()) {
			stateToBytes(buffer, entry.getKey());
			IBitBrush bit = entry.getValue();
			boolean hasBit = bit != null;
			buffer.writeBoolean(hasBit);
			if (hasBit) {
				ItemStack bitStack = bit.getItemStack(1);
				// Write item stack NBT
				CompoundTag tag = new CompoundTag();
				bitStack.save(tag);
				byte[] bytes = new byte[0];
				try {
					bytes = compressObject(tag);
				} catch (Exception e) {
				}
				buffer.writeInt(bytes.length);
				buffer.writeBytes(bytes);
			}
		}
	}

	/**
	 * ByteBuf에서 Map<BlockState, IBitBrush> 읽기
	 */
	public static Map<BlockState, IBitBrush> stateToBitMapFromBytes(ByteBuf buffer) {
		Map<BlockState, IBitBrush> map = new HashMap<>();
		int size = buffer.readInt();
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		for (int i = 0; i < size; i++) {
			BlockState state = stateFromBytes(buffer);
			boolean hasBit = buffer.readBoolean();
			IBitBrush bit = null;
			if (hasBit) {
				int len = buffer.readInt();
				byte[] bytes = new byte[len];
				buffer.readBytes(bytes);
				try {
					CompoundTag tag = (CompoundTag) decompressObject(bytes);
					ItemStack bitStack = ItemStack.of(tag);
					if (api != null && !bitStack.isEmpty()) {
						bit = api.createBrush(bitStack);
					}
				} catch (Exception e) {
				}
			}
			if (state != null) {
				map.put(state, bit);
			}
		}
		return map;
	}

	/**
	 * 문자열에서 BlockState 가져오기
	 * Supports formats:
	 * - "minecraft:stone" -> defaultBlockState
	 * - "minecraft:stone:3" -> legacy meta format (converted to default state in 1.20.4)
	 * - "minecraft:oak_log[axis=y]" -> modern property format
	 */
	public static BlockState getStateFromString(String stateString) {
		if (stateString.isEmpty()) {
			return null;
		}

		// Check for modern property format: "namespace:block[property=value,...]"
		int propStart = stateString.indexOf('[');
		int propEnd = stateString.lastIndexOf(']');
		String blockId = stateString;
		String properties = null;
		
		if (propStart > 0 && propEnd > propStart) {
			blockId = stateString.substring(0, propStart);
			properties = stateString.substring(propStart + 1, propEnd);
		} else {
			// Legacy meta format: "namespace:block:meta"
			// Count colons to determine format
			int firstColon = stateString.indexOf(':');
			int lastColon = stateString.lastIndexOf(':');
			if (firstColon != lastColon && lastColon > firstColon) {
				// Has two colons, last part might be meta
				try {
					Integer.parseInt(stateString.substring(lastColon + 1));
					// Successfully parsed as int, this is legacy meta format
					blockId = stateString.substring(0, lastColon);
					// Meta is ignored in 1.20.4+, defaultBlockState will be used
				} catch (NumberFormatException e) {
					// Not a number, use full string as block ID
				}
			}
		}

		ResourceLocation id = new ResourceLocation(blockId);
		Block block = BuiltInRegistries.BLOCK.get(id);
		if (block == null || block == Blocks.AIR) {
			return null;
		}

		BlockState state = block.defaultBlockState();
		
		// Parse and apply modern property format
		if (properties != null && !properties.isEmpty()) {
			String[] propPairs = properties.split(",");
			for (String pair : propPairs) {
				String[] keyValue = pair.split("=");
				if (keyValue.length == 2) {
					String propName = keyValue[0].trim();
					String propValue = keyValue[1].trim();
					// Try to set the property on the state
					for (net.minecraft.world.level.block.state.properties.Property<?> prop : state.getProperties()) {
						if (prop.getName().equals(propName)) {
							state = setPropertyValue(state, prop, propValue);
							break;
						}
					}
				}
			}
		}
		
		return state;
	}

	@SuppressWarnings("unchecked")
	private static <T extends Comparable<T>> BlockState setPropertyValue(BlockState state, 
			net.minecraft.world.level.block.state.properties.Property<T> property, String value) {
		try {
			java.util.Optional<T> optValue = property.getValue(value);
			if (optValue.isPresent()) {
				return state.setValue(property, optValue.get());
			}
		} catch (Exception e) {
			// Ignore invalid property values
		}
		return state;
	}

	/**
	 * BlockState를 문자열로 변환
	 */
	public static String getStringFromState(BlockState state) {
		if (state == null) {
			return "minecraft:air";
		}

		Block block = state.getBlock();
		ResourceLocation regName = BuiltInRegistries.BLOCK.getKey(block);

		return regName.toString();
	}

	/**
	 * ByteBuf에 null 체크
	 */
	public static boolean notNullToBuffer(ByteBuf buffer, Object object) {
		boolean notNull = object != null;
		buffer.writeBoolean(notNull);
		return notNull;
	}

	/**
	 * Read states from NBT into state map and state array
	 */
	public static void readStatesFromNBT(CompoundTag nbt, Map<BlockState, Integer> stateMap, BlockState[][][] stateArray) {
		if (nbt == null) return;
		
		String key = "SavedStates";
		if (!nbt.contains(key + 0)) {
			// Initialize with air
			BlockState airState = Blocks.AIR.defaultBlockState();
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						stateArray[x][y][z] = airState;
					}
				}
			}
			return;
		}

		int[] stateIDs = (int[]) readObjectFromNBT(nbt, key + 0);
		if (stateIDs == null || stateIDs.length != 4096) {
			BlockState airState = Blocks.AIR.defaultBlockState();
			for (int x = 0; x < 16; x++) {
				for (int y = 0; y < 16; y++) {
					for (int z = 0; z < 16; z++) {
						stateArray[x][y][z] = airState;
					}
				}
			}
			return;
		}

		int index = 0;
		for (int x = 0; x < 16; x++) {
			for (int y = 0; y < 16; y++) {
				for (int z = 0; z < 16; z++) {
					BlockState state = Block.stateById(stateIDs[index++]);
					stateArray[x][y][z] = state;
					if (!isAir(state)) {
						stateMap.merge(state, 1, Integer::sum);
					}
				}
			}
		}
	}

	/**
	 * Check if two sorted bit maps are identical
	 */
	public static boolean areSortedBitMapsIdentical(LinkedHashMap<?, ?> map1, LinkedHashMap<?, ?> map2) {
		if (map1 == null && map2 == null) return true;
		if (map1 == null || map2 == null) return false;
		if (map1.size() != map2.size()) return false;

		Iterator<?> it1 = map1.entrySet().iterator();
		Iterator<?> it2 = map2.entrySet().iterator();

		while (it1.hasNext() && it2.hasNext()) {
			Map.Entry<?, ?> e1 = (Map.Entry<?, ?>) it1.next();
			Map.Entry<?, ?> e2 = (Map.Entry<?, ?>) it2.next();

			Object key1 = e1.getKey();
			Object key2 = e2.getKey();
			Object val1 = e1.getValue();
			Object val2 = e2.getValue();

			if (!Objects.equals(key1, key2)) return false;
			
			// Compare IBitBrush by state ID
			if (val1 instanceof IBitBrush && val2 instanceof IBitBrush) {
				if (((IBitBrush) val1).getStateID() != ((IBitBrush) val2).getStateID()) return false;
			} else if (!Objects.equals(val1, val2)) {
				return false;
			}
		}
		return true;
	}

	/**
	 * Check if an ItemStack has bit maps in its NBT
	 */
	public static boolean hasBitMapsInNbt(ItemStack stack) {
		if (stack.isEmpty() || !stack.hasTag()) return false;
		CompoundTag nbt = stack.getTag();
		return nbt.contains("StateToBitMapPermanent0") || nbt.contains("BlockToBitMapPermanent0");
	}

	/**
	 * Clear all bit maps from NBT
	 */
	public static void clearAllBitMapsFromNbt(ItemStack stack) {
		if (stack.isEmpty() || !stack.hasTag()) return;
		CompoundTag nbt = stack.getTag();
		for (int i = 0; i < 4; i++) {
			nbt.remove("StateToBitMapPermanent" + i);
			nbt.remove("BlockToBitMapPermanent" + i);
		}
	}

	/**
	 * Get model bit map from entry strings
	 */
	public static Map<BlockState, IBitBrush> getModelBitMapFromEntryStrings(String[] entryStrings) {
		Map<BlockState, IBitBrush> map = new HashMap<>();
		if (entryStrings == null) return map;

		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		if (api == null) return map;

		for (String entry : entryStrings) {
			if (entry == null || entry.isEmpty()) continue;
			int eqIndex = entry.indexOf('=');
			if (eqIndex < 0) continue;

			String stateStr = entry.substring(0, eqIndex);
			String bitStr = entry.substring(eqIndex + 1);

			BlockState state = getStateFromString(stateStr);
			if (state == null || isAir(state)) continue;

			try {
				if (!"null".equals(bitStr)) {
					int stateId = Integer.parseInt(bitStr);
					IBitBrush brush = api.createBrushFromState(Block.stateById(stateId));
					map.put(state, brush);
				}
			} catch (Exception e) {
				// Ignore invalid entries
			}
		}
		return map;
	}
}