package com.phylogeny.extrabitmanipulation.armor;

import com.google.common.primitives.Bytes;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ModelMovingPart;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/**
 * ModelPartConcealer - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 모델 파트 숨김 처리기
 */
@Environment(EnvType.CLIENT)
public class ModelPartConcealer {

	private Set<ModelMovingPart> concealedParts = new HashSet<>();
	private Set<ModelMovingPart> concealedPartOverlays = new HashSet<>();
	private Set<ModelMovingPart> concealedPartsCombined = new HashSet<>();
	private Map<ModelMovingPart, Boolean> originalVisibility = new HashMap<>();

	public ModelPartConcealer() {
	}

	private ModelPartConcealer(byte[] concealedParts, byte[] concealedPartOverlays) {
		concealedPartsCombined.addAll(this.concealedParts = indexArrayToPartSet(concealedParts));
		concealedPartsCombined.addAll(this.concealedPartOverlays = indexArrayToPartSet(concealedPartOverlays));
	}

	private Set<ModelMovingPart> indexArrayToPartSet(byte[] parts) {
		return IntStream.range(0, parts.length)
				.mapToObj(index -> ModelMovingPart.values()[parts[index]])
				.collect(Collectors.toSet());
	}

	public boolean isEmpty() {
		return concealedPartsCombined.isEmpty();
	}

	public boolean isFull() {
		return concealedParts.size() == ModelMovingPart.values().length
				&& concealedPartOverlays.size() == ModelMovingPart.values().length;
	}

	private byte[] partsToByteArray(Set<ModelMovingPart> parts) {
		return Bytes.toArray(parts.stream()
				.map(part -> (byte) part.ordinal())
				.collect(Collectors.toSet()));
	}

	public void saveToNBT(CompoundTag nbt) {
		savePartsToNBT(nbt, this.concealedParts, NBTKeys.ARMOR_CONCEALED_MODEL_PARTS);
		savePartsToNBT(nbt, this.concealedPartOverlays, NBTKeys.ARMOR_CONCEALED_MODEL_PART_OVERLAYS);
	}

	private void savePartsToNBT(CompoundTag nbt, Set<ModelMovingPart> parts, String key) {
		byte[] partsArray = partsToByteArray(parts);
		if (partsArray.length > 0) {
			nbt.putByteArray(key, partsArray);
		} else {
			nbt.remove(key);
		}
	}

	@Nullable
	public static ModelPartConcealer loadFromNBT(CompoundTag nbt) {
		if (!nbt.contains(NBTKeys.ARMOR_CONCEALED_MODEL_PARTS)
				&& !nbt.contains(NBTKeys.ARMOR_CONCEALED_MODEL_PART_OVERLAYS)) {
			return null;
		}

		byte[] concealedParts = nbt.getByteArray(NBTKeys.ARMOR_CONCEALED_MODEL_PARTS);
		byte[] concealedPartOverlays = nbt.getByteArray(NBTKeys.ARMOR_CONCEALED_MODEL_PART_OVERLAYS);
		return concealedParts.length > 0 || concealedPartOverlays.length > 0
				? new ModelPartConcealer(concealedParts, concealedPartOverlays).copy()
				: null;
	}

	public void merge(@Nullable ModelPartConcealer modelPartConcealer) {
		if (modelPartConcealer != null) {
			concealedParts.addAll(modelPartConcealer.concealedParts);
			concealedPartOverlays.addAll(modelPartConcealer.concealedPartOverlays);
			concealedPartsCombined.addAll(modelPartConcealer.concealedPartsCombined);
		}
	}

	public ModelPartConcealer copy() {
		return new ModelPartConcealer(
				partsToByteArray(concealedParts),
				partsToByteArray(concealedPartOverlays));
	}

	private Set<ModelMovingPart> getParts(boolean isOverlay) {
		return isOverlay ? concealedPartOverlays : concealedParts;
	}

	public boolean contains(ModelMovingPart part, boolean isOverlay) {
		return getParts(isOverlay).contains(part);
	}

	public void addOrRemove(int partIndex, boolean isOverlay, boolean remove) {
		ModelMovingPart part = ModelMovingPart.values()[partIndex];
		Set<ModelMovingPart> parts = getParts(isOverlay);
		if (remove) {
			parts.remove(part);
		} else {
			parts.add(part);
		}
	}

	/**
	 * 모델 파트 가시성 복원
	 */
	public void restoreModelPartVisibility(HumanoidModel<?> model) {
		for (Map.Entry<ModelMovingPart, Boolean> entry : originalVisibility.entrySet()) {
			ModelPart part = getModelPart(model, entry.getKey());
			if (part != null) {
				part.visible = entry.getValue();
			}
		}
		originalVisibility.clear();
	}

	/**
	 * 모델에 적용
	 */
	public ModelPartConcealer applyToModel(HumanoidModel<?> model) {
		// 메인 파트 숨기기
		for (ModelMovingPart part : concealedParts) {
			ModelPart modelPart = getModelPart(model, part);
			if (modelPart != null) {
				originalVisibility.put(part, modelPart.visible);
				modelPart.visible = false;
			}
		}

		// 오버레이 파트 숨기기 (PlayerModel만)
		if (model instanceof PlayerModel<?> playerModel) {
			for (ModelMovingPart part : concealedPartOverlays) {
				ModelPart overlayPart = getOverlayPart(playerModel, part);
				if (overlayPart != null) {
					overlayPart.visible = false;
				}
			}
		}

		return this;
	}

	@Nullable
	private ModelPart getModelPart(HumanoidModel<?> model, ModelMovingPart part) {
		return switch (part) {
			case HEAD -> model.head;
			case BODY -> model.body;
			case ARM_RIGHT -> model.rightArm;
			case ARM_LEFT -> model.leftArm;
			case LEG_RIGHT -> model.rightLeg;
			case LEG_LEFT -> model.leftLeg;
		};
	}

	@Nullable
	private ModelPart getOverlayPart(PlayerModel<?> model, ModelMovingPart part) {
		return switch (part) {
			case HEAD -> model.hat;
			case BODY -> model.jacket;
			case ARM_RIGHT -> model.rightSleeve;
			case ARM_LEFT -> model.leftSleeve;
			case LEG_RIGHT -> model.rightPants;
			case LEG_LEFT -> model.leftPants;
		};
	}
}