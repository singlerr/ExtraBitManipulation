package com.phylogeny.extrabitmanipulation.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.armor.capability.IChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.ReflectionExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.CustomNPCsReferences;
import com.phylogeny.extrabitmanipulation.reference.MorePlayerModelsReference;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.AbstractIllager;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * LayerChiseledArmor - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 엔티티 위에 Chiseled Armor를 렌더링하는 레이어.
 * RenderLayer를 상속받아 구현하며, DisplayList 대신 PoseStack을 사용하여 직접 렌더링합니다.
 */
@Environment(EnvType.CLIENT)
public class LayerChiseledArmor extends RenderLayer<LivingEntity, EntityModel<LivingEntity>> {

	// NBT -> DataChiseledArmorPiece 캐시 (DisplayList 대신 데이터 객체 캐싱)
	private final Map<CompoundTag, List<DataChiseledArmorPiece>> movingPartsCache = new HashMap<>();

	public LayerChiseledArmor(RenderLayerParent<LivingEntity, EntityModel<LivingEntity>> renderer) {
		super(renderer);
	}

	public void clearCache() {
		movingPartsCache.clear();
	}

	public void removeFromCache(CompoundTag nbt) {
		movingPartsCache.remove(nbt);
	}

	public static boolean isPlayerModelAlt(LivingEntity entity, float partialTicks) {
		if (entity instanceof Player || (!MorePlayerModelsReference.isLoaded() && !CustomNPCsReferences.isLoaded()))
			return false;

		Player player = Minecraft.getInstance().player;
		if (player == null)
			return false;

		return entity.xo + (entity.getX() - entity.xo) * partialTicks == player.xo
				+ (player.getX() - player.xo) * partialTicks
				&& entity.yo + (entity.getY() - entity.yo) * partialTicks == player.yo
						+ (player.getY() - player.yo) * partialTicks
				&& entity.zo + (entity.getZ() - entity.zo) * partialTicks == player.zo
						+ (player.getZ() - player.zo) * partialTicks;
	}

	@Override
	public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity entity,
			float limbSwing, float limbSwingAmount, float partialTicks, float ageInTicks, float netHeadYaw,
			float headPitch) {
		poseStack.pushPose();

		EntityModel<LivingEntity> model = getParentModel();

		// 모델 파트 참조 가져오기
		ModelPart head = null, body = null, rightLeg = null, leftLeg = null;
		ModelPart rightArm = null, leftArm = null;
		ModelPart villagerArms = null; // Villager arms
		boolean isIllager = false;
		boolean isVex = false; // Vex logic handled slightly differently in new versions
		boolean smallArms = false;

		// 모델 타입에 따른 파트 매핑
		if (model instanceof VillagerModel) {
			VillagerModel<?> villagerModel = (VillagerModel<?>) model;
			head = villagerModel.getHead();
			// VillagerModel은 HierarchicalModel을 상속받아 root -> body, head, arms 등으로 구성됨
			// root() 메서드는 public이므로 직접 호출 가능
			ModelPart root = villagerModel.root();
			if (root != null) {
				// body 파트 가져오기
				try {
					body = root.getChild("body");
				} catch (Exception ignored) {}
				// VillagerModel은 arms가 교차된 형태로 별도의 왼팔/오른팔이 없음
				// arms 파트를 villagerArms로 저장
				try {
					villagerArms = root.getChild("arms");
				} catch (Exception ignored) {}
			}
			// VillagerModel은 다리가 없으므로 rightLeg, leftLeg는 null 유지
		} else if (model instanceof IllagerModel) {
			IllagerModel<?> illagerModel = (IllagerModel<?>) model;
			head = illagerModel.getHead();
			isIllager = true;
			// Access Widener로 getArm() 메서드에 접근 가능
			rightArm = illagerModel.getArm(HumanoidArm.RIGHT);
			leftArm = illagerModel.getArm(HumanoidArm.LEFT);
			// IllagerModel의 body는 root에서 가져오기
			ModelPart root = illagerModel.root();
			if (root != null) {
				try {
					body = root.getChild("body");
				} catch (Exception ignored) {}
			}
		} else if (model instanceof HumanoidModel) {
			HumanoidModel<?> humanoidModel = (HumanoidModel<?>) model;
			head = humanoidModel.head;
			body = humanoidModel.body;
			rightLeg = humanoidModel.rightLeg;
			leftLeg = humanoidModel.leftLeg;
			rightArm = humanoidModel.rightArm;
			leftArm = humanoidModel.leftArm;

			if (model instanceof PlayerModel) {
				// Access Widener로 PlayerModel.slim 필드에 직접 접근 가능
				smallArms = ((PlayerModel<?>) model).slim;
			}
		}

		// 기본적으로 HumanoidModel 파트가 있다고 가정하고 진행 (없으면 null check)

		LivingEntity entityCap = isPlayerModelAlt(entity, partialTicks) ? Minecraft.getInstance().player : entity;
		IChiseledArmorSlotsHandler cap = null;
		if (entityCap instanceof Player) {
			cap = ChiseledArmorSlotsHandler.getCapability((Player) entityCap);
		}

		adjustForSneaking(entity, poseStack);
		if (entity.isBaby()) { // isChild -> isBaby
			// Child rendering logic scaling
			poseStack.scale(0.5F, 0.5F, 0.5F);
			poseStack.translate(0.0D, 1.5D, 0.0D);
		}

		// Render Armor Parts
		renderArmorType(poseStack, buffer, packedLight, entity, cap, ArmorType.HELMET, head, 0, null, null, false);
		renderArmorType(poseStack, buffer, packedLight, entity, cap, ArmorType.CHESTPLATE, body, 1, rightArm, leftArm,
				smallArms);
		renderArmorType(poseStack, buffer, packedLight, entity, cap, ArmorType.LEGGINGS, body, 1, rightLeg, leftLeg,
				false); // Leggings render on body + legs
		renderArmorType(poseStack, buffer, packedLight, entity, cap, ArmorType.BOOTS, null, 0, rightLeg, leftLeg,
				false); // Boots render on legs only

		poseStack.popPose();
	}

	private void renderArmorType(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity entity,
			IChiseledArmorSlotsHandler cap, ArmorType armorType,
			ModelPart mainPart, int mainPartIndex, ModelPart rightLimb, ModelPart leftLimb, boolean smallArms) {

		List<DataChiseledArmorPiece> pieces = getArmorPieces(entity, armorType, cap);
		if (pieces == null || pieces.isEmpty())
			return;

		// Rendering logic adapted from original doRenderLayer

		// HELMET
		if (armorType == ArmorType.HELMET && mainPart != null) {
			poseStack.pushPose();
			mainPart.translateAndRotate(poseStack);

			poseStack.translate(0.0F, -Utility.PIXEL_F * (8 + Configs.armorZFightingBufferScale), 0.0F);
			poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
			poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));

			// Render piece 0 (Helmet)
			if (pieces.size() > 0)
				pieces.get(0).render(0, entity, poseStack, buffer, packedLight, 1.0f); // Scale 1.0f as base

			poseStack.popPose();
		}

		// CHESTPLATE
		else if (armorType == ArmorType.CHESTPLATE && mainPart != null) {
			poseStack.pushPose();
			// Adjustments...

			// Body
			if (pieces.size() > 0) {
				renderOnPart(poseStack, buffer, packedLight, entity, mainPart, pieces.get(0), 0, 8);
			}
			// Sleeves
			if (pieces.size() > 2 && rightLimb != null && leftLimb != null) {
				renderSleeve(poseStack, buffer, packedLight, entity, rightLimb, pieces.get(1), HumanoidArm.RIGHT,
						smallArms);
				renderSleeve(poseStack, buffer, packedLight, entity, leftLimb, pieces.get(2), HumanoidArm.LEFT,
						smallArms);
			}

			poseStack.popPose();
		}

		// LEGGINGS
		else if (armorType == ArmorType.LEGGINGS && mainPart != null) {
			// Body part of leggings
			if (pieces.size() > 0) {
				renderOnPart(poseStack, buffer, packedLight, entity, mainPart, pieces.get(0), 0, 4); // index 0 is
																										// body-pelvis
			}
			// Leg parts
			if (pieces.size() > 2 && rightLimb != null && leftLimb != null) {
				renderOnPart(poseStack, buffer, packedLight, entity, rightLimb, pieces.get(1), 0, 8);
				renderOnPart(poseStack, buffer, packedLight, entity, leftLimb, pieces.get(2), 0, 8);
			}
		}

		// BOOTS
		else if (armorType == ArmorType.BOOTS && rightLimb != null && leftLimb != null) {
			// Leg parts
			if (pieces.size() > 1) {
				renderOnPart(poseStack, buffer, packedLight, entity, rightLimb, pieces.get(0), 0, 4); // right boot
				renderOnPart(poseStack, buffer, packedLight, entity, leftLimb, pieces.get(1), 0, 4); // left boot
			}
		}
	}

	private void renderOnPart(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity entity,
			ModelPart modelPart, DataChiseledArmorPiece piece, int pieceIndex, float offsetY) {
		poseStack.pushPose();
		modelPart.translateAndRotate(poseStack);

		poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F)); // Correcting rotation for item rendering context
		poseStack.translate(0.0F, -Utility.PIXEL_F * offsetY, 0.0F); // Offset Y

		// Additional correction might be needed as item rendering is 180 rotated X
		// usually relative to model
		// Actually original used 180 degrees on Z to flip.

		piece.render(pieceIndex, entity, poseStack, buffer, packedLight, 1.0F);

		poseStack.popPose();
	}

	private void renderSleeve(PoseStack poseStack, MultiBufferSource buffer, int packedLight, LivingEntity entity,
			ModelPart armPart, DataChiseledArmorPiece piece, HumanoidArm handSide, boolean smallArms) {
		poseStack.pushPose();

		// Arm render logic
		armPart.translateAndRotate(poseStack);

		float armOffset = 2.0F; // Approx pixels
		if (smallArms) {
			// Slim arm adjustments
			armOffset = 1.0F;
		}

		float offsetX = (handSide == HumanoidArm.LEFT ? -armOffset : armOffset) * Utility.PIXEL_F;

		poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
		poseStack.translate(offsetX, -Utility.PIXEL_F * 6, 0.0F); // Y offset 6 pixels

		piece.render(0, entity, poseStack, buffer, packedLight, 1.0F);

		poseStack.popPose();
	}

	private List<DataChiseledArmorPiece> getArmorPieces(LivingEntity entity, ArmorType armorType,
			IChiseledArmorSlotsHandler cap) {
		List<DataChiseledArmorPiece> allPieces = new ArrayList<>();
		int countSet = cap == null ? 1 : ChiseledArmorSlotsHandler.COUNT_SETS;

		for (int i = 0; i < countSet; i++) {
			ItemStack stack = ItemStack.EMPTY;
			if (cap != null) {
				if (!cap.hasArmorSet(i))
					continue;
				stack = cap.getStackInSlot(i * ChiseledArmorSlotsHandler.COUNT_TYPES + armorType.ordinal());
			} else {
				// 캡슐화가 없는 경우(일반 엔티티 등), 바닐라 슬롯 확인 (첫 번째 세트 루프에서만)
				if (i == 0) {
					// ArmorType -> EquipmentSlot 매핑 필요
					net.minecraft.world.entity.EquipmentSlot slot = getEquipmentSlot(armorType);
					stack = entity.getItemBySlot(slot);
				}
			}

			if (!stack.isEmpty() && stack.hasTag() && stack.getItem() instanceof ItemChiseledArmor) {
				CompoundTag nbt = stack.getTag();
				CompoundTag armorData = ItemStackHelper.getArmorData(nbt);
				if (!armorData.getBoolean(NBTKeys.ARMOR_NOT_EMPTY))
					continue;

				List<DataChiseledArmorPiece> pieces = movingPartsCache.get(armorData);
				if (pieces == null) {
					pieces = new ArrayList<>();
					// ArmorType에 따른 파트 수만큼 DataChiseledArmorPiece 생성은 DataChiseledArmorPiece(NBT,
					// type) 내부에서 처리되지 않음.
					// DataChiseledArmorPiece는 "하나의 아이템"에 대한 전체 데이터를 가짐.
					// 하지만 원본 코드는 partIndex별로 DisplayList를 리스트에 담았음.
					// 여기서는 DataChiseledArmorPiece 하나만 있으면 render(partIndex) 호출 가능.
					// 따라서 List<DataChiseledArmorPiece>가 아니라 DataChiseledArmorPiece 하나를 캐싱하면 됨.

					// 수정: movingPartsCache 타입을 Map<CompoundTag, DataChiseledArmorPiece>로 변경 필요.
					// 일단 여기서는 List<DataChiseledArmorPiece>를 반환해야 하므로 (여러 갑옷 세트 겹침 지원),
					// 캐시에서 가져온 DataChiseledArmorPiece를 allPieces에 추가.

					DataChiseledArmorPiece piece = new DataChiseledArmorPiece(nbt, armorType);
					pieces.add(piece); // 리스트에 하나 추가
					movingPartsCache.put(armorData, pieces);
				}
				allPieces.addAll(pieces);
			}
		}
		return allPieces;
	}

	private net.minecraft.world.entity.EquipmentSlot getEquipmentSlot(ArmorType armorType) {
		switch (armorType) {
			case HELMET:
				return net.minecraft.world.entity.EquipmentSlot.HEAD;
			case CHESTPLATE:
				return net.minecraft.world.entity.EquipmentSlot.CHEST;
			case LEGGINGS:
				return net.minecraft.world.entity.EquipmentSlot.LEGS;
			case BOOTS:
				return net.minecraft.world.entity.EquipmentSlot.FEET;
			default:
				return net.minecraft.world.entity.EquipmentSlot.HEAD;
		}
	}

	private void adjustForSneaking(LivingEntity entity, PoseStack poseStack) {
		if (entity.isCrouching()) {
			poseStack.translate(0.0F, 0.2F, 0.0F);
		}
	}
}