package com.phylogeny.extrabitmanipulation.gametest;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.armor.capability.IChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerArmorSlots;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerInventory;
import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import com.phylogeny.extrabitmanipulation.helper.BitAreaHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ArmorBodyPartTemplateData;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ArmorCollectionData;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.BlocksExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.EntitiesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorMovingPart;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenBitMappingGui;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenChiseledArmorGui;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenInventoryGui;
import com.phylogeny.extrabitmanipulation.packet.PacketSetCollectionBox;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import io.netty.buffer.Unpooled;
import java.util.List;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.LevelBasedPermissionSet;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Blaze;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/** Server-side integration coverage that deliberately exercises world and networking boundaries. */
public final class ExtraBitManipulationServerSystemGameTests
{
	@GameTest
	public void entityBitCollisionPlacesDropsAndHandlesFluids(GameTestHelper helper) throws Exception
	{
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		ItemStack stoneBit = api.getBitItem(Blocks.STONE.defaultBlockState());
		ItemStack waterBit = api.getBitItem(Fluids.WATER.defaultFluidState().createLegacyBlock());
		ItemStack lavaBit = api.getBitItem(Fluids.LAVA.defaultFluidState().createLegacyBlock());
		helper.assertFalse(stoneBit.isEmpty(), "Chisels & Bits returned no stone bit");
		helper.assertFalse(waterBit.isEmpty(), "Chisels & Bits returned no water bit");
		helper.assertFalse(lavaBit.isEmpty(), "Chisels & Bits returned no lava bit");

		boolean oldIgniteEntities = Configs.disableIgniteEntities;
		boolean oldExtinguishEntities = Configs.disableExtinguishEntities;
		boolean oldIgniteBlocks = Configs.disableIgniteBlocks;
		boolean oldExtinguishBlocks = Configs.disableExtinguishBlocks;
		boolean oldBlazeDamageDisabled = Configs.thrownWaterBitBlazeDamageDisable;
		float oldBlazeDamage = Configs.thrownWaterBitBlazeDamage;
		int oldBurnTime = Configs.thrownLavaBitBurnTime;
		try
		{
			Configs.disableIgniteEntities = false;
			Configs.disableExtinguishEntities = false;
			Configs.disableIgniteBlocks = false;
			Configs.disableExtinguishBlocks = false;
			Configs.thrownWaterBitBlazeDamageDisable = false;
			Configs.thrownWaterBitBlazeDamage = 3.0F;
			Configs.thrownLavaBitBurnTime = 5;

			BlockPos placementBase = new BlockPos(1, 1, 1);
			helper.setBlock(placementBase, Blocks.STONE);
			BlockPos absoluteBase = helper.absolutePos(placementBase);
			Vec3 placementHit = new Vec3(
					absoluteBase.getX() + 1.0D, absoluteBase.getY() + 0.5D, absoluteBase.getZ() + 0.5D);
			impact(helper, stoneBit, placementHit,
					new BlockHitResult(placementHit, Direction.EAST, absoluteBase, false));
			BlockPos placedPos = absoluteBase.east();
			helper.assertTrue(api.isBlockChiseled(helper.getLevel(), placedPos),
					"a solid bit collision did not create a chiseled block");
			IBitAccess placedAccess = api.getBitAccess(helper.getLevel(), placedPos);
			helper.assertValueEqual(placedAccess.getBitAt(0, 8, 8).getState(), Blocks.STONE.defaultBlockState(),
					"a solid bit collision placed the wrong material");

			int dropsBefore = matchingDrops(helper, stoneBit).size();
			impact(helper, stoneBit, placementHit,
					new BlockHitResult(placementHit, Direction.EAST, absoluteBase, false));
			helper.assertValueEqual(matchingDrops(helper, stoneBit).size(), dropsBefore + 1,
					"an occupied bit collision did not return the thrown bit as an item");

			BlockPos fluidBase = new BlockPos(1, 1, 3);
			helper.setBlock(fluidBase, Blocks.STONE);
			helper.setBlock(fluidBase.east().below(), Blocks.NETHERRACK);
			BlockPos absoluteFluidBase = helper.absolutePos(fluidBase);
			Vec3 fluidHit = new Vec3(absoluteFluidBase.getX() + 1.0D,
					absoluteFluidBase.getY() + 0.5D, absoluteFluidBase.getZ() + 0.5D);
			impact(helper, lavaBit, fluidHit,
					new BlockHitResult(fluidHit, Direction.EAST, absoluteFluidBase, false));
			helper.assertValueEqual(helper.getLevel().getBlockState(absoluteFluidBase.east()).getBlock(), Blocks.FIRE,
					"a lava bit collision did not ignite the adjacent block space");
			impact(helper, waterBit, fluidHit,
					new BlockHitResult(fluidHit, Direction.EAST, absoluteFluidBase, false));
			helper.assertTrue(helper.getLevel().isEmptyBlock(absoluteFluidBase.east()),
					"a water bit collision did not extinguish adjacent fire");

			Zombie zombie = helper.spawnWithNoFreeWill(EntityTypes.ZOMBIE, new BlockPos(3, 1, 3));
			impact(helper, lavaBit, zombie.position(), new EntityHitResult(zombie));
			helper.assertTrue(zombie.isOnFire(), "a lava bit collision did not ignite an entity");
			impact(helper, waterBit, zombie.position(), new EntityHitResult(zombie));
			helper.assertFalse(zombie.isOnFire(), "a water bit collision did not extinguish an entity");

			Blaze blaze = helper.spawnWithNoFreeWill(EntityTypes.BLAZE, new BlockPos(3, 1, 1));
			float blazeHealth = blaze.getHealth();
			impact(helper, waterBit, blaze.position(), new EntityHitResult(blaze));
			helper.assertTrue(blaze.getHealth() < blazeHealth,
					"a water bit collision did not apply the configured Blaze damage");
		}
		finally
		{
			Configs.disableIgniteEntities = oldIgniteEntities;
			Configs.disableExtinguishEntities = oldExtinguishEntities;
			Configs.disableIgniteBlocks = oldIgniteBlocks;
			Configs.disableExtinguishBlocks = oldExtinguishBlocks;
			Configs.thrownWaterBitBlazeDamageDisable = oldBlazeDamageDisabled;
			Configs.thrownWaterBitBlazeDamage = oldBlazeDamage;
			Configs.thrownLavaBitBurnTime = oldBurnTime;
		}
		helper.succeed();
	}

	@GameTest
	public void vanityDeathDropsAndKeepInventoryLifecycle(GameTestHelper helper)
	{
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
		player.setPos(helper.absoluteVec(new Vec3(2.5D, 1.0D, 2.5D)));
		IChiseledArmorSlotsHandler slots = ChiseledArmorSlotsHandler.get(player);
		ItemStack helmet = nonEmptyArmor(ItemsExtraBitManipulation.chiseledHelmetDiamond, ArmorType.HELMET);
		GameRules rules = helper.getLevel().getGameRules();
		boolean oldKeepInventory = rules.get(GameRules.KEEP_INVENTORY);
		try
		{
			rules.set(GameRules.KEEP_INVENTORY, false, helper.getLevel().getServer());
			slots.setItem(0, helmet.copy());
			int dropsBefore = matchingDrops(helper, helmet).size();
			ServerLivingEntityEvents.AFTER_DEATH.invoker()
					.afterDeath(player, player.damageSources().generic());
			helper.assertTrue(slots.getItem(0).isEmpty(),
					"the death event did not clear the vanity armor slot");
			helper.assertValueEqual(matchingDrops(helper, helmet).size(), dropsBefore + 1,
					"the death event did not drop the vanity armor item");

			rules.set(GameRules.KEEP_INVENTORY, true, helper.getLevel().getServer());
			slots.setItem(0, helmet.copy());
			int keptDropsBefore = matchingDrops(helper, helmet).size();
			ServerLivingEntityEvents.AFTER_DEATH.invoker()
					.afterDeath(player, player.damageSources().generic());
			helper.assertFalse(slots.getItem(0).isEmpty(),
					"keepInventory did not preserve the vanity armor slot");
			helper.assertValueEqual(matchingDrops(helper, helmet).size(), keptDropsBefore,
					"keepInventory still dropped a vanity armor item");
		}
		finally
		{
			rules.set(GameRules.KEEP_INVENTORY, oldKeepInventory, helper.getLevel().getServer());
			slots.clearContent();
		}
		helper.succeed();
	}

	@GameTest
	@SuppressWarnings("removal")
	public void vanityCommandAndMenuPacketsUseRegisteredServerLifecycle(GameTestHelper helper) throws Exception
	{
		ServerPlayer player = helper.makeMockServerPlayerInLevel();
		try
		{
			CommandSourceStack source = new CommandSourceStack(
					CommandSource.NULL,
					player.position(),
					new Vec2(player.getXRot(), player.getYRot()),
					helper.getLevel(),
					LevelBasedPermissionSet.GAMEMASTER,
					player.getScoreboardName(),
					player.getDisplayName(),
					helper.getLevel().getServer(),
					player);
			CommandDispatcher<CommandSourceStack> dispatcher =
					helper.getLevel().getServer().getCommands().getDispatcher();
			String validCommand = "item replace entity @s slot.vanity.set0.head with "
					+ "extrabitmanipulation:chiseled_helmet[minecraft:custom_data={data:{type:0,notEmpty:1b}}]";
			int result = dispatcher.execute(validCommand, source);
			helper.assertValueEqual(result, 1, "the registered vanity command did not report success");
			IChiseledArmorSlotsHandler slots = ChiseledArmorSlotsHandler.get(player);
			helper.assertTrue(ItemStackHelper.isChiseledArmorNotEmpty(slots.getItem(0)),
					"the registered vanity command did not populate its target slot");

			try
			{
				dispatcher.execute(
						"item replace entity @s slot.vanity.set0.head with minecraft:stone", source);
				helper.fail("the vanity command accepted a non-armor stack");
			}
			catch (CommandSyntaxException expected)
			{
				helper.assertTrue(ItemStackHelper.isChiseledArmorNotEmpty(slots.getItem(0)),
						"a rejected vanity command changed the existing slot");
			}

			new PacketOpenInventoryGui(false).server(player);
			helper.assertTrue(player.containerMenu instanceof ContainerPlayerArmorSlots,
					"the vanity menu packet did not open the server vanity menu");
			new PacketOpenChiseledArmorGui().server(player);
			helper.assertTrue(player.containerMenu instanceof ContainerPlayerInventory,
					"the armor menu packet did not replace the previous server menu");

			player.setItemInHand(InteractionHand.MAIN_HAND,
					new ItemStack(ItemsExtraBitManipulation.modelingTool));
			new PacketOpenBitMappingGui().server(player);
			helper.assertTrue(player.containerMenu instanceof ContainerHeldItem,
					"the bit-mapping packet did not open for a modeling tool");
			Object currentMenu = player.containerMenu;
			player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Blocks.DIRT));
			new PacketOpenBitMappingGui().server(player);
			helper.assertTrue(player.containerMenu == currentMenu,
					"the bit-mapping packet opened a menu for an invalid held item");
			new PacketOpenInventoryGui(true).server(player);
			helper.assertTrue(player.containerMenu == player.inventoryMenu,
					"the close-menu packet did not restore the vanilla inventory menu");
		}
		finally
		{
			player.connection.disconnect(Component.literal("GameTest complete"));
		}
		helper.succeed();
	}

	@GameTest
	public void armorTemplateCreationAndCollectionMutateWorldAndArmor(GameTestHelper helper) throws Exception
	{
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
		BlockPos templateBase = helper.absolutePos(new BlockPos(1, 1, 1));
		helper.getLevel().setBlock(templateBase, Blocks.STONE.defaultBlockState(), 3);
		player.setPos(new Vec3(templateBase.getX() + 0.5D,
				templateBase.getY() + 1.0D, templateBase.getZ() - 0.5D));
		player.setYRot(0.0F);

		ItemChiseledArmor armorItem =
				(ItemChiseledArmor) ItemsExtraBitManipulation.chiseledHelmetDiamond;
		ItemStack armorStack = new ItemStack(armorItem);
		CompoundTag settings = new CompoundTag();
		settings.putInt(NBTKeys.ARMOR_MODE, 0);
		settings.putInt(NBTKeys.ARMOR_SCALE, 0);
		settings.putInt(NBTKeys.ARMOR_MOVING_PART, 0);
		settings.putBoolean(NBTKeys.ARMOR_TARGET_BITS, false);
		ItemStackHelper.setNBT(armorStack, settings);
		player.setItemInHand(InteractionHand.MAIN_HAND, armorStack);

		Vec3 localHit = new Vec3(0.5D, 1.0D, 0.5D);
		Vec3 absoluteHit = localHit.add(templateBase.getX(), templateBase.getY(), templateBase.getZ());
		ArmorBodyPartTemplateData templateData = new ArmorBodyPartTemplateData(settings, armorItem);
		AABB templateBox = ItemChiseledArmor.getBodyPartTemplateBox(
				player, Direction.UP, templateBase, absoluteHit, 0, ArmorMovingPart.HEAD);
		InteractionResult templateResult = ItemChiseledArmor.createBodyPartTemplate(
				player, helper.getLevel(), templateBase, Direction.UP, localHit, templateData);
		helper.assertValueEqual(templateResult, InteractionResult.SUCCESS,
				"body-part template creation failed for a valid creative request");
		helper.assertTrue(countTemplateBits(helper.getLevel(), templateBox) > 0,
				"body-part template creation did not place template bits in the world");
		CompoundTag referencedArmor = ItemStackHelper.getNBTOrNew(armorStack);
		helper.assertValueEqual(BitAreaHelper.readBlockPosFromNBT(referencedArmor, NBTKeys.ARMOR_POS),
				templateBase, "template creation did not save the collection reference position");

		BlockPos collectionBase = helper.absolutePos(new BlockPos(3, 1, 1));
		helper.getLevel().setBlock(collectionBase, Blocks.STONE.defaultBlockState(), 3);
		ItemStack stoneBit = ChiselsAndBitsAPIAccess.apiInstance.getBitItem(Blocks.STONE.defaultBlockState());
		Vec3 collectionHit = new Vec3(collectionBase.getX() + 1.0D,
				collectionBase.getY() + 0.5D, collectionBase.getZ() + 0.5D);
		helper.assertTrue(EntityBit.placeBit(helper.getLevel(), stoneBit, collectionBase,
				collectionHit, Direction.EAST, false), "could not create collection source bits");
		BlockPos collectionTarget = collectionBase.east();
		ArmorCollectionData collectionData = new ArmorCollectionData(
				ItemStackHelper.getNBTOrNew(armorStack), armorItem, new AABB(collectionTarget));
		helper.assertTrue(ItemChiseledArmor.collectArmorBlocks(player, collectionData),
				"armor collection did not import a chiseled source block");
		helper.assertTrue(ItemStackHelper.isChiseledArmorNotEmpty(armorStack),
				"armor collection did not mark the armor stack as non-empty");
		DataChiseledArmorPiece collected = new DataChiseledArmorPiece(
				ItemStackHelper.getNBTOrNew(armorStack), ArmorType.HELMET);
		helper.assertValueEqual(collected.getArmorItemsForPart(ArmorMovingPart.HEAD.getPartIndex()).size(), 1,
				"armor collection did not add exactly one block copy to the head part");
		helper.assertFalse(collected.getArmorItemForPart(ArmorMovingPart.HEAD.getPartIndex(), 0)
				.getStack().isEmpty(), "the collected armor block copy was empty");
		helper.succeed();
	}

	@GameTest
	public void collectionPacketCodecRejectsInvalidAndRemoteInput(GameTestHelper helper)
	{
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
		BlockPos nearby = helper.absolutePos(new BlockPos(1, 1, 1));
		player.setPos(new Vec3(nearby.getX() + 0.5D, nearby.getY() + 1.0D, nearby.getZ() + 0.5D));
		ItemStack armor = new ItemStack(ItemsExtraBitManipulation.chiseledHelmetDiamond);
		player.setItemInHand(InteractionHand.MAIN_HAND, armor);

		PacketSetCollectionBox invalid = new PacketSetCollectionBox(
				Float.NaN, false, Direction.NORTH, nearby, Direction.UP,
				new Vec3(Double.NaN, 0.5D, 0.5D));
		RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
				Unpooled.buffer(), helper.getLevel().registryAccess());
		PacketSetCollectionBox decoded;
		try
		{
			PacketSetCollectionBox.STREAM_CODEC.encode(buffer, invalid);
			decoded = PacketSetCollectionBox.STREAM_CODEC.decode(buffer);
		}
		finally
		{
			buffer.release();
		}
		helper.assertValueEqual(decoded.type(), PacketSetCollectionBox.TYPE,
				"the collection packet codec changed the payload type");
		decoded.server(player);
		helper.assertFalse(ItemStackHelper.getNBTOrNew(armor).contains(NBTKeys.ARMOR_POS),
				"non-finite collection packet data mutated the held armor");

		new PacketSetCollectionBox(0.0F, false, Direction.NORTH,
				nearby.offset(128, 0, 0), Direction.UP, new Vec3(0.5D, 0.5D, 0.5D)).server(player);
		helper.assertFalse(ItemStackHelper.getNBTOrNew(armor).contains(NBTKeys.ARMOR_POS),
				"a remote collection packet mutated the held armor");

		Vec3 validHit = new Vec3(0.25D, 0.5D, 0.75D);
		new PacketSetCollectionBox(45.0F, true, Direction.WEST,
				nearby, Direction.UP, validHit).server(player);
		CompoundTag written = ItemStackHelper.getNBTOrNew(armor);
		helper.assertValueEqual(BitAreaHelper.readBlockPosFromNBT(written, NBTKeys.ARMOR_POS), nearby,
				"a valid collection packet did not save its position");
		helper.assertValueEqual(BitAreaHelper.readFacingFromNBT(written, NBTKeys.ARMOR_FACING_BOX),
				Direction.WEST, "a valid collection packet did not save its box facing");
		helper.assertValueEqual(BitAreaHelper.readVecFromNBT(written, NBTKeys.ARMOR_HIT), validHit,
				"a valid collection packet did not save its hit vector");
		helper.succeed();
	}

	private static void impact(GameTestHelper helper, ItemStack stack, Vec3 position, HitResult result)
	{
		ExposedEntityBit bit = new ExposedEntityBit(helper.getLevel(), stack, position);
		helper.assertTrue(helper.getLevel().addFreshEntity(bit), "could not spawn the test bit projectile");
		bit.impact(result);
		helper.assertTrue(bit.isRemoved(), "the impacted bit projectile was not discarded");
	}

	private static List<ItemEntity> matchingDrops(GameTestHelper helper, ItemStack expected)
	{
		ItemVariant variant = ItemVariant.of(expected);
		return helper.getEntities(EntityTypes.ITEM).stream()
				.filter(item -> variant.matches(item.getItem()))
				.toList();
	}

	private static int countTemplateBits(ServerLevel level, AABB box) throws Exception
	{
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		int count = 0;
		for (int x = (int) Math.floor(box.minX); x <= Math.ceil(box.maxX); x++)
		{
			for (int y = (int) Math.floor(box.minY); y <= Math.ceil(box.maxY); y++)
			{
				for (int z = (int) Math.floor(box.minZ); z <= Math.ceil(box.maxZ); z++)
				{
					BlockPos pos = new BlockPos(x, y, z);
					if (!api.isBlockChiseled(level, pos))
						continue;
					IBitAccess access = api.getBitAccess(level, pos);
					for (int bitX = 0; bitX < 16; bitX++)
						for (int bitY = 0; bitY < 16; bitY++)
							for (int bitZ = 0; bitZ < 16; bitZ++)
								{
									var state = access.getBitAt(bitX, bitY, bitZ).getState();
									if (state != null && state.equals(
											BlocksExtraBitManipulation.bodyPartTemplate.defaultBlockState()))
										count++;
								}
				}
			}
		}
		return count;
	}

	private static ItemStack nonEmptyArmor(Item item, ArmorType armorType)
	{
		ItemStack stack = new ItemStack(item);
		CompoundTag root = new CompoundTag();
		CompoundTag armorData = new CompoundTag();
		armorData.putInt(NBTKeys.ARMOR_TYPE, armorType.ordinal());
		armorData.putBoolean(NBTKeys.ARMOR_NOT_EMPTY, true);
		root.put(NBTKeys.ARMOR_DATA, armorData);
		ItemStackHelper.setNBT(stack, root);
		return stack;
	}

	private static final class ExposedEntityBit extends EntityBit
	{
		private ExposedEntityBit(ServerLevel level, ItemStack stack, Vec3 position)
		{
			super(EntitiesExtraBitManipulation.entityBit, level);
			setItem(stack.copyWithCount(1));
			setPos(position);
		}

		private void impact(HitResult result)
		{
			onHit(result);
		}
	}
}
