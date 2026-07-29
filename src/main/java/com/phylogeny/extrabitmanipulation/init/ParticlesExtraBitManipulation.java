package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;

public final class ParticlesExtraBitManipulation {
    public static final SimpleParticleType BIT_SPLASH = FabricParticleTypes.simple();

    private ParticlesExtraBitManipulation() {}

    public static void register() {
        Registry.register(BuiltInRegistries.PARTICLE_TYPE, ExtraBitManipulation.id("bit_splash"), BIT_SPLASH);
    }
}
