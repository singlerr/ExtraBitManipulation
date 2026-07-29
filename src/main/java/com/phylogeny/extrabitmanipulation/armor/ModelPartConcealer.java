package com.phylogeny.extrabitmanipulation.armor;

import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ModelMovingPart;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.nbt.CompoundTag;

public final class ModelPartConcealer
{
	private final Set<ModelMovingPart> concealedParts = EnumSet.noneOf(ModelMovingPart.class);
	private final Set<ModelMovingPart> concealedPartOverlays = EnumSet.noneOf(ModelMovingPart.class);

	public ModelPartConcealer() {}

	private ModelPartConcealer(byte[] parts, byte[] overlays)
	{
		addOrdinals(concealedParts, parts);
		addOrdinals(concealedPartOverlays, overlays);
	}

	public boolean isEmpty()
	{
		return concealedParts.isEmpty() && concealedPartOverlays.isEmpty();
	}

	public boolean isFull()
	{
		return concealedParts.size() == ModelMovingPart.values().length
				&& concealedPartOverlays.size() == ModelMovingPart.values().length;
	}

	public void saveToNBT(CompoundTag nbt)
	{
		saveParts(nbt, concealedParts, NBTKeys.ARMOR_CONCEALED_MODEL_PARTS);
		saveParts(nbt, concealedPartOverlays, NBTKeys.ARMOR_CONCEALED_MODEL_PART_OVERLAYS);
	}

	public static ModelPartConcealer loadFromNBT(CompoundTag nbt)
	{
		if (!nbt.contains(NBTKeys.ARMOR_CONCEALED_MODEL_PARTS)
				&& !nbt.contains(NBTKeys.ARMOR_CONCEALED_MODEL_PART_OVERLAYS))
			return null;

		ModelPartConcealer concealer = new ModelPartConcealer(
				nbt.getByteArray(NBTKeys.ARMOR_CONCEALED_MODEL_PARTS).orElseGet(() -> new byte[0]),
				nbt.getByteArray(NBTKeys.ARMOR_CONCEALED_MODEL_PART_OVERLAYS).orElseGet(() -> new byte[0]));
		return concealer.isEmpty() ? null : concealer;
	}

	public void merge(ModelPartConcealer concealer)
	{
		if (concealer == null)
			return;
		concealedParts.addAll(concealer.concealedParts);
		concealedPartOverlays.addAll(concealer.concealedPartOverlays);
	}

	public ModelPartConcealer copy()
	{
		return new ModelPartConcealer(toByteArray(concealedParts), toByteArray(concealedPartOverlays));
	}

	public boolean contains(ModelMovingPart part, boolean overlay)
	{
		return (overlay ? concealedPartOverlays : concealedParts).contains(part);
	}

	public void addOrRemove(int partIndex, boolean overlay, boolean remove)
	{
		ModelMovingPart[] parts = ModelMovingPart.values();
		if (partIndex < 0 || partIndex >= parts.length)
			return;

		Set<ModelMovingPart> target = overlay ? concealedPartOverlays : concealedParts;
		if (remove)
			target.remove(parts[partIndex]);
		else
			target.add(parts[partIndex]);
	}

	private static void saveParts(CompoundTag nbt, Set<ModelMovingPart> parts, String key)
	{
		byte[] values = toByteArray(parts);
		if (values.length == 0)
			nbt.remove(key);
		else
			nbt.putByteArray(key, values);
	}

	private static byte[] toByteArray(Set<ModelMovingPart> parts)
	{
		byte[] values = new byte[parts.size()];
		int index = 0;
		for (ModelMovingPart part : parts)
			values[index++] = (byte) part.ordinal();
		return values;
	}

	private static void addOrdinals(Set<ModelMovingPart> target, byte[] ordinals)
	{
		ModelMovingPart[] parts = ModelMovingPart.values();
		for (byte ordinal : ordinals)
			if (ordinal >= 0 && ordinal < parts.length)
				target.add(parts[ordinal]);
	}
}
