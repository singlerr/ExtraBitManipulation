package com.phylogeny.extrabitmanipulation.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.client.particle.ParticleRenderType;

/**
 * ParticleSplashBit - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 비트 스플래시 파티클
 */
@Environment(EnvType.CLIENT)
public class ParticleSplashBit extends TextureSheetParticle {

	private final SpriteSet sprites;

	protected ParticleSplashBit(ClientLevel level, double x, double y, double z,
			double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
		super(level, x, y, z, xSpeed, ySpeed, zSpeed);
		this.sprites = sprites;

		this.xd = xSpeed;
		this.yd = ySpeed;
		this.zd = zSpeed;

		this.gravity = 0.8F;
		this.lifetime = 20 + this.random.nextInt(20);

		this.quadSize = 0.1F;

		this.setSpriteFromAge(sprites);
	}

	@Override
	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;

		this.yd -= this.gravity * 0.04;
		this.move(this.xd, this.yd, this.zd);

		this.xd *= 0.98;
		this.yd *= 0.98;
		this.zd *= 0.98;

		if (this.age++ >= this.lifetime) {
			this.remove();
		}

		if (this.onGround) {
			this.xd *= 0.7;
			this.zd *= 0.7;
		}

		this.setSpriteFromAge(this.sprites);
	}

	@Override
	public ParticleRenderType getRenderType() {
		return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
	}

	/**
	 * 파티클 팩토리
	 */
	@Environment(EnvType.CLIENT)
	public static class Factory implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public Factory(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(SimpleParticleType type, ClientLevel level,
				double x, double y, double z,
				double xSpeed, double ySpeed, double zSpeed) {
			return new ParticleSplashBit(level, x, y, z, xSpeed, ySpeed, zSpeed, this.sprites);
		}
	}

	/**
	 * 간단한 파티클 생성 (SpriteSet 없이)
	 */
	public static ParticleSplashBit createSimple(ClientLevel level, double x, double y, double z) {
		return new ParticleSplashBit(level, x, y, z, 0, 0, 0, null) {
			@Override
			public void tick() {
				this.xo = this.x;
				this.yo = this.y;
				this.zo = this.z;

				this.yd -= this.gravity * 0.04;
				this.move(this.xd, this.yd, this.zd);

				this.xd *= 0.98;
				this.yd *= 0.98;
				this.zd *= 0.98;

				if (this.age++ >= this.lifetime) {
					this.remove();
				}

				if (this.onGround) {
					this.xd *= 0.7;
					this.zd *= 0.7;
				}
			}
		};
	}
}