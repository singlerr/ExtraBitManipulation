package com.phylogeny.extrabitmanipulation.gametest;

import com.mojang.serialization.DynamicOps;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsStorage;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorTransferSelfCheck;
import com.phylogeny.extrabitmanipulation.config.ConfigConstructionSelfCheck;
import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerArmorSlots;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerInventory;
import com.phylogeny.extrabitmanipulation.container.SlotChiseledArmor;
import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.ModelWriteData;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.SculptingData;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsBoundsSelfCheck;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.BlocksExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.EntitiesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ParticlesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.SoundsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.BitToolPortSelfCheck;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ModelMovingPart;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.packet.PacketMappingValidationSelfCheck;
import com.phylogeny.extrabitmanipulation.recipe.RecipeChiseledArmor;
import com.phylogeny.extrabitmanipulation.recipe.RecipeChiseledArmorSelfCheck;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import com.phylogeny.extrabitmanipulation.shape.AsymmetricalShape;
import com.phylogeny.extrabitmanipulation.shape.Cone;
import com.phylogeny.extrabitmanipulation.shape.ConeElliptic;
import com.phylogeny.extrabitmanipulation.shape.Cube;
import com.phylogeny.extrabitmanipulation.shape.Cuboid;
import com.phylogeny.extrabitmanipulation.shape.Cylinder;
import com.phylogeny.extrabitmanipulation.shape.CylinderElliptic;
import com.phylogeny.extrabitmanipulation.shape.Ellipsoid;
import com.phylogeny.extrabitmanipulation.shape.PrismIsoscelesTriangular;
import com.phylogeny.extrabitmanipulation.shape.PyramidIsoscelesTriangular;
import com.phylogeny.extrabitmanipulation.shape.PyramidRectangular;
import com.phylogeny.extrabitmanipulation.shape.PyramidSquare;
import com.phylogeny.extrabitmanipulation.shape.Shape;
import com.phylogeny.extrabitmanipulation.shape.ShapeBoundarySelfCheck;
import com.phylogeny.extrabitmanipulation.shape.Sphere;
import com.phylogeny.extrabitmanipulation.shape.SymmetricalShape;
import io.netty.buffer.Unpooled;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mod.chiselsandbits.api.IBitAccess;
import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.registry.ModItems;
import net.fabricmc.fabric.api.gametest.v1.GameTest;
import net.fabricmc.fabric.api.transfer.v1.item.ContainerStorage;
import net.fabricmc.fabric.api.transfer.v1.item.ItemVariant;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.entity.DispenserBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public final class ExtraBitManipulationGameTests
{
	private static List<RecipeCase> armorRecipes()
	{
		return List.of(
			new RecipeCase("diamond_helmet_to_chiseled_helmet", Items.DIAMOND_HELMET,
					ItemsExtraBitManipulation.chiseledHelmetDiamond, 272),
			new RecipeCase("diamond_chestplate_to_chiseled_chestplate", Items.DIAMOND_CHESTPLATE,
					ItemsExtraBitManipulation.chiseledChestplateDiamond, 444),
			new RecipeCase("diamond_leggings_to_chiseled_leggings", Items.DIAMOND_LEGGINGS,
					ItemsExtraBitManipulation.chiseledLeggingsDiamond, 572),
			new RecipeCase("diamond_boots_to_chiseled_boots", Items.DIAMOND_BOOTS,
					ItemsExtraBitManipulation.chiseledBootsDiamond, 272),
			new RecipeCase("iron_helmet_to_chiseled_helmet_iron", Items.IRON_HELMET,
					ItemsExtraBitManipulation.chiseledHelmetIron, 272),
			new RecipeCase("iron_chestplate_to_chiseled_chestplate_iron", Items.IRON_CHESTPLATE,
					ItemsExtraBitManipulation.chiseledChestplateIron, 444),
			new RecipeCase("iron_leggings_to_chiseled_leggings_iron", Items.IRON_LEGGINGS,
					ItemsExtraBitManipulation.chiseledLeggingsIron, 572),
			new RecipeCase("iron_boots_to_chiseled_boots_iron", Items.IRON_BOOTS,
					ItemsExtraBitManipulation.chiseledBootsIron, 272),
			new RecipeCase("chiseled_helmet_to_diamond_helmet", ItemsExtraBitManipulation.chiseledHelmetDiamond,
					Items.DIAMOND_HELMET, 272),
			new RecipeCase("chiseled_chestplate_to_diamond_chestplate", ItemsExtraBitManipulation.chiseledChestplateDiamond,
					Items.DIAMOND_CHESTPLATE, 444),
			new RecipeCase("chiseled_leggings_to_diamond_leggings", ItemsExtraBitManipulation.chiseledLeggingsDiamond,
					Items.DIAMOND_LEGGINGS, 572),
			new RecipeCase("chiseled_boots_to_diamond_boots", ItemsExtraBitManipulation.chiseledBootsDiamond,
					Items.DIAMOND_BOOTS, 272),
			new RecipeCase("chiseled_helmet_iron_to_iron_helmet", ItemsExtraBitManipulation.chiseledHelmetIron,
					Items.IRON_HELMET, 272),
			new RecipeCase("chiseled_chestplate_iron_to_iron_chestplate", ItemsExtraBitManipulation.chiseledChestplateIron,
					Items.IRON_CHESTPLATE, 444),
			new RecipeCase("chiseled_leggings_iron_to_iron_leggings", ItemsExtraBitManipulation.chiseledLeggingsIron,
					Items.IRON_LEGGINGS, 572),
			new RecipeCase("chiseled_boots_iron_to_iron_boots", ItemsExtraBitManipulation.chiseledBootsIron,
					Items.IRON_BOOTS, 272));
	}

	@GameTest
	public void commonLogicSelfChecks(GameTestHelper helper)
	{
		ChiseledArmorTransferSelfCheck.main(new String[0]);
		ConfigConstructionSelfCheck.main(new String[0]);
		BitToolSettingsBoundsSelfCheck.main(new String[0]);
		BitToolPortSelfCheck.main(new String[0]);
		PacketMappingValidationSelfCheck.main(new String[0]);
		RecipeChiseledArmorSelfCheck.main(new String[0]);
		ShapeBoundarySelfCheck.main(new String[0]);
		helper.succeed();
	}

	@GameTest
	public void registriesAndDataPackRecipesAreLoaded(GameTestHelper helper)
	{
		List<Item> creativeItems = ItemsExtraBitManipulation.creativeTabItems();
		helper.assertValueEqual(creativeItems.size(), 22, "creative tab item count changed");
		helper.assertValueEqual(new HashSet<>(creativeItems).size(), creativeItems.size(),
				"creative tab contains duplicate items");
		for (Item item : creativeItems)
			helper.assertTrue(BuiltInRegistries.ITEM.getKey(item).getNamespace().equals(Reference.MOD_ID),
					"unregistered or foreign item in the EBM creative tab: " + item);

		helper.assertValueEqual(BuiltInRegistries.BLOCK.getKey(BlocksExtraBitManipulation.bodyPartTemplate),
				ExtraBitManipulation.id("bodypart_template"), "bodypart template block was not registered");
		helper.assertValueEqual(BuiltInRegistries.ENTITY_TYPE.getKey(EntitiesExtraBitManipulation.entityBit),
				ExtraBitManipulation.id("entity_bit"), "thrown bit entity was not registered");
		helper.assertValueEqual(BuiltInRegistries.MENU.getKey(MenusExtraBitManipulation.BIT_MAPPING),
				ExtraBitManipulation.id("bit_mapping"), "bit mapping menu was not registered");
		helper.assertValueEqual(BuiltInRegistries.MENU.getKey(MenusExtraBitManipulation.CHISELED_ARMOR),
				ExtraBitManipulation.id("chiseled_armor"), "chiseled armor menu was not registered");
		helper.assertValueEqual(BuiltInRegistries.MENU.getKey(MenusExtraBitManipulation.CHISELED_ARMOR_SLOTS),
				ExtraBitManipulation.id("chiseled_armor_slots"), "vanity armor menu was not registered");
		helper.assertValueEqual(BuiltInRegistries.PARTICLE_TYPE.getKey(ParticlesExtraBitManipulation.BIT_SPLASH),
				ExtraBitManipulation.id("bit_splash"), "bit splash particle was not registered");
		helper.assertValueEqual(BuiltInRegistries.SOUND_EVENT.getKey(SoundsExtraBitManipulation.boxCheck),
				ExtraBitManipulation.id("box_check"), "checkbox sound was not registered");
		helper.assertValueEqual(BuiltInRegistries.SOUND_EVENT.getKey(SoundsExtraBitManipulation.boxUncheck),
				ExtraBitManipulation.id("box_uncheck"), "checkbox sound was not registered");
		helper.assertValueEqual(BuiltInRegistries.RECIPE_SERIALIZER.getKey(RecipeChiseledArmor.serializer()),
				ExtraBitManipulation.id("chiseled_armor"), "armor recipe serializer was not registered");
		helper.assertTrue(ChiselsAndBitsAPIAccess.apiInstance != null, "Chisels & Bits API was not available");

		long recipeCount = helper.getLevel().recipeAccess().getRecipes().stream()
				.filter(holder -> holder.id().identifier().getNamespace().equals(Reference.MOD_ID))
				.count();
		long armorRecipeCount = helper.getLevel().recipeAccess().getRecipes().stream()
				.filter(holder -> holder.value() instanceof RecipeChiseledArmor).count();
		helper.assertValueEqual(recipeCount, 32L, "not all EBM data-pack recipes loaded");
		helper.assertValueEqual(armorRecipeCount, 16L, "not all custom armor recipes loaded");
		helper.succeed();
	}

	@GameTest
	public void allCustomArmorRecipesCraftAndDamageTheChisel(GameTestHelper helper)
	{
		for (RecipeCase testCase : armorRecipes())
		{
			ResourceKey<Recipe<?>> key = ResourceKey.create(Registries.RECIPE, ExtraBitManipulation.id(testCase.id));
			Recipe<?> loaded = helper.getLevel().recipeAccess().byKey(key)
					.orElseThrow(() -> helper.assertionException("missing recipe " + testCase.id)).value();
			helper.assertTrue(loaded instanceof RecipeChiseledArmor,
					"recipe did not use the EBM armor serializer: " + testCase.id);
			RecipeChiseledArmor recipe = (RecipeChiseledArmor) loaded;
			ItemStack chisel = new ItemStack(ModItems.ITEM_CHISEL_NETHERITE.get());
			CraftingInput input = CraftingInput.of(2, 1,
					List.of(new ItemStack(testCase.input), chisel));
			helper.assertTrue(recipe.matches(input, helper.getLevel()), "recipe did not match: " + testCase.id);
			helper.assertValueEqual(recipe.assemble(input).getItem(), testCase.output,
					"recipe output changed: " + testCase.id);
			ItemStack remainder = recipe.getRemainingItems(input).get(1);
			helper.assertValueEqual(remainder.getItem(), chisel.getItem(),
					"recipe did not return the chisel: " + testCase.id);
			helper.assertValueEqual(remainder.getDamageValue(), testCase.bitCost,
					"recipe charged the wrong bit cost: " + testCase.id);
		}

		RecipeChiseledArmor recipe = (RecipeChiseledArmor) helper.getLevel().recipeAccess()
				.byKey(ResourceKey.create(Registries.RECIPE,
						ExtraBitManipulation.id("diamond_helmet_to_chiseled_helmet"))).orElseThrow().value();
		CraftingInput invalid = CraftingInput.of(3, 1, List.of(new ItemStack(Items.DIAMOND_HELMET),
				new ItemStack(ModItems.ITEM_CHISEL_NETHERITE.get()), new ItemStack(Items.DIRT)));
		helper.assertFalse(recipe.matches(invalid, helper.getLevel()), "armor recipe accepted an extra ingredient");
		helper.succeed();
	}

	@GameTest
	public void vanityArmorTransferPreservesConcealment(GameTestHelper helper)
	{
		Player player = helper.makeMockServerPlayer(GameType.CREATIVE);
		ItemStack helmet = nonEmptyArmor(ItemsExtraBitManipulation.chiseledHelmetDiamond, ArmorType.HELMET);
		CompoundTag root = ItemStackHelper.getNBTOrNew(helmet);
		ModelPartConcealer concealer = new ModelPartConcealer();
		concealer.addOrRemove(ModelMovingPart.HEAD.ordinal(), false, false);
		concealer.saveToNBT(root);
		ItemStackHelper.setNBT(helmet, root);

		ContainerStorage storage = ChiseledArmorSlotsHandler.TRANSFER_STORAGE.find(player, null);
		if (storage == null)
		{
			helper.fail("chiseled armor Transfer API lookup was not registered");
			return;
		}

		ItemVariant variant = ItemVariant.of(helmet);
		try (Transaction transaction = Transaction.openOuter())
		{
			helper.assertValueEqual(storage.getSlot(ArmorType.CHESTPLATE.ordinal())
					.insert(variant, 1, transaction), 0L, "helmet entered a chest vanity slot");
		}
		try (Transaction transaction = Transaction.openOuter())
		{
			helper.assertValueEqual(storage.getSlot(ArmorType.HELMET.ordinal())
					.insert(variant, 1, transaction), 1L, "helmet did not enter its vanity slot");
		}
		helper.assertTrue(ChiseledArmorSlotsHandler.get(player).getItem(ArmorType.HELMET.ordinal()).isEmpty(),
				"rolled-back Transfer API transaction changed the vanity slot");
		try (Transaction transaction = Transaction.openOuter())
		{
			helper.assertValueEqual(storage.getSlot(ArmorType.HELMET.ordinal())
					.insert(variant, 1, transaction), 1L, "helmet did not enter its vanity slot");
			transaction.commit();
		}

		ChiseledArmorSlotsHandler slots = ChiseledArmorSlotsHandler.get(player);
		helper.assertTrue(variant.matches(slots.getItem(ArmorType.HELMET.ordinal())),
				"Transfer API changed the stored armor components");
		ModelPartConcealer storedConcealer = slots.getModelPartConcealer();
		helper.assertTrue(storedConcealer != null && storedConcealer.contains(ModelMovingPart.HEAD, false),
				"stored vanity armor lost its concealed head flag");

		try (Transaction transaction = Transaction.openOuter())
		{
			helper.assertValueEqual(storage.getSlot(ArmorType.HELMET.ordinal())
					.extract(variant, 1, transaction), 1L, "helmet could not leave its vanity slot");
			transaction.commit();
		}
		helper.assertTrue(slots.getItem(ArmorType.HELMET.ordinal()).isEmpty(),
				"vanity slot was not empty after extraction");
		helper.assertTrue(slots.getModelPartConcealer() == null,
				"concealment remained after its vanity armor was extracted");
		helper.succeed();
	}

	@GameTest
	public void vanityStorageCodecsAndMenusCoverAllSlots(GameTestHelper helper)
	{
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
		ChiseledArmorSlotsHandler slots = ChiseledArmorSlotsHandler.get(player);
		Item[] armor = {
			ItemsExtraBitManipulation.chiseledHelmetDiamond,
			ItemsExtraBitManipulation.chiseledChestplateDiamond,
			ItemsExtraBitManipulation.chiseledLeggingsDiamond,
			ItemsExtraBitManipulation.chiseledBootsDiamond
		};

		slots.setItem(0, new ItemStack(armor[0]));
		helper.assertTrue(slots.getItem(0).isEmpty(), "empty chiseled armor entered a vanity slot");
		for (int slot = 0; slot < ChiseledArmorSlotsHandler.COUNT_SLOTS_TOTAL; slot++)
		{
			ArmorType type = ArmorType.values()[slot % ChiseledArmorSlotsHandler.COUNT_TYPES];
			ItemStack stack = nonEmptyArmor(armor[type.ordinal()], type);
			slots.setItem(slot, stack.copyWithCount(2));
			helper.assertValueEqual(slots.getItem(slot).getCount(), 1,
					"vanity storage did not clamp the stack to one in slot " + slot);
			helper.assertTrue(slots.hasArmorSet(slot / ChiseledArmorSlotsHandler.COUNT_TYPES),
					"vanity set was not visible in slot " + slot);
			helper.assertTrue(slots.hasArmorType(type.ordinal()), "vanity armor type was not visible");
		}

		ChiseledArmorSlotsStorage stored = player.getAttachedOrCreate(ChiseledArmorSlotsStorage.TYPE);
		DynamicOps<Tag> ops = RegistryOps.create(NbtOps.INSTANCE, helper.getLevel().registryAccess());
		Tag encoded = ChiseledArmorSlotsStorage.CODEC.encodeStart(ops, stored).getOrThrow();
		ChiseledArmorSlotsStorage decoded = ChiseledArmorSlotsStorage.CODEC.parse(ops, encoded).getOrThrow();
		assertStorage(helper, decoded, "persistent codec");

		RegistryFriendlyByteBuf buffer = new RegistryFriendlyByteBuf(
				Unpooled.buffer(), helper.getLevel().registryAccess());
		try
		{
			ChiseledArmorSlotsStorage.STREAM_CODEC.encode(buffer, stored);
			assertStorage(helper, ChiseledArmorSlotsStorage.STREAM_CODEC.decode(buffer), "sync codec");
		}
		finally
		{
			buffer.release();
		}

		ContainerPlayerInventory inventoryMenu = new ContainerPlayerInventory(1, player.getInventory());
		ContainerHeldItem heldMenu = new ContainerHeldItem(2, player.getInventory());
		ContainerPlayerArmorSlots armorMenu = new ContainerPlayerArmorSlots(3, player.getInventory());
		helper.assertValueEqual(inventoryMenu.slots.size(), 36, "chiseled armor inventory menu slot count changed");
		helper.assertValueEqual(heldMenu.slots.size(), 36, "bit mapping menu slot count changed");
		helper.assertValueEqual(armorMenu.slots.size(), 62, "vanity armor menu slot count changed");
		Slot customHelmet = armorMenu.getSlot(ContainerPlayerArmorSlots.CUSTOM_SLOT_START);
		helper.assertTrue(customHelmet instanceof SlotChiseledArmor, "custom vanity slot type changed");
		helper.assertTrue(customHelmet.mayPlace(nonEmptyArmor(armor[0], ArmorType.HELMET)),
				"helmet was rejected by its vanity menu slot");
		helper.assertFalse(customHelmet.mayPlace(nonEmptyArmor(armor[1], ArmorType.CHESTPLATE)),
				"chestplate entered a helmet vanity menu slot");
		((SlotChiseledArmor) customHelmet).setDisabled(true);
		helper.assertFalse(customHelmet.isActive(), "disabled vanity slot stayed active");
		helper.succeed();
	}

	@GameTest
	public void everyShapeImplementationProducesBoundedGeometry(GameTestHelper helper)
	{
		for (int direction = 0; direction < 6; direction++)
		{
			assertSymmetricalShape(helper, new Sphere(), direction, "sphere");
			assertSymmetricalShape(helper, new Cylinder(), direction, "cylinder");
			assertSymmetricalShape(helper, new Cone(), direction, "cone");
			assertSymmetricalShape(helper, new Cube(), direction, "cube");
			assertAsymmetricalShape(helper, new Ellipsoid(), direction, "ellipsoid");
			assertAsymmetricalShape(helper, new CylinderElliptic(), direction, "elliptic cylinder");
			assertAsymmetricalShape(helper, new ConeElliptic(), direction, "elliptic cone");
			assertAsymmetricalShape(helper, new Cuboid(), direction, "cuboid");
			assertAsymmetricalShape(helper, new PyramidRectangular(), direction, "rectangular pyramid");
			assertSymmetricalShape(helper, new PyramidSquare(), direction, "square pyramid");
		}
		for (int direction = 0; direction < 24; direction++)
		{
			PrismIsoscelesTriangular prism = new PrismIsoscelesTriangular();
			prism.setEquilateral(true);
			assertAsymmetricalShape(helper, prism, direction, "triangular prism");
			PyramidIsoscelesTriangular pyramid = new PyramidIsoscelesTriangular();
			pyramid.setEquilateral(true);
			assertAsymmetricalShape(helper, pyramid, direction, "triangular pyramid");
		}
		helper.succeed();
	}

	@GameTest
	public void bodyPartTemplateDropsItsRegisteredItem(GameTestHelper helper)
	{
		BlockPos pos = new BlockPos(1, 1, 1);
		helper.setBlock(pos, BlocksExtraBitManipulation.bodyPartTemplate);
		helper.assertBlockPresent(BlocksExtraBitManipulation.bodyPartTemplate, pos);
		helper.getLevel().destroyBlock(helper.absolutePos(pos), true);
		helper.succeedWhen(() ->
				helper.assertItemEntityPresent(ItemsExtraBitManipulation.bodyPartTemplate, pos, 2.0D));
	}

	@GameTest
	public void chiselsAndBitsPlacementAndDispenserBehaviorWork(GameTestHelper helper) throws Exception
	{
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		ItemStack stoneBit = api.getBitItem(Blocks.STONE.defaultBlockState());
		helper.assertFalse(stoneBit.isEmpty(), "Chisels & Bits returned no stone bit");

		BlockPos base = new BlockPos(1, 1, 1);
		helper.setBlock(base, Blocks.STONE);
		BlockPos absoluteBase = helper.absolutePos(base);
		boolean placed = EntityBit.placeBit(helper.getLevel(), stoneBit, absoluteBase,
				new Vec3(absoluteBase.getX() + 1.0D, absoluteBase.getY() + 0.5D,
						absoluteBase.getZ() + 0.5D), Direction.EAST, false);
		BlockPos target = absoluteBase.east();
		helper.assertTrue(placed && api.isBlockChiseled(helper.getLevel(), target),
				"thrown-bit placement did not create a chiseled block");
		IBitAccess access = api.getBitAccess(helper.getLevel(), target);
		helper.assertValueEqual(access.getBitAt(0, 8, 8).getState(), Blocks.STONE.defaultBlockState(),
				"thrown-bit placement wrote the wrong bit state");

		BlockPos dispenserPos = new BlockPos(3, 1, 1);
		BlockState dispenserState = Blocks.DISPENSER.defaultBlockState()
				.setValue(DispenserBlock.FACING, Direction.EAST);
		helper.setBlock(dispenserPos, dispenserState);
		DispenserBlockEntity dispenser = helper.getBlockEntity(dispenserPos, DispenserBlockEntity.class);
		DispenseItemBehavior behavior = DispenserBlock.DISPENSER_REGISTRY.get(stoneBit.getItem());
		helper.assertTrue(behavior != null, "stone bit dispenser behavior was not registered");
		ItemStack remaining = behavior.dispense(new BlockSource(helper.getLevel(),
				helper.absolutePos(dispenserPos), dispenserState, dispenser), stoneBit.copyWithCount(2));
		helper.assertValueEqual(remaining.getCount(), 1, "bit dispenser consumed the wrong count");
		List<EntityBit> entities = helper.getEntities(EntitiesExtraBitManipulation.entityBit);
		helper.assertValueEqual(entities.size(), 1, "bit dispenser did not spawn exactly one thrown bit");
		helper.assertTrue(ItemVariant.of(stoneBit).matches(entities.getFirst().getBitStack()),
				"bit dispenser changed the thrown bit components");
		helper.succeed();
	}

	@GameTest
	public void bitWrenchTransformsRealChiseledData(GameTestHelper helper) throws Exception
	{
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
		ItemBitWrench wrench = (ItemBitWrench) ItemsExtraBitManipulation.bitWrench;
		ItemStack stack = new ItemStack(wrench);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
		BlockPos target = helper.absolutePos(new BlockPos(5, 1, 1));
		IBitAccess access = createSingleBitBlock(api, helper, target, 1, 2, 3);

		helper.assertValueEqual(wrench.useWrench(stack, player, helper.getLevel(), target,
				Direction.UP, true, false), InteractionResult.SUCCESS, "wrench rotation failed");
		access = api.getBitAccess(helper.getLevel(), target);
		assertSingleBitAt(helper, access, 12, 2, 1, "wrench rotation");

		wrench.cycleModes(stack, true);
		helper.assertValueEqual(wrench.useWrench(stack, player, helper.getLevel(), target,
				Direction.UP, true, false), InteractionResult.SUCCESS, "wrench mirror failed");
		access = api.getBitAccess(helper.getLevel(), target);
		assertSingleBitAt(helper, access, 12, 13, 1, "wrench mirror");

		wrench.cycleModes(stack, true);
		helper.assertValueEqual(wrench.useWrench(stack, player, helper.getLevel(), target,
				Direction.EAST, true, false), InteractionResult.SUCCESS, "wrench translation failed");
		access = api.getBitAccess(helper.getLevel(), target);
		assertSingleBitAt(helper, access, 11, 13, 1, "wrench translation");

		wrench.cycleModes(stack, true);
		helper.assertValueEqual(wrench.useWrench(stack, player, helper.getLevel(), target,
				Direction.UP, true, false), InteractionResult.SUCCESS, "wrench inversion failed");
		access = api.getBitAccess(helper.getLevel(), target);
		helper.assertValueEqual(countNonAir(access), 4095, "wrench inversion did not invert every bit");
		helper.assertTrue(access.getBitAt(11, 13, 1).isAir(), "wrench inversion filled the original bit");
		helper.succeed();
	}

	@GameTest
	public void modelingToolBuildsSavedBlockStateModel(GameTestHelper helper) throws Exception
	{
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
		ItemModelingTool tool = (ItemModelingTool) ItemsExtraBitManipulation.modelingTool;
		ItemStack stack = new ItemStack(tool);
		CompoundTag nbt = ItemStackHelper.initNBT(stack);
		int[] states = new int[4096];
		states[0] = Block.getId(Blocks.STONE.defaultBlockState());
		nbt.putIntArray(NBTKeys.SAVED_STATES, states);
		ItemStackHelper.setNBT(stack, nbt);
		player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);

		BlockPos target = helper.absolutePos(new BlockPos(7, 1, 1));
		helper.assertValueEqual(tool.createModel(stack, player, helper.getLevel(), target,
				Direction.UP, new ModelWriteData(true)), InteractionResult.SUCCESS,
				"modeling tool rejected valid saved states");
		helper.assertTrue(api.isBlockChiseled(helper.getLevel(), target),
				"modeling tool did not create a C&B block");
		IBitAccess access = api.getBitAccess(helper.getLevel(), target);
		assertSingleBitAt(helper, access, 0, 0, 0, "modeling tool");
		helper.assertValueEqual(access.getBitAt(0, 0, 0).getState(), Blocks.STONE.defaultBlockState(),
				"modeling tool mapped the saved state to the wrong bit");
		helper.succeed();
	}

	@GameTest
	public void allSculptingToolsMutateChiselsAndBitsBlocks(GameTestHelper helper) throws Exception
	{
		IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
		ServerPlayer player = (ServerPlayer) helper.makeMockServerPlayer(GameType.CREATIVE);
		IBitBrush stone = api.createBrushFromState(Blocks.STONE.defaultBlockState());
		Item[] tools = {
			ItemsExtraBitManipulation.sculptingLoop,
			ItemsExtraBitManipulation.sculptingSquare,
			ItemsExtraBitManipulation.sculptingSpadeCurved,
			ItemsExtraBitManipulation.sculptingSpadeSquared
		};

		for (int index = 0; index < tools.length; index++)
		{
			ItemSculptingTool tool = (ItemSculptingTool) tools[index];
			ItemStack stack = new ItemStack(tool);
			tool.initialize(stack);
			BitToolSettingsHelper.setSculptMode(player, stack, 0, null);
			BitToolSettingsHelper.setDirection(player, stack, Direction.UP.get3DDataValue(), null);
			BitToolSettingsHelper.setShapeType(player, stack, tool.isCurved(), tool.isCurved() ? 0 : 3, null);
			BitToolSettingsHelper.setSemiDiameter(player, stack, 2, null);
			BitToolSettingsHelper.setHollowShape(player, stack, tool.removeBits(), false, null);
			BitToolSettingsHelper.setEndsOpen(player, stack, false, null);
			BitToolSettingsHelper.setWallThickness(player, stack, 1, null);
			BitToolSettingsHelper.setShapeOffset(player, stack, false, null);
			if (!tool.removeBits())
				BitToolSettingsHelper.setBitStack(player, stack, false, stone, null);
			player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND, stack);
			SculptingData data = new SculptingData(ItemStackHelper.getNBTOrNew(stack), tool);

			BlockPos base = helper.absolutePos(new BlockPos(9 + index * 2, 1, 1));
			helper.getLevel().setBlockAndUpdate(base, Blocks.STONE.defaultBlockState());
			Vec3 hit = tool.removeBits()
					? new Vec3(base.getX() + 0.5D, base.getY() + 0.5D, base.getZ() + 0.5D)
					: new Vec3(base.getX() + 0.5D, base.getY() + 1.0D, base.getZ() + 0.5D);
			BlockPos changedPos = tool.removeBits() ? base : base.above();
			helper.assertTrue(tool.sculptBlocks(stack, player, helper.getLevel(), base,
					Direction.UP, hit, null, data), "sculpting tool made no change: " + tools[index]);
			helper.assertTrue(api.isBlockChiseled(helper.getLevel(), changedPos),
					"sculpting tool did not create a C&B block: " + tools[index]);
			int nonAir = countNonAir(api.getBitAccess(helper.getLevel(), changedPos));
			helper.assertTrue(tool.removeBits() ? nonAir > 0 && nonAir < 4096 : nonAir > 0,
					"sculpting tool changed the wrong number of bits: " + tools[index]);
		}
		helper.succeed();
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

	private static IBitAccess createSingleBitBlock(IChiselAndBitsAPI api, GameTestHelper helper,
			BlockPos target, int x, int y, int z) throws Exception
	{
		ItemStack stoneBit = api.getBitItem(Blocks.STONE.defaultBlockState());
		BlockPos base = target.west();
		helper.getLevel().setBlockAndUpdate(base, Blocks.STONE.defaultBlockState());
		helper.assertTrue(EntityBit.placeBit(helper.getLevel(), stoneBit, base,
				new Vec3(target.getX(), target.getY() + 0.5D, target.getZ() + 0.5D),
				Direction.EAST, false), "failed to create single-bit C&B block");
		IBitAccess access = api.getBitAccess(helper.getLevel(), target);
		for (int i = 0; i < 16; i++)
			for (int j = 0; j < 16; j++)
				for (int k = 0; k < 16; k++)
					access.setBitAt(i, j, k, null);
		access.setBitAt(x, y, z, api.createBrushFromState(Blocks.STONE.defaultBlockState()));
		access.commitChanges(true);
		return api.getBitAccess(helper.getLevel(), target);
	}

	private static void assertSingleBitAt(GameTestHelper helper, IBitAccess access,
			int x, int y, int z, String operation)
	{
		helper.assertValueEqual(countNonAir(access), 1, operation + " changed the bit count");
		helper.assertValueEqual(access.getBitAt(x, y, z).getState(), Blocks.STONE.defaultBlockState(),
				operation + " moved the bit to the wrong position");
	}

	private static int countNonAir(IBitAccess access)
	{
		int count = 0;
		for (int x = 0; x < 16; x++)
			for (int y = 0; y < 16; y++)
				for (int z = 0; z < 16; z++)
					if (!access.getBitAt(x, y, z).isAir())
						count++;
		return count;
	}

	private static void assertStorage(GameTestHelper helper, ChiseledArmorSlotsStorage storage, String codec)
	{
		for (int slot = 0; slot < ChiseledArmorSlotsHandler.COUNT_SLOTS_TOTAL; slot++)
			helper.assertFalse(storage.getItem(slot).isEmpty(), codec + " lost vanity slot " + slot);
	}

	private static void assertSymmetricalShape(GameTestHelper helper, SymmetricalShape shape,
			int direction, String name)
	{
		shape.init(0.5F, 0.5F, 0.5F, 0.45F, direction, false, 0.125F, false);
		assertShape(helper, shape, name + " direction " + direction);
	}

	private static void assertAsymmetricalShape(GameTestHelper helper, AsymmetricalShape shape,
			int direction, String name)
	{
		shape.init(0.5F, 0.5F, 0.5F, 0.45F, 0.45F, 0.45F,
				direction, false, 0.125F, false);
		assertShape(helper, shape, name + " direction " + direction);
	}

	private static void assertShape(GameTestHelper helper, Shape shape, String name)
	{
		int inside = 0;
		for (int x = 0; x < 16; x++)
			for (int y = 0; y < 16; y++)
				for (int z = 0; z < 16; z++)
					if (shape.isPointInsideShape(BlockPos.ZERO, x, y, z))
						inside++;
		helper.assertTrue(inside > 0, name + " contained no bits");
		helper.assertTrue(inside < 4096, name + " escaped its bounds");
	}

	private record RecipeCase(String id, Item input, Item output, int bitCost) {}
}
