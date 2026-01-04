package com.phylogeny.extrabitmanipulation.entity;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.*;
import org.jetbrains.annotations.Nullable;

import java.util.List;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import com.phylogeny.extrabitmanipulation.reference.Reference;

/**
 * EntityBit - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 비트 투사체 엔티티
 */
public class EntityBit extends Projectile {

	public static final EntityType<EntityBit> TYPE = Registry.register(
			BuiltInRegistries.ENTITY_TYPE,
			new ResourceLocation(Reference.MOD_ID, "bit"),
			EntityType.Builder.<EntityBit>of(EntityBit::new, net.minecraft.world.entity.MobCategory.MISC)
					.sized(0.25F, 0.25F)
					.clientTrackingRange(4)
					.updateInterval(10)
					.build("bit"));

	private static final EntityDataAccessor<ItemStack> DATA_BIT_STACK = SynchedEntityData.defineId(EntityBit.class,
			EntityDataSerializers.ITEM_STACK);

	private ItemStack bitStack = ItemStack.EMPTY;
	protected boolean inGround;

	public EntityBit(EntityType<? extends EntityBit> type, Level level) {
		super(type, level);
	}

	public EntityBit(EntityType<? extends EntityBit> type, Level level, double x, double y, double z,
			ItemStack bitStack) {
		this(type, level);
		this.setPos(x, y, z);
		this.bitStack = bitStack.copy();
		this.bitStack.setCount(1);
		this.entityData.set(DATA_BIT_STACK, this.bitStack);
	}

	public EntityBit(EntityType<? extends EntityBit> type, Level level, LivingEntity shooter, ItemStack bitStack) {
		this(type, level, shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ(), bitStack);
		this.setOwner(shooter);
	}

	@Override
	protected void defineSynchedData() {
		this.entityData.define(DATA_BIT_STACK, ItemStack.EMPTY);
	}

	public ItemStack getBitStack() {
		return this.entityData.get(DATA_BIT_STACK);
	}

	public void setBitStack(ItemStack stack) {
		this.bitStack = stack.copy();
		this.entityData.set(DATA_BIT_STACK, this.bitStack);
	}

	@Override
	@Environment(EnvType.CLIENT)
	public boolean shouldRenderAtSqrDistance(double distance) {
		double d = this.getBoundingBox().getSize() * 10.0;
		if (Double.isNaN(d)) {
			d = 4.0;
		}
		d *= 64.0;
		return distance < d * d;
	}

	/**
	 * 조준 설정
	 */
	public void setAim(Entity shooter, float pitch, float yaw, float velocity, float inaccuracy) {
		float pitchRad = (float) Math.toRadians(pitch);
		float yawRad = (float) Math.toRadians(yaw);
		float x = -Mth.sin(yawRad) * Mth.cos(pitchRad);
		float y = -Mth.sin(pitchRad);
		float z = Mth.cos(yawRad) * Mth.cos(pitchRad);
		this.shoot(x, y, z, velocity, inaccuracy);

		Vec3 motion = this.getDeltaMovement();
		this.setDeltaMovement(motion.add(shooter.getDeltaMovement().x,
				shooter.onGround() ? 0 : shooter.getDeltaMovement().y, shooter.getDeltaMovement().z));
	}

	@Override
	public void shoot(double x, double y, double z, float velocity, float inaccuracy) {
		Vec3 vec = new Vec3(x, y, z)
				.normalize()
				.add(
						this.random.nextGaussian() * 0.0075 * inaccuracy,
						this.random.nextGaussian() * 0.0075 * inaccuracy,
						this.random.nextGaussian() * 0.0075 * inaccuracy)
				.scale(velocity);

		this.setDeltaMovement(vec);
		double horizontalDistance = vec.horizontalDistance();
		this.setYRot((float) (Mth.atan2(vec.x, vec.z) * (180.0 / Math.PI)));
		this.setXRot((float) (Mth.atan2(vec.y, horizontalDistance) * (180.0 / Math.PI)));
		this.yRotO = this.getYRot();
		this.xRotO = this.getXRot();
	}

	@Override
	public void tick() {
		super.tick();

		if (inGround) {
			return;
		}

		Vec3 motion = this.getDeltaMovement();

		// 레이트레이스
		Vec3 start = this.position();
		Vec3 end = start.add(motion);
		HitResult hitResult = this.level()
				.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));

		if (hitResult.getType() != HitResult.Type.MISS) {
			end = hitResult.getLocation();
		}

		// 엔티티 충돌 확인
		EntityHitResult entityHit = this.findEntityOnPath(start, end);
		if (entityHit != null) {
			hitResult = entityHit;
		}

		if (hitResult != null && hitResult.getType() != HitResult.Type.MISS) {
			this.onHit(hitResult);
		}

		// 위치 업데이트
		this.setPos(this.getX() + motion.x, this.getY() + motion.y, this.getZ() + motion.z);

		// 회전 업데이트
		double horizontalDistance = motion.horizontalDistance();
		this.setYRot((float) (Mth.atan2(motion.x, motion.z) * (180.0 / Math.PI)));
		this.setXRot((float) (Mth.atan2(motion.y, horizontalDistance) * (180.0 / Math.PI)));

		// 감속
		float attenuation = 0.99F;
		if (this.isInWater()) {
			for (int i = 0; i < 4; ++i) {
				this.level().addParticle(ParticleTypes.BUBBLE,
						this.getX() - motion.x * 0.25,
						this.getY() - motion.y * 0.25,
						this.getZ() - motion.z * 0.25,
						motion.x, motion.y, motion.z);
			}
			attenuation = 0.6F;
		}

		if (this.isInWaterOrRain()) {
			this.clearFire();
		}

		this.setDeltaMovement(motion.scale(attenuation));

		if (!this.isNoGravity()) {
			Vec3 newMotion = this.getDeltaMovement();
			this.setDeltaMovement(newMotion.x, newMotion.y - 0.05, newMotion.z);
		}

		this.checkInsideBlocks();
	}

	@Override
	protected void onHit(HitResult result) {
		if (bitStack.isEmpty()) {
			return;
		}

		if (result instanceof EntityHitResult entityHit) {
			this.onHitEntity(entityHit);
		} else if (result instanceof BlockHitResult blockHit) {
			this.onHitBlock(blockHit);
		}
	}

	@Override
	protected void onHitEntity(EntityHitResult result) {
		Entity entity = result.getEntity();

		if (!level().isClientSide()) {
			boolean isLava = isLavaBit();
			boolean drop = isLava;

			if ((isLava ? Configs.disableIgniteEntities : Configs.disableExtinguishEntities) || drop) {
				if (!Configs.thrownBitDamageDisable) {
					entity.hurt(this.damageSources().thrown(this, this.getOwner()), Configs.thrownBitDamage);
				}
				drop = true;
			} else {
				if (isLava) {
					this.playSound(SoundEvents.FIRE_AMBIENT, 1.0F,
							3.6F + (random.nextFloat() - random.nextFloat()) * 0.4F);
				} else {
					this.playSound(SoundEvents.GENERIC_SWIM, 0.2F,
							1.6F + (random.nextFloat() - random.nextFloat()) * 0.4F);
				}

				if (entity.isOnFire() != isLava) {
					if (isLava) {
						entity.setSecondsOnFire(Configs.thrownLavaBitBurnTime);
					} else {
						entity.clearFire();
						this.playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.7F,
								1.0F + (random.nextFloat() - random.nextFloat()) * 0.4F);
					}
				}

				if (!isLava && entity instanceof Blaze) {
					if (!Configs.thrownWaterBitBlazeDamageDisable) {
						entity.hurt(this.damageSources().thrown(this, this.getOwner()),
								Configs.thrownWaterBitBlazeDamage);
					}
				}
			}

			if (drop) {
				this.spawnAtLocation(bitStack, 0);
			}
			this.discard();
		}
	}

	@Override
	protected void onHitBlock(BlockHitResult result) {
		BlockPos pos = result.getBlockPos();
		boolean isLava = isLavaBit();
		boolean drop = isLava;

		if (!level().isClientSide()) {
			if (!(isLava ? Configs.disableIgniteBlocks : Configs.disableExtinguishBlocks) && !drop) {
				BlockPos offsetPos = pos.relative(result.getDirection());
				if (isLava) {
					if (level().isEmptyBlock(offsetPos)) {
						this.playSound(SoundEvents.FIRE_AMBIENT, 1.0F,
								3.6F + (random.nextFloat() - random.nextFloat()) * 0.4F);
						level().setBlock(offsetPos, Blocks.FIRE.defaultBlockState(), 11);
					}
				} else {
					this.playSound(SoundEvents.GENERIC_SWIM, 0.2F,
							1.6F + (random.nextFloat() - random.nextFloat()) * 0.4F);
					if (level().getBlockState(offsetPos).is(Blocks.FIRE)) {
						this.playSound(SoundEvents.FIRE_EXTINGUISH, 0.5F,
								2.6F + (level().random.nextFloat() - level().random.nextFloat()) * 0.8F);
						level().setBlock(offsetPos, Blocks.AIR.defaultBlockState(), 2);
					}
				}
				this.discard();
				return;
			}

			// 사운드 재생
			Vec3 motion = this.getDeltaMovement();
			float volume = (float) (Mth.sqrt((float) (motion.x * motion.x + motion.y * motion.y + motion.z * motion.z))
					* 0.2F);
			volume = Math.min(volume, 1.0F);

			SoundEvent sound = SoundEvents.METAL_HIT;
			BlockState state = level().getBlockState(pos);
			SoundType soundType = state.getSoundType();
			if (soundType != null) {
				sound = soundType.getFallSound();
			}
			this.playSound(sound, volume, 1.0F + (random.nextFloat() - random.nextFloat()) * 0.4F);

			// 비트 배치 시도
			drop = !placeBit(level(), bitStack, pos, result.getLocation(), result.getDirection(), false);

			if (drop) {
				this.spawnAtLocation(bitStack, 0);
			}
			this.discard();
		}
	}

	/**
	 * 용암 비트인지 확인
	 */
	private boolean isLavaBit() {
		// ChiselsAndBits API를 통해 비트의 블록 상태 확인
		if (ChiselsAndBitsAPIAccess.apiInstance != null && !bitStack.isEmpty()) {
			try {
				mod.chiselsandbits.api.IBitBrush brush = ChiselsAndBitsAPIAccess.apiInstance.createBrush(bitStack);
				if (brush != null && brush.getState() != null) {
					return brush.getState().is(Blocks.LAVA);
				}
			} catch (Exception e) {
				// API 호출 실패 시 false 반환
			}
		}
		return false;
	}

	/**
	 * 비트 배치
	 */
	public static boolean placeBit(Level level, ItemStack bitStack, BlockPos pos, Vec3 hitVec, Direction sideHit,
			boolean simulate) {
		// ChiselsAndBits API를 통해 비트 배치
		if (ChiselsAndBitsAPIAccess.apiInstance == null || bitStack.isEmpty()) {
			return false;
		}
		try {
			mod.chiselsandbits.api.IBitBrush brush = ChiselsAndBitsAPIAccess.apiInstance.createBrush(bitStack);
			if (brush == null) {
				return false;
			}
			// 비트 위치 계산
			float hitX = (float) (hitVec.x - pos.getX());
			float hitY = (float) (hitVec.y - pos.getY());
			float hitZ = (float) (hitVec.z - pos.getZ());
			mod.chiselsandbits.api.IBitLocation bitLoc = ChiselsAndBitsAPIAccess.apiInstance.getBitPos(hitX, hitY, hitZ, sideHit, pos, true);
			if (bitLoc == null) {
				return false;
			}
			if (simulate) {
				return true;
			}
			// 실제 배치
			mod.chiselsandbits.api.IBitAccess bitAccess = ChiselsAndBitsAPIAccess.apiInstance.getBitAccess(level, bitLoc.getBlockPos());
			bitAccess.setBitAt(bitLoc.getBitX(), bitLoc.getBitY(), bitLoc.getBitZ(), brush);
			bitAccess.commitChanges(true);
			return true;
		} catch (Exception e) {
			return false;
		}
	}

	/**
	 * 경로 상의 엔티티 찾기
	 */
	@Nullable
	protected EntityHitResult findEntityOnPath(Vec3 start, Vec3 end) {
		return ProjectileUtil.getEntityHitResult(
				this.level(), this, start, end,
				this.getBoundingBox().expandTowards(this.getDeltaMovement()).inflate(1.0),
				entity -> !entity.isSpectator() && entity.isAlive() && entity.isPickable()
						&& entity != this.getOwner());
	}

	@Override
	protected void addAdditionalSaveData(CompoundTag compound) {
		super.addAdditionalSaveData(compound);
		compound.putBoolean("inGround", inGround);
		if (!bitStack.isEmpty()) {
			compound.put(NBTKeys.ENTITY_BIT_STACK, bitStack.save(new CompoundTag()));
		}
	}

	@Override
	protected void readAdditionalSaveData(CompoundTag compound) {
		super.readAdditionalSaveData(compound);
		inGround = compound.getBoolean("inGround");
		if (compound.contains(NBTKeys.ENTITY_BIT_STACK)) {
			bitStack = ItemStack.of(compound.getCompound(NBTKeys.ENTITY_BIT_STACK));
			this.entityData.set(DATA_BIT_STACK, bitStack);
		}
	}

	@Override
	public boolean isAttackable() {
		return false;
	}

	@Override
	protected float getEyeHeight(net.minecraft.world.entity.Pose pose,
			net.minecraft.world.entity.EntityDimensions size) {
		return 0.0F;
	}
}