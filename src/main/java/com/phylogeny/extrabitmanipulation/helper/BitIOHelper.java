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
			// TODO: 비 ID 기반 저장 구현 (덜 중요)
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
			// TODO: 비 ID 기반 로드 구현
		}
		return stateToBitMap;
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
	 * 문자열에서 BlockState 가져오기
	 */
	public static BlockState getStateFromString(String stateString) {
		if (stateString.isEmpty()) {
			return null;
		}

		int meta = -1;
		int i = stateString.lastIndexOf(":");
		if (i >= 0 && i < stateString.length() - 1) {
			try {
				meta = Integer.parseInt(stateString.substring(i + 1));
				stateString = stateString.substring(0, i);
			} catch (NumberFormatException e) {
			}
		}

		ResourceLocation id = new ResourceLocation(stateString);
		Block block = BuiltInRegistries.BLOCK.get(id);
		if (block == null || block == Blocks.AIR) {
			return null;
		}

		// TODO: meta 처리 (1.20.4에서는 states 사용)
		return block.defaultBlockState();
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
}