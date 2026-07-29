package com.phylogeny.extrabitmanipulation.entity;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.init.EntitiesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import com.phylogeny.extrabitmanipulation.packet.PacketBitParticles;
import com.phylogeny.extrabitmanipulation.packet.PacketPlaceEntityBit;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import mod.chiselsandbits.api.APIExceptions.CannotBeChiseled;
import mod.chiselsandbits.api.APIExceptions.InvalidBitItem;
import mod.chiselsandbits.api.APIExceptions.SpaceOccupied;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitLocation;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class EntityBit extends ThrowableItemProjectile
{
	public EntityBit(EntityType<? extends EntityBit> type, Level level)
	{
		super(type, level);
	}

	public EntityBit(Level level, double x, double y, double z, ItemStack bitStack)
	{
		super(EntitiesExtraBitManipulation.entityBit, x, y, z, level, bitStack);
	}

	public EntityBit(Level level, LivingEntity shooter, ItemStack bitStack)
	{
		super(EntitiesExtraBitManipulation.entityBit, shooter, level, bitStack);
	}

	public ItemStack getBitStack()
	{
		return getItem();
	}

	@Override
	protected Item getDefaultItem()
	{
		return ModItems.ITEM_BLOCK_BIT.get();
	}

	@Override
	protected double getDefaultGravity()
	{
		return 0.05D;
	}

	@Override
	protected void onHit(HitResult result)
	{
		super.onHit(result);
		ItemStack bitStack = getItem();
		if (bitStack.isEmpty())
			return;

		boolean drop = true;
		boolean lava = false;
		try
		{
			BlockState state = ChiselsAndBitsAPIAccess.apiInstance.createBrush(bitStack).getState();
			if (state != null)
			{
				lava = state.getFluidState().is(FluidTags.LAVA);
				drop = !lava && !state.getFluidState().is(FluidTags.WATER);
			}
		}
		catch (InvalidBitItem ignored) {}

		if (result instanceof EntityHitResult entityHit)
			drop = hitEntity(entityHit, lava, drop);
		else if (result instanceof BlockHitResult blockHit)
		{
			if (hitLiquidBlock(blockHit, lava, drop))
				return;
			drop = !placeBitOnBlock(blockHit);
		}

		if (level() instanceof ServerLevel serverLevel)
		{
			if (drop)
				spawnAtLocation(serverLevel, bitStack.copyWithCount(1), 0.0F);
			discard();
		}
	}

	private boolean hitEntity(EntityHitResult result, boolean lava, boolean drop)
	{
		if (!(level() instanceof ServerLevel))
			return drop;

		Entity entity = result.getEntity();
		if ((lava ? Configs.disableIgniteEntities : Configs.disableExtinguishEntities) || drop)
		{
			if (!Configs.thrownBitDamageDisable)
				entity.hurt(damageSources().thrown(this, getOwner()), Configs.thrownBitDamage);
			return true;
		}

		int flag = lava ? 0 : 1;
		if (lava)
			playSound(SoundEvents.FIRE_AMBIENT, 1.0F, randomPitch(3.6F, 0.4F));
		else
			playSound(getSwimSound(), 0.2F, randomPitch(1.6F, 0.4F));

		if (entity.isOnFire() != lava)
		{
			if (lava)
				entity.igniteForSeconds(Configs.thrownLavaBitBurnTime);
			else
			{
				entity.extinguishFire();
				playSound(SoundEvents.GENERIC_EXTINGUISH_FIRE, 0.7F, randomPitch(1.0F, 0.4F));
				flag = 2;
			}
		}

		if (!lava && entity instanceof Blaze)
		{
			if (!Configs.thrownWaterBitBlazeDamageDisable)
				entity.hurt(damageSources().thrown(this, getOwner()), Configs.thrownWaterBitBlazeDamage);
			flag = 2;
		}

		updateClients(new PacketBitParticles(flag, result.getLocation(), this, entity));
		return false;
	}

	private boolean hitLiquidBlock(BlockHitResult result, boolean lava, boolean drop)
	{
		if ((lava ? Configs.disableIgniteBlocks : Configs.disableExtinguishBlocks) || drop)
			return false;

		if (level() instanceof ServerLevel)
		{
			BlockPos adjacentPos = result.getBlockPos().relative(result.getDirection());
			if (lava)
			{
				if (level().isEmptyBlock(adjacentPos))
				{
					playSound(SoundEvents.FIRE_AMBIENT, 1.0F, randomPitch(3.6F, 0.4F));
					level().setBlock(adjacentPos, Blocks.FIRE.defaultBlockState(), 11);
				}
			}
			else
			{
				playSound(getSwimSound(), 0.2F, randomPitch(1.6F, 0.4F));
				int flag = 3;
				if (level().getBlockState(adjacentPos).is(Blocks.FIRE))
				{
					playSound(SoundEvents.FIRE_EXTINGUISH, 0.5F, randomPitch(2.6F, 0.8F));
					level().setBlock(adjacentPos, Blocks.AIR.defaultBlockState(), 2);
					flag = 4;
				}
				Vec3 particlePos = result.getLocation().add(Vec3.atLowerCornerOf(result.getDirection().getUnitVec3i())
						.scale(Utility.PIXEL_D * 2.0D));
				updateClients(new PacketBitParticles(flag, particlePos, adjacentPos));
			}
			discard();
		}
		return true;
	}

	private boolean placeBitOnBlock(BlockHitResult result)
	{
		BlockPos hitPos = result.getBlockPos();
		if (!level().isClientSide())
		{
			double speed = getDeltaMovement().length();
			float volume = Math.min((float)speed * 0.2F, 1.0F);
			SoundEvent sound = level().getBlockState(hitPos).getSoundType().getFallSound();
			playSound(sound, volume, randomPitch(1.0F, 0.4F));
		}

		boolean placed = placeBit(level(), getItem(), hitPos, result.getLocation(), result.getDirection(), level().isClientSide());
		if (placed && !level().isClientSide())
			updateClients(new PacketPlaceEntityBit(getItem(), hitPos, result));
		return placed;
	}

	private float randomPitch(float base, float spread)
	{
		return base + (random.nextFloat() - random.nextFloat()) * spread;
	}

	private void updateClients(ModPacket packet)
	{
		if (level() instanceof ServerLevel serverLevel)
			PacketRegistration.sendToAllAround(packet, serverLevel, getX(), getY(), getZ(), 100.0D);
	}

	public static boolean placeBit(Level level, ItemStack bitStack, BlockPos pos, Vec3 hitVec, Direction sideHit, boolean simulate)
	{
		try
		{
			IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
			IBitLocation bitLoc = api.getBitPos(hitVec.x, hitVec.y, hitVec.z, sideHit, pos, true);
			BlockPos targetPos = bitLoc.getBlockPos();
			if (!api.canBeChiseled(level, targetPos))
				return false;

			IBitAccess bitAccess = api.getBitAccess(level, targetPos);
			int x = bitLoc.getBitX();
			int y = bitLoc.getBitY();
			int z = bitLoc.getBitZ();
			if (!bitAccess.getBitAt(x, y, z).isAir())
				return false;

			bitAccess.setBitAt(x, y, z, api.createBrush(bitStack));
			if (!simulate)
				bitAccess.commitChanges(true);
			return true;
		}
		catch (CannotBeChiseled | SpaceOccupied | InvalidBitItem ignored)
		{
			return false;
		}
	}
}
