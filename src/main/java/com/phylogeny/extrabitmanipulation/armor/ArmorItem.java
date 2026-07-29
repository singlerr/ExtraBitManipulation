package com.phylogeny.extrabitmanipulation.armor;

import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;

public final class ArmorItem
{
	private final List<GlOperation> glOperations = new ArrayList<>();
	private ItemStack stack;

	public ArmorItem()
	{
		stack = ItemStack.EMPTY;
	}

	public ArmorItem(ItemStack stack)
	{
		this.stack = stack;
	}

	public ArmorItem(CompoundTag nbt)
	{
		stack = ItemStackHelper.loadStackFromNBT(nbt, NBTKeys.ARMOR_ITEM);
		GlOperation.loadListFromNBT(nbt, NBTKeys.ARMOR_GL_OPERATIONS, glOperations);
	}

	public void addGlOperation(GlOperation glOperation)
	{
		glOperations.add(glOperation);
	}

	public void addGlOperation(int index, GlOperation glOperation)
	{
		glOperations.add(index, glOperation);
	}

	public void removeGlOperation(int index)
	{
		glOperations.remove(index);
	}

	public List<GlOperation> getGlOperations()
	{
		return new ArrayList<>(glOperations);
	}

	public void applyOperations(Matrix4f matrix)
	{
		GlOperation.apply(glOperations, matrix);
	}

	public boolean isEmpty()
	{
		return stack.isEmpty();
	}

	public void saveToNBT(CompoundTag nbt)
	{
		ItemStackHelper.saveStackToNBT(nbt, stack, NBTKeys.ARMOR_ITEM);
		GlOperation.saveListToNBT(nbt, NBTKeys.ARMOR_GL_OPERATIONS, glOperations);
	}

	public ItemStack getStack()
	{
		return stack;
	}

	public void setStack(ItemStack stack)
	{
		this.stack = stack;
	}
}
