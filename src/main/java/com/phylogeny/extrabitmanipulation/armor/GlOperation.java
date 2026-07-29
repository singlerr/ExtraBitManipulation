package com.phylogeny.extrabitmanipulation.armor;

import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import java.util.List;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class GlOperation
{
	private final GlOperationType type;
	private float x;
	private float y;
	private float z;
	private float angle;

	public enum GlOperationType
	{
		TRANSLATION("Translation"),
		ROTATION("Rotation"),
		SCALE("Scale");

		private final String name;

		GlOperationType(String name)
		{
			this.name = name;
		}

		public String getName()
		{
			return name;
		}
	}

	public GlOperation(GlOperationType type)
	{
		this.type = type;
	}

	public GlOperation(GlOperationType type, float x, float y, float z)
	{
		this(type);
		this.x = x;
		this.y = y;
		this.z = z;
	}

	public GlOperation(GlOperationType type, float x, float y, float z, float angle)
	{
		this(type, x, y, z);
		this.angle = angle;
	}

	public GlOperation(CompoundTag nbt)
	{
		GlOperationType[] values = GlOperationType.values();
		int ordinal = nbt.getIntOr(NBTKeys.ARMOR_GL_OPERATION_TYPE, 0);
		type = ordinal >= 0 && ordinal < values.length ? values[ordinal] : GlOperationType.TRANSLATION;
		x = nbt.getFloatOr(NBTKeys.ARMOR_GL_OPERATION_X, 0.0F);
		y = nbt.getFloatOr(NBTKeys.ARMOR_GL_OPERATION_Y, 0.0F);
		z = nbt.getFloatOr(NBTKeys.ARMOR_GL_OPERATION_Z, 0.0F);
		angle = nbt.getFloatOr(NBTKeys.ARMOR_GL_OPERATION_ANGLE, 0.0F);
	}

	public static GlOperation createTranslation(float x, float y, float z)
	{
		return new GlOperation(GlOperationType.TRANSLATION, x, y, z);
	}

	public static GlOperation createRotation(float angle, float x, float y, float z)
	{
		return new GlOperation(GlOperationType.ROTATION, x, y, z, angle);
	}

	public static GlOperation createScale(float x, float y, float z)
	{
		return new GlOperation(GlOperationType.SCALE, x, y, z);
	}

	public boolean hasData()
	{
		return x != 0 || y != 0 || z != 0 || type == GlOperationType.ROTATION && angle % 360 != 0;
	}

	public void apply(Matrix4f matrix)
	{
		switch (type)
		{
			case TRANSLATION -> matrix.translate(x, y, z);
			case ROTATION ->
			{
				Vector3f axis = new Vector3f(x, y, z);
				if (axis.lengthSquared() > 0.0F)
					matrix.rotate((float) Math.toRadians(angle), axis.normalize());
			}
			case SCALE -> matrix.scale(x, y, z);
		}
	}

	public static void apply(List<GlOperation> operations, Matrix4f matrix)
	{
		for (GlOperation operation : operations)
			operation.apply(matrix);
	}

	public void saveToNBT(CompoundTag nbt)
	{
		nbt.putInt(NBTKeys.ARMOR_GL_OPERATION_TYPE, type.ordinal());
		nbt.putFloat(NBTKeys.ARMOR_GL_OPERATION_X, x);
		nbt.putFloat(NBTKeys.ARMOR_GL_OPERATION_Y, y);
		nbt.putFloat(NBTKeys.ARMOR_GL_OPERATION_Z, z);
		nbt.putFloat(NBTKeys.ARMOR_GL_OPERATION_ANGLE, angle);
	}

	public static void saveListToNBT(CompoundTag nbt, String key, List<GlOperation> operations)
	{
		ListTag operationTags = new ListTag();
		for (GlOperation operation : operations)
		{
			CompoundTag operationTag = new CompoundTag();
			operation.saveToNBT(operationTag);
			operationTags.add(operationTag);
		}
		nbt.put(key, operationTags);
	}

	public static void loadListFromNBT(CompoundTag nbt, String key, List<GlOperation> operations)
	{
		operations.clear();
		for (CompoundTag operationTag : nbt.getListOrEmpty(key).compoundStream().toList())
			operations.add(new GlOperation(operationTag));
	}

	public GlOperationType getType()
	{
		return type;
	}

	public float getX()
	{
		return x;
	}

	public void setX(float x)
	{
		this.x = x;
	}

	public float getY()
	{
		return y;
	}

	public void setY(float y)
	{
		this.y = y;
	}

	public float getZ()
	{
		return z;
	}

	public void setZ(float z)
	{
		this.z = z;
	}

	public float getAngle()
	{
		return angle;
	}

	public void setAngle(float angle)
	{
		this.angle = angle;
	}
}
