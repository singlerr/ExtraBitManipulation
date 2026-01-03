package com.phylogeny.extrabitmanipulation.component;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import dev.onyxstudios.cca.api.v3.component.ComponentKey;
import dev.onyxstudios.cca.api.v3.component.ComponentRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentFactoryRegistry;
import dev.onyxstudios.cca.api.v3.entity.EntityComponentInitializer;
import net.minecraft.resources.ResourceLocation;

/**
 * Cardinal Components 등록
 * 
 * Fabric 1.20.4 (Mojang Official Mappings)
 */
public class ModComponents implements EntityComponentInitializer {

    public static final ComponentKey<ChiseledArmorComponent> CHISELED_ARMOR = ComponentRegistry.getOrCreate(
            new ResourceLocation(ExtraBitManipulation.MOD_ID, "chiseled_armor"),
            ChiseledArmorComponent.class);

    @Override
    public void registerEntityComponentFactories(EntityComponentFactoryRegistry registry) {
        // 플레이어에게 ChiseledArmorComponent 추가
        registry.registerForPlayers(CHISELED_ARMOR,
                player -> new ChiseledArmorComponentImpl(),
                null // RespawnCopyStrategy - 기본값 사용
        );
    }
}
