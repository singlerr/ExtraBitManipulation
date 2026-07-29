package com.phylogeny.extrabitmanipulation.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.WaterDropParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

@Environment(EnvType.CLIENT)
public final class ParticleSplashBit extends WaterDropParticle {
    private ParticleSplashBit(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xSpeed,
            double ySpeed,
            double zSpeed,
            TextureAtlasSprite sprite) {
        super(level, x, y, z, sprite);
        gravity = 0.04F;
        if (ySpeed != 0.0D || xSpeed != 0.0D || zSpeed != 0.0D) {
            xd = xSpeed;
            yd = 0.1D;
            zd = zSpeed;
        }
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        yd -= gravity;
        move(xd, yd, zd);
        xd *= 0.9800000190734863D;
        yd *= 0.9800000190734863D;
        zd *= 0.9800000190734863D;
        if (lifetime-- <= 0) {
            remove();
        }
        if (onGround) {
            xd *= 0.699999988079071D;
            zd *= 0.699999988079071D;
        }
    }

    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Provider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(
                SimpleParticleType type,
                ClientLevel level,
                double x,
                double y,
                double z,
                double xSpeed,
                double ySpeed,
                double zSpeed,
                RandomSource random) {
            return new ParticleSplashBit(level, x, y, z, xSpeed, ySpeed, zSpeed, sprites.get(random));
        }
    }
}
