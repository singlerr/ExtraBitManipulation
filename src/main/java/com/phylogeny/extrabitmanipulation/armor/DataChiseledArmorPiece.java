package com.phylogeny.extrabitmanipulation.armor;

import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

public final class DataChiseledArmorPiece
{
	private final List<GlOperation> globalGlOperationsPre = new ArrayList<>();
	private final List<GlOperation> globalGlOperationsPost = new ArrayList<>();
	private final List<List<ArmorItem>> partItemLists;
	private final ArmorType armorType;

	public DataChiseledArmorPiece(ArmorType armorType)
	{
		this.armorType = armorType;
		partItemLists = new ArrayList<>(armorType.getMovingpartCount());
		for (int i = 0; i < armorType.getMovingpartCount(); i++)
			partItemLists.add(new ArrayList<>());
	}

	public DataChiseledArmorPiece(CompoundTag nbt, ArmorType armorType)
	{
		this(armorType);
		loadFromNBT(nbt);
	}

	public static DataChiseledArmorPiece fromArmorData(CompoundTag armorData, ArmorType armorType)
	{
		DataChiseledArmorPiece piece = new DataChiseledArmorPiece(armorType);
		piece.loadArmorData(armorData);
		return piece;
	}

	private List<GlOperation> getGlobalGlOperationsInternal(boolean isPre)
	{
		return isPre ? globalGlOperationsPre : globalGlOperationsPost;
	}

	public List<GlOperation> getGlobalGlOperations(boolean isPre)
	{
		return new ArrayList<>(getGlobalGlOperationsInternal(isPre));
	}

	public void addGlobalGlOperation(GlOperation glOperation, boolean isPre)
	{
		getGlobalGlOperationsInternal(isPre).add(glOperation);
	}

	public void addGlobalGlOperation(int index, GlOperation glOperation, boolean isPre)
	{
		getGlobalGlOperationsInternal(isPre).add(index, glOperation);
	}

	public void removeGlobalGlOperation(int index, boolean isPre)
	{
		getGlobalGlOperationsInternal(isPre).remove(index);
	}

	public void addItemToPart(int partIndex, ArmorItem armorItem)
	{
		if (!outOfPartRange(partIndex))
			partItemLists.get(partIndex).add(armorItem);
	}

	public void addItemToPart(int partIndex, int armorItemIndex, ArmorItem armorItem)
	{
		if (!outOfPartRange(partIndex))
			partItemLists.get(partIndex).add(armorItemIndex, armorItem);
	}

	public void removeItemFromPart(int partIndex, int armorItemIndex)
	{
		if (!outOfPartRange(partIndex))
			partItemLists.get(partIndex).remove(armorItemIndex);
	}

	public List<ArmorItem> getArmorItemsForPart(int partIndex)
	{
		return outOfPartRange(partIndex) ? List.of() : new ArrayList<>(partItemLists.get(partIndex));
	}

	public ArmorItem getArmorItemForPart(int partIndex, int armorItemIndex)
	{
		return outOfPartRange(partIndex) ? new ArmorItem() : partItemLists.get(partIndex).get(armorItemIndex);
	}

	public ArmorType getArmorType()
	{
		return armorType;
	}

	private boolean outOfPartRange(int partIndex)
	{
		return partIndex < 0 || partIndex >= partItemLists.size();
	}

	public void saveToNBT(CompoundTag nbt)
	{
		CompoundTag data = new CompoundTag();
		data.putInt(NBTKeys.ARMOR_TYPE, armorType.ordinal());
		ListTag movingParts = new ListTag();
		boolean empty = true;
		for (List<ArmorItem> partItems : partItemLists)
		{
			ListTag itemList = new ListTag();
			for (ArmorItem armorItem : partItems)
			{
				CompoundTag armorItemNbt = new CompoundTag();
				armorItem.saveToNBT(armorItemNbt);
				itemList.add(armorItemNbt);
				empty &= armorItem.isEmpty();
			}
			movingParts.add(itemList);
		}
		data.put(NBTKeys.ARMOR_PART_DATA, movingParts);
		data.putBoolean(NBTKeys.ARMOR_NOT_EMPTY, !empty);
		GlOperation.saveListToNBT(data, NBTKeys.ARMOR_GL_OPERATIONS_PRE, globalGlOperationsPre);
		GlOperation.saveListToNBT(data, NBTKeys.ARMOR_GL_OPERATIONS_POST, globalGlOperationsPost);
		nbt.put(NBTKeys.ARMOR_DATA, data);
	}

	public void loadFromNBT(CompoundTag nbt)
	{
		loadArmorData(ItemStackHelper.getArmorData(nbt));
	}

	private void loadArmorData(CompoundTag data)
	{
		ListTag movingParts = data.getListOrEmpty(NBTKeys.ARMOR_PART_DATA);
		for (int i = 0; i < Math.min(movingParts.size(), partItemLists.size()); i++)
		{
			ListTag itemList = movingParts.getListOrEmpty(i);
			List<ArmorItem> armorItems = partItemLists.get(i);
			armorItems.clear();
			for (CompoundTag armorItem : itemList.compoundStream().toList())
				armorItems.add(new ArmorItem(armorItem));
		}
		GlOperation.loadListFromNBT(data, NBTKeys.ARMOR_GL_OPERATIONS_PRE, globalGlOperationsPre);
		GlOperation.loadListFromNBT(data, NBTKeys.ARMOR_GL_OPERATIONS_POST, globalGlOperationsPost);
	}

	public static void setPartData(CompoundTag data, ListTag movingParts)
	{
		data.put(NBTKeys.ARMOR_PART_DATA, movingParts);
		boolean empty = true;
		for (Tag partTag : movingParts)
		{
			if (!(partTag instanceof ListTag itemList))
				continue;

			for (CompoundTag armorItem : itemList.compoundStream().toList())
			{
				if (!ItemStackHelper.loadStackFromNBT(armorItem, NBTKeys.ARMOR_ITEM).isEmpty())
				{
					empty = false;
					break;
				}
			}
			if (!empty)
				break;
		}
		data.putBoolean(NBTKeys.ARMOR_NOT_EMPTY, !empty);
	}
}
