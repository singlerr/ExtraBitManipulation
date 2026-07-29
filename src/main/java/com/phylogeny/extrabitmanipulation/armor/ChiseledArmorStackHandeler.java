package com.phylogeny.extrabitmanipulation.armor;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;
import org.joml.Vector3fc;

/** Builds the chiseled-armor inventory model from native 26.2 item render states. */
public final class ChiseledArmorStackHandeler implements ItemModel
{
	private static final Map<CompoundTag, DataChiseledArmorPiece> ARMOR_DATA_CACHE = new HashMap<>();
	private static final CompositeSpecialRenderer COMPOSITE_RENDERER = new CompositeSpecialRenderer();
	private static final Vector3fc[] UNIT_EXTENTS = boxExtents(0, 0, 0, 1, 1, 1);

	private final ItemModel fallback;
	private final ModelRenderProperties properties;
	private final Matrix4fc bakeTransformation;

	public ChiseledArmorStackHandeler(ItemModel fallback, ModelRenderProperties properties, Matrix4fc bakeTransformation)
	{
		this.fallback = fallback;
		this.properties = properties;
		this.bakeTransformation = bakeTransformation;
	}

	public static void clearModelMap()
	{
		ARMOR_DATA_CACHE.clear();
	}

	public static void removeFromModelMap(CompoundTag nbt)
	{
		ARMOR_DATA_CACHE.remove(nbt);
		CompoundTag nestedArmorData = nbt.getCompoundOrEmpty(NBTKeys.ARMOR_DATA);
		if (!nestedArmorData.isEmpty())
			ARMOR_DATA_CACHE.remove(nestedArmorData);
	}

	@Override
	public void update(ItemStackRenderState renderState, ItemStack stack, ItemModelResolver resolver,
			ItemDisplayContext displayContext, ClientLevel level, ItemOwner itemOwner, int seed)
	{
		CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
		if (customData == null || !shouldRenderCustom())
		{
			fallback.update(renderState, stack, resolver, displayContext, level, itemOwner, seed);
			return;
		}

		CompoundTag armorData = customData.copyTag().getCompoundOrEmpty(NBTKeys.ARMOR_DATA);
		if (!armorData.getBooleanOr(NBTKeys.ARMOR_NOT_EMPTY, false))
		{
			fallback.update(renderState, stack, resolver, displayContext, level, itemOwner, seed);
			return;
		}

		DataChiseledArmorPiece armorPiece = resolveArmorPiece(armorData);
		CompositeRenderData composite = armorPiece == null
				? null
				: createRenderData(armorPiece, stack.hasFoil(), resolver, level, itemOwner, seed);
		if (composite == null)
		{
			fallback.update(renderState, stack, resolver, displayContext, level, itemOwner, seed);
			return;
		}

		renderState.appendModelIdentityElement(this);
		renderState.appendModelIdentityElement(armorData);
		ItemStackRenderState.LayerRenderState layer = renderState.newLayer();
		layer.setExtents(composite::extents);
		layer.setLocalTransform(bakeTransformation);
		layer.setupSpecialModel(COMPOSITE_RENDERER, composite);
		properties.applyToLayer(layer, displayContext);
		if (stack.hasFoil())
			renderState.setAnimated();
	}

	static DataChiseledArmorPiece resolveArmorPiece(CompoundTag armorData)
	{
		int armorTypeOrdinal = armorData.getIntOr(NBTKeys.ARMOR_TYPE, -1);
		var armorTypes = com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType.values();
		if (armorTypeOrdinal < 0 || armorTypeOrdinal >= armorTypes.length)
			return null;

		CompoundTag cacheKey = armorData.copy();
		return ARMOR_DATA_CACHE.computeIfAbsent(cacheKey,
				ignored -> DataChiseledArmorPiece.fromArmorData(cacheKey, armorTypes[armorTypeOrdinal]));
	}

	private static CompositeRenderData createRenderData(DataChiseledArmorPiece armorPiece, boolean parentFoil,
			ItemModelResolver resolver, ClientLevel level, ItemOwner itemOwner, int seed)
	{
		List<RenderPart> parts = new ArrayList<>();
		float[] bounds = {Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY,
				Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY};
		boolean[] hasExtent = {false};

		for (int partIndex = 0; partIndex < armorPiece.getArmorType().getMovingpartCount(); partIndex++)
		{
			List<ArmorItem> armorItems = armorPiece.getArmorItemsForPart(partIndex);
			for (int itemIndex = 0; itemIndex < armorItems.size(); itemIndex++)
			{
				ArmorItem armorItem = armorItems.get(itemIndex);
				if (armorItem.isEmpty())
					continue;

				ItemStack childStack = armorItem.getStack();
				if (parentFoil && !childStack.hasFoil())
				{
					childStack = childStack.copy();
					childStack.set(DataComponents.ENCHANTMENT_GLINT_OVERRIDE, true);
				}

				ItemStackRenderState childState = new ItemStackRenderState();
				resolver.updateForTopItem(childState, childStack, ItemDisplayContext.NONE, level, itemOwner,
						seed + partIndex * 31 + itemIndex);
				if (childState.isEmpty())
					continue;

				Matrix4f transform = createPartTransform(armorPiece, armorItem, partIndex);
				childState.visitExtents(extent -> includeExtent(new Vector3f(extent).mulPosition(transform), bounds, hasExtent));
				parts.add(new RenderPart(childState, transform));
			}
		}

		if (parts.isEmpty() || !hasExtent[0])
			return null;

		float maxDimension = Math.max(bounds[3] - bounds[0], Math.max(bounds[4] - bounds[1], bounds[5] - bounds[2]));
		if (!(maxDimension > 0.0F) || !Float.isFinite(maxDimension))
			return null;

		float scale = 1.0F / maxDimension;
		float translationX = 0.5F - (bounds[3] + bounds[0]) * 0.5F * scale;
		float translationY = 0.5F - (bounds[4] + bounds[1]) * 0.5F * scale;
		float translationZ = 0.5F - (bounds[5] + bounds[2]) * 0.5F * scale;
		Matrix4f normalization = new Matrix4f().translate(translationX, translationY, translationZ).scale(scale);

		List<RenderPart> normalizedParts = new ArrayList<>(parts.size());
		for (RenderPart part : parts)
			normalizedParts.add(new RenderPart(part.state(), new Matrix4f(normalization).mul(part.transform())));

		Vector3f normalizedMin = new Vector3f(bounds[0], bounds[1], bounds[2]).mulPosition(normalization);
		Vector3f normalizedMax = new Vector3f(bounds[3], bounds[4], bounds[5]).mulPosition(normalization);
		return new CompositeRenderData(List.copyOf(normalizedParts), boxExtents(normalizedMin.x, normalizedMin.y,
				normalizedMin.z, normalizedMax.x, normalizedMax.y, normalizedMax.z));
	}

	private static Matrix4f createPartTransform(DataChiseledArmorPiece armorPiece, ArmorItem armorItem, int partIndex)
	{
		var armorType = armorPiece.getArmorType();
		float scale = 1.0F + Configs.armorZFightingBufferScale;
		if (armorType == com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType.BOOTS && partIndex == 0
				|| armorType == com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType.LEGGINGS && partIndex == 1)
			scale += Configs.armorZFightingBufferScaleRightLegOrFoot;

		float offset = switch (armorType)
		{
			case CHESTPLATE -> 6.0F;
			case BOOTS -> 3.9F;
			default -> 2.0F;
		};
		float offsetX = partIndex == 0 ? 0.0F : com.phylogeny.extrabitmanipulation.reference.Utility.PIXEL_F
				* (partIndex == 1 ? offset : -offset);
		float offsetY = armorType == com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType.LEGGINGS
				&& partIndex == 0 ? 1.0F : 0.0F;

		Matrix4f transform = new Matrix4f().translate(offsetX, offsetY, 0.0F).scale(scale);
		GlOperation.apply(armorPiece.getGlobalGlOperations(true), transform);
		armorItem.applyOperations(transform);
		GlOperation.apply(armorPiece.getGlobalGlOperations(false), transform);
		return transform.translate(-0.5F, -0.5F, -0.5F);
	}

	private static void includeExtent(Vector3fc extent, float[] bounds, boolean[] hasExtent)
	{
		bounds[0] = Math.min(bounds[0], extent.x());
		bounds[1] = Math.min(bounds[1], extent.y());
		bounds[2] = Math.min(bounds[2], extent.z());
		bounds[3] = Math.max(bounds[3], extent.x());
		bounds[4] = Math.max(bounds[4], extent.y());
		bounds[5] = Math.max(bounds[5], extent.z());
		hasExtent[0] = true;
	}

	private static Vector3fc[] boxExtents(float minX, float minY, float minZ, float maxX, float maxY, float maxZ)
	{
		return new Vector3fc[] {
				new Vector3f(minX, minY, minZ), new Vector3f(maxX, minY, minZ),
				new Vector3f(minX, maxY, minZ), new Vector3f(maxX, maxY, minZ),
				new Vector3f(minX, minY, maxZ), new Vector3f(maxX, minY, maxZ),
				new Vector3f(minX, maxY, maxZ), new Vector3f(maxX, maxY, maxZ)
		};
	}

	private static boolean shouldRenderCustom()
	{
		ArmorStackModelRenderMode mode = Configs.armorStackModelRenderMode;
		if (mode == null || mode == ArmorStackModelRenderMode.ALWAYS_DEFAULT_MODEL)
			return false;
		if (mode == ArmorStackModelRenderMode.ALWAYS_CUSTOM_MODEL)
			return true;

		Minecraft minecraft = Minecraft.getInstance();
		boolean shiftDown = InputConstants.isKeyDown(minecraft.getWindow(), InputConstants.KEY_LSHIFT)
				|| InputConstants.isKeyDown(minecraft.getWindow(), InputConstants.KEY_RSHIFT);
		return mode == ArmorStackModelRenderMode.CUSTOM_MODEL_IF_HOLDING_SHIFT ? shiftDown : !shiftDown;
	}

	private record RenderPart(ItemStackRenderState state, Matrix4fc transform) {}

	private record CompositeRenderData(List<RenderPart> parts, Vector3fc[] extents) {}

	private static final class CompositeSpecialRenderer implements SpecialModelRenderer<CompositeRenderData>
	{
		@Override
		public void submit(CompositeRenderData data, PoseStack poseStack, SubmitNodeCollector collector,
				int packedLight, int packedOverlay, boolean foil, int outlineColor)
		{
			for (RenderPart part : data.parts())
			{
				poseStack.pushPose();
				poseStack.mulPose(part.transform());
				part.state().submit(poseStack, collector, packedLight, packedOverlay, outlineColor);
				poseStack.popPose();
			}
		}

		@Override
		public void getExtents(Consumer<Vector3fc> output)
		{
			for (Vector3fc extent : UNIT_EXTENTS)
				output.accept(extent);
		}

		@Override
		public CompositeRenderData extractArgument(ItemStack stack)
		{
			throw new UnsupportedOperationException("Composite render data requires an ItemModelResolver");
		}
	}

	public enum ArmorStackModelRenderMode
	{
		DEFAULT_MODEL_IF_HOLDING_SHIFT,
		CUSTOM_MODEL_IF_HOLDING_SHIFT,
		ALWAYS_CUSTOM_MODEL,
		ALWAYS_DEFAULT_MODEL
	}
}
