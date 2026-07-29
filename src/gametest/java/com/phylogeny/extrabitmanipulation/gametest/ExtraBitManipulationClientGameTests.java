package com.phylogeny.extrabitmanipulation.gametest;

import com.mojang.blaze3d.platform.InputConstants;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.api.jei.InfoRecipeBase;
import com.phylogeny.extrabitmanipulation.api.jei.JeiInfoMetadata;
import com.phylogeny.extrabitmanipulation.api.jei.JustEnoughItemsPlugin;
import com.phylogeny.extrabitmanipulation.api.jei.armor.ChiseledArmorInfoRecipe;
import com.phylogeny.extrabitmanipulation.api.jei.model.ModelInfoRecipe;
import com.phylogeny.extrabitmanipulation.api.jei.shape.ShapeInfoRecipe;
import com.phylogeny.extrabitmanipulation.armor.ArmorItem;
import com.phylogeny.extrabitmanipulation.armor.DataChiseledArmorPiece;
import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.client.CreativeTabExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.client.BitThrowInputSelfCheck;
import com.phylogeny.extrabitmanipulation.client.ClientPreviewGeometrySelfCheck;
import com.phylogeny.extrabitmanipulation.client.ParticleSplashBit;
import com.phylogeny.extrabitmanipulation.client.config.GuiConfigExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.client.gui.GuiBitMapping;
import com.phylogeny.extrabitmanipulation.client.gui.GuiBitToolSettingsMenu;
import com.phylogeny.extrabitmanipulation.client.gui.BitMappingViewStateSelfCheck;
import com.phylogeny.extrabitmanipulation.client.gui.BitToolSettingsMenuSelfCheck;
import com.phylogeny.extrabitmanipulation.client.gui.armor.GuiButtonArmorSlots;
import com.phylogeny.extrabitmanipulation.client.gui.armor.GuiChiseledArmor;
import com.phylogeny.extrabitmanipulation.client.gui.armor.GuiInventoryArmorSlots;
import com.phylogeny.extrabitmanipulation.client.render.ChiseledArmorRenderStateAccess;
import com.phylogeny.extrabitmanipulation.client.render.RenderEntityBit;
import com.phylogeny.extrabitmanipulation.client.render.RenderState;
import com.phylogeny.extrabitmanipulation.config.ConfigHandlerExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.EntitiesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.MenusExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.init.ParticlesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorMovingPart;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.item.ItemModelingTool;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmorSelfCheck;
import com.phylogeny.extrabitmanipulation.mixin.client.AbstractContainerScreenAccessor;
import com.phylogeny.extrabitmanipulation.packet.PacketBitParticles;
import com.phylogeny.extrabitmanipulation.packet.PacketSyncArmorSlot;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import mod.chiselsandbits.api.ItemType;
import mod.chiselsandbits.api.ModKeyBinding;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.MixinEnvironment;

/** End-to-end client coverage. Run with {@code xvfb-run -a ./gradlew runClientGameTest}. */
public final class ExtraBitManipulationClientGameTests implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext singleplayer = context.worldBuilder()
                .setUseConsistentSettings(true)
                .adjustSettings(settings -> {
                    settings.setGameMode(WorldCreationUiState.SelectedGameMode.CREATIVE);
                    settings.setGenerateStructures(false);
                    settings.setWorldType(settings.getNormalPresetList().stream()
                            .filter(type -> type.preset().is(WorldPresets.FLAT))
                            .findFirst()
                            .orElseThrow(() -> new AssertionError("flat world preset was not available")));
                })
                .create()) {
            MixinEnvironment.getCurrentEnvironment().audit();
            singleplayer.getClientLevel().waitForChunksDownload();
            singleplayer.getClientLevel().waitForChunksRender();
            verifyClientBootstrap(context);

            ArmorButtonPosition originalPosition = context.computeOnClient(client -> new ArmorButtonPosition(
                    ConfigHandlerExtraBitManipulation.chiseledArmorConfigFile.armorButtonX.get(),
                    ConfigHandlerExtraBitManipulation.chiseledArmorConfigFile.armorButtonY.get()));
            try {
                verifyConfig(context, originalPosition);
                verifyModeMenuAndMouseInput(context, singleplayer);
                verifyArmorAttachmentPacketsAndRenderState(context, singleplayer);
                verifyArmorInventoryAndJeiScreens(context, singleplayer);
                verifyArmorEditorKey(context);
                verifyThrownBitInputAndRenderer(context, singleplayer);
                verifyParticleProviderAndPacket(context, singleplayer);
            } finally {
                context.runOnClient(client -> ConfigHandlerExtraBitManipulation.setArmorButtonPosition(
                        originalPosition.x(), originalPosition.y()));
                context.setScreen(() -> null);
            }
        }
    }

    private static void verifyClientBootstrap(ClientGameTestContext context) {
        context.runOnClient(client -> {
            BitThrowInputSelfCheck.main(new String[0]);
            ClientPreviewGeometrySelfCheck.main(new String[0]);
            BitMappingViewStateSelfCheck.main(new String[0]);
            BitToolSettingsMenuSelfCheck.main(new String[0]);
            ItemChiseledArmorSelfCheck.main(new String[0]);

            check(ChiselsAndBitsAPIAccess.apiInstance != null, "C&B API was not initialized");
            for (KeyBindingsExtraBitManipulation binding : KeyBindingsExtraBitManipulation.values()) {
                check(binding.getKeyBinding() != null, "missing key binding " + binding);
            }

            check(BuiltInRegistries.ENTITY_TYPE.getKey(EntitiesExtraBitManipulation.entityBit)
                            .equals(ExtraBitManipulation.id("entity_bit")),
                    "bit entity type was not registered");
            check(BuiltInRegistries.PARTICLE_TYPE.getKey(ParticlesExtraBitManipulation.BIT_SPLASH)
                            .equals(ExtraBitManipulation.id("bit_splash")),
                    "bit splash particle type was not registered");
            check(BuiltInRegistries.MENU.getKey(MenusExtraBitManipulation.BIT_MAPPING)
                            .equals(ExtraBitManipulation.id("bit_mapping")),
                    "bit mapping menu was not registered");
            check(CreativeTabExtraBitManipulation.CREATIVE_TAB != null
                            && CreativeTabExtraBitManipulation.CREATIVE_TAB.getIconItem()
                                    .is(ItemsExtraBitManipulation.sculptingLoop),
                    "creative tab icon was not initialized");

            List<Item> creativeItems = ItemsExtraBitManipulation.creativeTabItems();
            check(creativeItems.size() == 22, "creative tab must expose all 22 EBM items");
            for (Item item : creativeItems) {
                Identifier itemId = BuiltInRegistries.ITEM.getKey(item);
                check(itemId != null && itemId.getNamespace().equals("extrabitmanipulation"),
                        "unregistered creative item " + item);
                assertResource(client, Identifier.fromNamespaceAndPath(
                        itemId.getNamespace(), "items/" + itemId.getPath() + ".json"));
                TrackingItemStackRenderState state = RenderState.getItemModelWithOverrides(new ItemStack(item));
                check(!state.isEmpty(), "empty client item model for " + itemId);
                assertFiniteBounds(state.getModelBoundingBox(), "item model " + itemId);
            }

            Identifier[] movingPartModels = ArmorMovingPart.initAndGetIconModelLocations();
            check(movingPartModels.length == 30, "moving-part model registry must contain 30 entries");
            for (Identifier model : movingPartModels) {
                assertResource(client, Identifier.fromNamespaceAndPath(
                        model.getNamespace(), "models/" + model.getPath() + ".json"));
            }
            for (String path : List.of(
                    "particles/bit_splash.json",
                    "sounds.json",
                    "sounds/box_check.ogg",
                    "textures/guis/chiseled_armor.png",
                    "textures/guis/inventory_chiseled_armor_slots.png",
                    "textures/guis/modeling_tool.png",
                    "textures/overlays/arrow_cyclical.png",
                    "textures/jei/images/chiseled_armor_gui.png")) {
                assertResource(client, ExtraBitManipulation.id(path));
            }

            check(ConfigHandlerExtraBitManipulation.configFileClient != null
                            && ConfigHandlerExtraBitManipulation.configFileCommon != null
                            && ConfigHandlerExtraBitManipulation.configFileServer != null
                            && ConfigHandlerExtraBitManipulation.modelingMapConfigFile != null
                            && ConfigHandlerExtraBitManipulation.sculptingConfigFile != null
                            && ConfigHandlerExtraBitManipulation.chiseledArmorConfigFile != null,
                    "Fzzy config files were not registered");
            verifyJeiMetadata();
        });
    }

    private static void verifyJeiMetadata() {
        check(new JustEnoughItemsPlugin().getPluginUid().equals(ExtraBitManipulation.id("jei")),
                "JEI plugin id changed");
        check(JeiInfoMetadata.SHAPE.pages().size() == 5, "JEI shape pages changed");
        check(JeiInfoMetadata.MODEL.pages().size() == 2, "JEI model pages changed");
        check(JeiInfoMetadata.CHISELED_ARMOR.pages().size() == 5, "JEI armor pages changed");

        List<InfoRecipeBase> recipes = new ArrayList<>();
        recipes.addAll(ShapeInfoRecipe.create(List.of(
                new ItemStack(ItemsExtraBitManipulation.sculptingLoop),
                new ItemStack(ItemsExtraBitManipulation.sculptingSquare),
                new ItemStack(ItemsExtraBitManipulation.sculptingSpadeCurved),
                new ItemStack(ItemsExtraBitManipulation.sculptingSpadeSquared))));
        recipes.addAll(ModelInfoRecipe.create(List.of(new ItemStack(ItemsExtraBitManipulation.modelingTool))));
        recipes.addAll(ChiseledArmorInfoRecipe.create(List.of(
                new ItemStack(ItemsExtraBitManipulation.chiseledHelmetDiamond),
                new ItemStack(ItemsExtraBitManipulation.chiseledChestplateDiamond),
                new ItemStack(ItemsExtraBitManipulation.chiseledLeggingsDiamond),
                new ItemStack(ItemsExtraBitManipulation.chiseledBootsDiamond))));
        check(recipes.size() == 12, "JEI must register all 5/2/5 information pages");
        Set<Identifier> ids = new HashSet<>();
        for (InfoRecipeBase recipe : recipes) {
            check(ids.add(recipe.identifier()), "duplicate JEI recipe id " + recipe.identifier());
        }
    }

    private static void verifyConfig(ClientGameTestContext context, ArmorButtonPosition original) {
        context.runOnClient(client -> {
            check(Configs.modelAreaMode != null && Configs.sculptMode != null && Configs.armorMode != null,
                    "runtime configs were not applied after tags loaded");
            ConfigHandlerExtraBitManipulation.setArmorButtonPosition(original.x() + 7, original.y() + 5);
            check(ConfigHandlerExtraBitManipulation.chiseledArmorConfigFile.armorButtonX.get() == original.x() + 7
                            && ConfigHandlerExtraBitManipulation.chiseledArmorConfigFile.armorButtonY.get() == original.y() + 5,
                    "armor button config did not persist");
            check(Configs.armorButtonX.getValue() == original.x() + 7
                            && Configs.armorButtonY.getValue() == original.y() + 5,
                    "armor button config did not reload into runtime state");
            GuiConfigExtraBitManipulation.open();
        });
        context.waitFor(client -> client.gui.screen() != null);
        context.takeScreenshot("extrabitmanipulation_config");
        context.setScreen(() -> null);
        context.waitFor(client -> client.gui.screen() == null);
    }

    private static void verifyModeMenuAndMouseInput(
            ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        singleplayer.getServer().runCommand(
                "item replace entity @a[limit=1] hotbar.0 with extrabitmanipulation:bit_wrench");
        context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
        context.waitFor(client -> client.player.getMainHandItem().is(ItemsExtraBitManipulation.bitWrench));

        BoundKey modeMenu = context.computeOnClient(client -> {
            KeyMapping mapping = ChiselsAndBitsAPIAccess.apiInstance.getKeyBinding(ModKeyBinding.MODE_MENU);
            InputConstants.Key previous = InputConstants.getKey(mapping.saveString());
            mapping.setKey(InputConstants.Type.KEYSYM.getOrCreate(InputConstants.KEY_V));
            KeyMapping.resetMapping();
            return new BoundKey(mapping, previous);
        });
        int originalModelAreaMode = context.computeOnClient(client -> Configs.modelAreaMode.getValue());
        int originalSculptMode = context.computeOnClient(client -> Configs.sculptMode.getValue());
        try {
            context.getInput().holdKey(modeMenu.mapping());
            context.waitForScreen(GuiBitToolSettingsMenu.class);
            context.clickScreenButton("Mirror");
            context.waitFor(client -> ItemStackHelper.getNBTOrNew(client.player.getMainHandItem())
                    .getIntOr(NBTKeys.WRENCH_MODE, 0) == 1);
            waitForServer(context, singleplayer, server -> ItemStackHelper.getNBTOrNew(
                            server.getPlayerList().getPlayers().getFirst().getMainHandItem())
                    .getIntOr(NBTKeys.WRENCH_MODE, 0) == 1, "wrench mode packet did not reach the server");
            context.takeScreenshot("extrabitmanipulation_tool_settings");
            context.getInput().releaseKey(modeMenu.mapping());
            context.waitFor(client -> client.gui.screen() == null);

            context.getInput().holdShift();
            context.getInput().scroll(-1.0D);
            context.getInput().releaseShift();
            context.waitFor(client -> ItemStackHelper.getNBTOrNew(client.player.getMainHandItem())
                    .getIntOr(NBTKeys.WRENCH_MODE, 0) == 2);
            waitForServer(context, singleplayer, server -> ItemStackHelper.getNBTOrNew(
                            server.getPlayerList().getPlayers().getFirst().getMainHandItem())
                    .getIntOr(NBTKeys.WRENCH_MODE, 0) == 2, "modifier-scroll wrench input did not synchronize");

            singleplayer.getServer().runCommand(
                    "item replace entity @a[limit=1] hotbar.0 with extrabitmanipulation:modeling_tool");
            context.waitFor(client -> client.player.getMainHandItem().is(ItemsExtraBitManipulation.modelingTool));
            int modelAreaMode = (originalModelAreaMode + 1) % ItemModelingTool.AREA_MODE_TITLES.length;
            context.getInput().holdKey(modeMenu.mapping());
            context.waitForScreen(GuiBitToolSettingsMenu.class);
            context.clickScreenButton(ItemModelingTool.AREA_MODE_TITLES[modelAreaMode]);
            context.waitFor(client -> Configs.modelAreaMode.getValue() == modelAreaMode);
            context.takeScreenshot("extrabitmanipulation_modeling_tool_settings");
            context.getInput().releaseKey(modeMenu.mapping());
            context.waitFor(client -> client.gui.screen() == null);

            singleplayer.getServer().runCommand(
                    "item replace entity @a[limit=1] hotbar.0 with extrabitmanipulation:sculpting_loop");
            context.waitFor(client -> client.player.getMainHandItem().is(ItemsExtraBitManipulation.sculptingLoop));
            int sculptMode = (originalSculptMode + 1) % ItemSculptingTool.MODE_TITLES.length;
            context.getInput().holdKey(modeMenu.mapping());
            context.waitForScreen(GuiBitToolSettingsMenu.class);
            context.clickScreenButton(ItemSculptingTool.MODE_TITLES[sculptMode]);
            context.waitFor(client -> Configs.sculptMode.getValue() == sculptMode);
            context.takeScreenshot("extrabitmanipulation_sculpting_tool_settings");
            context.getInput().releaseKey(modeMenu.mapping());
            context.waitFor(client -> client.gui.screen() == null);

            singleplayer.getServer().runOnServer(server -> {
                ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
                ItemStack modelingTool = new ItemStack(ItemsExtraBitManipulation.modelingTool);
                var nbt = ItemStackHelper.initNBT(modelingTool);
                nbt.putIntArray(NBTKeys.SAVED_STATES, new int[0]);
                ItemStackHelper.setNBT(modelingTool, nbt);
                player.getInventory().setItem(0, modelingTool);
                player.getInventory().setSelectedSlot(0);
                player.containerMenu.broadcastChanges();
            });
            context.waitFor(client -> client.player.getMainHandItem().is(ItemsExtraBitManipulation.modelingTool)
                    && ItemStackHelper.hasKey(client.player.getMainHandItem(), NBTKeys.SAVED_STATES));
            context.getInput().pressKey(InputConstants.KEY_R);
            context.waitForScreen(GuiBitMapping.class);
            context.runOnClient(client -> {
                GuiBitMapping screen = (GuiBitMapping) client.gui.screen();
                findButton(screen, "[M]");
                findButton(screen, "S");
                findButton(screen, "B");
                findButton(screen, "R");
            });
            context.clickScreenButton("S");
            context.takeScreenshot("extrabitmanipulation_bit_mapping");
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitFor(client -> client.gui.screen() == null);
        } finally {
            context.runOnClient(client -> {
                if (Configs.modelAreaMode.getValue() != originalModelAreaMode) {
                    ConfigHandlerExtraBitManipulation.setIntSetting(Configs.modelAreaMode, originalModelAreaMode);
                }
                if (Configs.sculptMode.getValue() != originalSculptMode) {
                    ConfigHandlerExtraBitManipulation.setIntSetting(Configs.sculptMode, originalSculptMode);
                }
                modeMenu.mapping().setKey(modeMenu.previous());
                KeyMapping.resetMapping();
            });
        }
    }

    private static void verifyArmorAttachmentPacketsAndRenderState(
            ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        ItemStack diamondHelmet = filledHelmet(ItemsExtraBitManipulation.chiseledHelmetDiamond, Items.DIAMOND);
        ItemStack ironHelmet = filledHelmet(ItemsExtraBitManipulation.chiseledHelmetIron, Items.IRON_INGOT);
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            player.setItemSlot(EquipmentSlot.HEAD, diamondHelmet.copy());
            ChiseledArmorSlotsHandler.get(player).setItem(0, diamondHelmet.copy());
        });
        context.waitFor(client -> client.player.getItemBySlot(EquipmentSlot.HEAD)
                        .is(ItemsExtraBitManipulation.chiseledHelmetDiamond)
                && ChiseledArmorSlotsHandler.get(client.player).getItem(0)
                        .is(ItemsExtraBitManipulation.chiseledHelmetDiamond));

        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            PacketRegistration.sendToPlayer(new PacketSyncArmorSlot(player.getUUID(), ironHelmet, 0), player);
        });
        context.waitFor(client -> ChiseledArmorSlotsHandler.get(client.player).getItem(0)
                .is(ItemsExtraBitManipulation.chiseledHelmetIron));
        context.runOnClient(client -> {
            var renderState = client.getEntityRenderDispatcher().extractEntity(client.player, 0.0F);
            check(renderState instanceof ChiseledArmorRenderStateAccess,
                    "living render-state mixin was not applied");
            ChiseledArmorRenderStateAccess armorState = (ChiseledArmorRenderStateAccess) renderState;
            check(armorState.extrabitmanipulation$getArmorOwner() == client.player,
                    "armor render state lost its owner");
            check(!armorState.extrabitmanipulation$getVanityArmor().isEmpty()
                            && armorState.extrabitmanipulation$getVanityArmor().getFirst()
                                    .is(ItemsExtraBitManipulation.chiseledHelmetIron),
                    "vanity armor was not captured for rendering");
        });

        singleplayer.getServer().runOnServer(server -> ChiseledArmorSlotsHandler
                .get(server.getPlayerList().getPlayers().getFirst()).setItem(0, ironHelmet.copy()));
    }

    private static void verifyArmorInventoryAndJeiScreens(
            ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        singleplayer.getServer().runCommand("gamemode survival @a");
        context.waitFor(client -> !client.player.isCreative());
        context.getInput().pressKey(options -> options.keyInventory);
        context.waitForScreen(InventoryScreen.class);
        context.runOnClient(client -> {
            InventoryScreen screen = (InventoryScreen) client.gui.screen();
            GuiButtonArmorSlots button = findArmorButton(screen);
            int left = ((AbstractContainerScreenAccessor) screen).extrabitmanipulation$getLeftPos();
            int top = ((AbstractContainerScreenAccessor) screen).extrabitmanipulation$getTopPos();
            check(button.getX() == left + Configs.armorButtonX.getValue()
                            && button.getY() == top + Configs.armorButtonY.getValue(),
                    "armor inventory button ignored its persisted position");
        });
        context.runOnClient(client -> findArmorButton((InventoryScreen) client.gui.screen())
                .onPress(new KeyEvent(InputConstants.KEY_RETURN, 0, 0)));
        context.waitForScreen(GuiInventoryArmorSlots.class);
        context.clickScreenButton("?");
        context.waitFor(client -> ((GuiInventoryArmorSlots) client.gui.screen()).isInHelpMode());
        context.takeScreenshot("extrabitmanipulation_armor_slots_help");

        if (FabricLoader.getInstance().isModLoaded("jei")) {
            context.runOnClient(client -> findButton(
                            (GuiInventoryArmorSlots) client.gui.screen(), "JEI Info")
                    .onPress(new KeyEvent(InputConstants.KEY_RETURN, 0, 0)));
            context.waitFor(client -> client.gui.screen() != null
                    && !(client.gui.screen() instanceof GuiInventoryArmorSlots));
            context.takeScreenshot("extrabitmanipulation_jei_armor_info");
            context.getInput().pressKey(InputConstants.KEY_ESCAPE);
            context.waitForScreen(GuiInventoryArmorSlots.class);
        }

        context.runOnClient(client -> findArmorButton((GuiInventoryArmorSlots) client.gui.screen())
                .onPress(new KeyEvent(InputConstants.KEY_RETURN, 0, 0)));
        context.waitForScreen(InventoryScreen.class);
        context.getInput().pressKey(options -> options.keyInventory);
        context.waitFor(client -> client.gui.screen() == null);
    }

    private static void verifyArmorEditorKey(ClientGameTestContext context) {
        context.getInput().pressKey(KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_GUI.getKeyBinding());
        context.waitForScreen(GuiChiseledArmor.class);
        context.waitTicks(2);
        context.takeScreenshot("extrabitmanipulation_chiseled_armor_editor");
        context.getInput().pressKey(InputConstants.KEY_ESCAPE);
        context.waitFor(client -> client.gui.screen() == null);
    }

    private static void verifyThrownBitInputAndRenderer(
            ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            ItemStack bits;
            try {
                bits = ChiselsAndBitsAPIAccess.apiInstance.getBitItem(Blocks.STONE.defaultBlockState())
                        .copyWithCount(4);
            } catch (Exception error) {
                throw new AssertionError("failed to create a stone bit stack", error);
            }
            player.getInventory().setItem(0, bits);
            player.getInventory().setSelectedSlot(0);
            player.containerMenu.broadcastChanges();
        });
        context.runOnClient(client -> client.player.getInventory().setSelectedSlot(0));
        context.waitFor(client -> ChiselsAndBitsAPIAccess.apiInstance
                .getItemType(client.player.getMainHandItem()) == ItemType.CHISELED_BIT);
        context.getInput().lookAt(0.0F, -45.0F);
        context.getInput().holdKey(InputConstants.KEY_R);
        context.waitTicks(2);
        context.getInput().releaseKey(InputConstants.KEY_R);
        waitForServer(context, singleplayer, server -> server.overworld()
                        .getEntities(EntitiesExtraBitManipulation.entityBit, entity -> true).size() >= 1,
                "throw-bit key did not create a server projectile");
        context.waitFor(client -> !client.level.getEntities(
                        EntitiesExtraBitManipulation.entityBit,
                        client.player.getBoundingBox().inflate(128.0D),
                        entity -> true)
                .isEmpty());
        context.runOnClient(client -> {
            EntityBit bit = client.level.getEntities(
                            EntitiesExtraBitManipulation.entityBit,
                            client.player.getBoundingBox().inflate(128.0D),
                            entity -> true)
                    .stream().findFirst().orElseThrow();
            check(client.getEntityRenderDispatcher().getRenderer(bit) instanceof RenderEntityBit,
                    "bit projectile renderer was not registered");
        });
        context.takeScreenshot("extrabitmanipulation_thrown_bit");
    }

    private static void verifyParticleProviderAndPacket(
            ClientGameTestContext context, TestSingleplayerContext singleplayer) {
        context.runOnClient(client -> client.particleEngine.clearParticles());
        BlockPos origin = context.computeOnClient(client -> client.player.blockPosition());
        singleplayer.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            PacketRegistration.sendToPlayer(
                    new PacketBitParticles(1, player.position().add(0.0D, 1.0D, 0.0D), origin), player);
        });
        context.waitFor(client -> particleTotal(client.particleEngine.countParticles()) >= 8);
        context.runOnClient(client -> {
            Particle particle = client.particleEngine.createParticle(
                    ParticlesExtraBitManipulation.BIT_SPLASH,
                    client.player.getX(), client.player.getY() + 1.0D, client.player.getZ(),
                    0.1D, 0.2D, 0.1D);
            check(particle instanceof ParticleSplashBit, "custom particle provider returned the wrong type");
            particle.setLifetime(0);
            particle.tick();
            check(!particle.isAlive(), "bit splash particle ignored its lifetime");
        });
    }

    private static GuiButtonArmorSlots findArmorButton(AbstractContainerScreen<?> screen) {
        for (AbstractWidget widget : Screens.getWidgets(screen)) {
            if (widget instanceof GuiButtonArmorSlots button) {
                return button;
            }
        }
        throw new AssertionError("armor slots button was not injected into survival inventory");
    }

    private static Button findButton(AbstractContainerScreen<?> screen, String message) {
        for (AbstractWidget widget : Screens.getWidgets(screen)) {
            if (widget instanceof Button button && button.getMessage().getString().equals(message)) {
                return button;
            }
        }
        throw new AssertionError("missing screen button " + message);
    }

    private static ItemStack filledHelmet(Item armorItem, Item renderedItem) {
        ItemStack stack = new ItemStack(armorItem);
        DataChiseledArmorPiece piece = new DataChiseledArmorPiece(ArmorType.HELMET);
        piece.addItemToPart(0, new ArmorItem(new ItemStack(renderedItem)));
        var root = new net.minecraft.nbt.CompoundTag();
        piece.saveToNBT(root);
        ItemStackHelper.setNBT(stack, root);
        return stack;
    }

    private static void assertResource(net.minecraft.client.Minecraft client, Identifier id) {
        check(client.getResourceManager().getResource(id).isPresent(), "missing client resource " + id);
    }

    private static void assertFiniteBounds(AABB bounds, String description) {
        check(bounds != null
                        && Double.isFinite(bounds.minX) && Double.isFinite(bounds.minY) && Double.isFinite(bounds.minZ)
                        && Double.isFinite(bounds.maxX) && Double.isFinite(bounds.maxY) && Double.isFinite(bounds.maxZ),
                description + " has non-finite bounds");
    }

    private static int particleTotal(String counts) {
        int marker = counts.lastIndexOf('T');
        return marker < 0 ? -1 : Integer.parseInt(counts.substring(marker + 1).trim());
    }

    private static void waitForServer(
            ClientGameTestContext context,
            TestSingleplayerContext singleplayer,
            java.util.function.Predicate<net.minecraft.server.MinecraftServer> predicate,
            String failure) {
        for (int tick = 0; tick < ClientGameTestContext.DEFAULT_TIMEOUT; tick++) {
            if (singleplayer.getServer().computeOnServer(predicate::test)) {
                return;
            }
            context.waitTick();
        }
        throw new AssertionError(failure);
    }

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
    }

    private record ArmorButtonPosition(int x, int y) {}

    private record BoundKey(KeyMapping mapping, InputConstants.Key previous) {}
}
