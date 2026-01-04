package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.armor.LayerChiseledArmor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityFeatureRendererRegistrationCallback;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

import java.util.ArrayList;
import java.util.List;

/**
 * RenderLayersExtraBitManipulation - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 렌더링 레이어 등록
 * 
 * Fabric에서는 LivingEntityFeatureRendererRegistrationCallback을 사용하여
 * 커스텀 렌더 레이어를 등록합니다.
 */
@Environment(EnvType.CLIENT)
public class RenderLayersExtraBitManipulation {

	// 등록된 렌더 레이어 추적
	private static final List<LayerChiseledArmor> armorLayers = new ArrayList<>();
	private static final List<LayerChiseledArmor> armorLayersMob = new ArrayList<>();
	private static final List<LayerChiseledArmor> armorLayersPlayer = new ArrayList<>();

	@SuppressWarnings("unchecked")
	public static void initLayers() {
		ExtraBitManipulation.LOGGER.info("Initializing render layers");

		// Fabric LivingEntityFeatureRendererRegistrationCallback으로 렌더 레이어 등록
		LivingEntityFeatureRendererRegistrationCallback.EVENT.register((entityType, entityRenderer, registrationHelper, context) -> {
			// entityRenderer가 LivingEntityRenderer를 상속받는지 확인
			if (entityRenderer instanceof LivingEntityRenderer<?, ?>) {
				// LayerChiseledArmor가 지원하는 엔티티 타입인지 확인
				// Player, Villager, Illager 등 humanoid 모델을 가진 엔티티들
				if (isChiseledArmorSupported(entityType)) {
					try {
						// 타입 캐스팅
						LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>> livingRenderer = 
								(LivingEntityRenderer<LivingEntity, EntityModel<LivingEntity>>) entityRenderer;
						
						LayerChiseledArmor layer = new LayerChiseledArmor(livingRenderer);
						registrationHelper.register(layer);
						
						// 추적 리스트에 추가
						armorLayers.add(layer);
						if (entityType == EntityType.PLAYER) {
							armorLayersPlayer.add(layer);
						} else {
							armorLayersMob.add(layer);
						}
						
						ExtraBitManipulation.LOGGER.debug("Registered LayerChiseledArmor for entity type: {}", entityType);
					} catch (Exception e) {
						ExtraBitManipulation.LOGGER.warn("Failed to register LayerChiseledArmor for entity type: {}", entityType, e);
					}
				}
			}
		});

		ExtraBitManipulation.LOGGER.info("Render layers initialized");
	}

	/**
	 * 해당 엔티티 타입이 Chiseled Armor 레이어를 지원하는지 확인
	 */
	private static boolean isChiseledArmorSupported(EntityType<?> entityType) {
		// Player 및 humanoid 모델을 가진 엔티티들 지원
		return entityType == EntityType.PLAYER
				|| entityType == EntityType.ZOMBIE
				|| entityType == EntityType.ZOMBIE_VILLAGER
				|| entityType == EntityType.HUSK
				|| entityType == EntityType.DROWNED
				|| entityType == EntityType.SKELETON
				|| entityType == EntityType.STRAY
				|| entityType == EntityType.WITHER_SKELETON
				|| entityType == EntityType.PIGLIN
				|| entityType == EntityType.PIGLIN_BRUTE
				|| entityType == EntityType.ZOMBIFIED_PIGLIN
				|| entityType == EntityType.VILLAGER
				|| entityType == EntityType.WANDERING_TRADER
				|| entityType == EntityType.PILLAGER
				|| entityType == EntityType.VINDICATOR
				|| entityType == EntityType.EVOKER
				|| entityType == EntityType.ILLUSIONER
				|| entityType == EntityType.VEX
				|| entityType == EntityType.ARMOR_STAND;
	}

	/**
	 * 모든 렌더 맵 초기화
	 */
	public static void clearRenderMaps() {
		for (LayerChiseledArmor layer : armorLayers) {
			layer.clearCache();
		}
		ExtraBitManipulation.LOGGER.debug("Cleared all armor layer caches");
	}

	/**
	 * 특정 NBT에 대한 렌더 맵 제거
	 */
	public static void removeFromRenderMaps(CompoundTag nbt) {
		for (LayerChiseledArmor layer : armorLayers) {
			layer.removeFromCache(nbt);
		}
	}

	/**
	 * 모델 강제 업데이트
	 */
	public static void forceUpdateModels(boolean isPlayerModel) {
		List<LayerChiseledArmor> targetLayers = isPlayerModel ? armorLayersPlayer : armorLayersMob;
		for (LayerChiseledArmor layer : targetLayers) {
			layer.clearCache();
		}
		ExtraBitManipulation.LOGGER.debug("Force updated {} armor layer models", isPlayerModel ? "player" : "mob");
	}
}