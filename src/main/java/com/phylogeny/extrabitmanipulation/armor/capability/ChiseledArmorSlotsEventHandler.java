package com.phylogeny.extrabitmanipulation.armor.capability;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.RequiredArgumentBuilder;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import com.phylogeny.extrabitmanipulation.client.gui.armor.GuiButtonArmorSlots;
import com.phylogeny.extrabitmanipulation.client.gui.armor.GuiInventoryArmorSlots;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.reference.ChiselsAndBitsReferences;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import java.util.LinkedHashMap;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.commands.CommandBuildContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.item.ItemArgument;
import net.minecraft.commands.arguments.selector.EntitySelector;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.Permissions;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.gamerules.GameRules;
import org.lwjgl.glfw.GLFW;

public final class ChiseledArmorSlotsEventHandler {
    private static final Map<String, Integer> COMMAND_VANITY_SLOTS = createCommandSlots();
    private static final SimpleCommandExceptionType ERROR_PLAYER = new SimpleCommandExceptionType(
            Component.translatable("command." + Reference.MOD_ID + ".vanity.failure.player"));
    private static final SimpleCommandExceptionType ERROR_INVALID_ARMOR = new SimpleCommandExceptionType(
            Component.translatable("command." + Reference.MOD_ID + ".vanity.failure.nbt"));

    private ChiseledArmorSlotsEventHandler() {}

    public static void register() {
        ChiseledArmorSlotsStorage.TYPE.identifier();
        ChiseledArmorSlotsHandler.registerTransferApi();
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (entity instanceof ServerPlayer player
                    && !player.level().getGameRules().get(GameRules.KEEP_INVENTORY)) {
                dropArmorOnDeath(player);
            }
        });
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> registerVanityCommands(dispatcher, registryAccess));
    }

    private static Map<String, Integer> createCommandSlots() {
        Map<String, Integer> slots = new LinkedHashMap<>();
        EquipmentSlot[] armorTypes = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET
        };
        for (int slot = 0; slot < ChiseledArmorSlotsHandler.COUNT_SLOTS_TOTAL; slot++) {
            slots.put(
                    "slot.vanity.set" + slot / ChiseledArmorSlotsHandler.COUNT_TYPES + "."
                            + armorTypes[slot % ChiseledArmorSlotsHandler.COUNT_TYPES].getSerializedName(),
                    slot);
        }
        return Map.copyOf(slots);
    }

    private static void dropArmorOnDeath(ServerPlayer player) {
        IChiseledArmorSlotsHandler armorSlots = ChiseledArmorSlotsHandler.get(player);
        for (int slot = 0; slot < armorSlots.getContainerSize(); slot++) {
            ItemStack stack = armorSlots.getItem(slot);
            if (!stack.isEmpty()) {
                player.drop(stack.copy(), true, false);
            }
        }
        armorSlots.clearContent();
    }

    private static void registerVanityCommands(
            com.mojang.brigadier.CommandDispatcher<CommandSourceStack> dispatcher,
            CommandBuildContext registryAccess) {
        RequiredArgumentBuilder<CommandSourceStack, EntitySelector> target =
                Commands.argument("target", EntityArgument.entity());
        COMMAND_VANITY_SLOTS.forEach((name, slot) -> target.then(Commands.literal(name)
                .then(Commands.literal("with")
                        .then(Commands.argument("item", ItemArgument.item(registryAccess))
                                .executes(context -> replaceVanityItem(context, slot, 1))
                                .then(Commands.argument("count", IntegerArgumentType.integer(1, 1))
                                        .executes(context -> replaceVanityItem(
                                                context,
                                                slot,
                                                IntegerArgumentType.getInteger(context, "count"))))))));

        dispatcher.register(Commands.literal("item")
                .requires(source -> source.permissions().hasPermission(Permissions.COMMANDS_GAMEMASTER))
                .then(Commands.literal("replace").then(Commands.literal("entity").then(target))));
    }

    private static int replaceVanityItem(CommandContext<CommandSourceStack> context, int slot, int count)
            throws CommandSyntaxException {
        Entity target = EntityArgument.getEntity(context, "target");
        if (!(target instanceof Player player)) {
            throw ERROR_PLAYER.create();
        }

        ItemStack stack = ItemArgument.getItem(context, "item").createItemStack(count);
        IChiseledArmorSlotsHandler armorSlots = ChiseledArmorSlotsHandler.get(player);
        if (!armorSlots.isItemValid(slot, stack)) {
            throw ERROR_INVALID_ARMOR.create();
        }

        armorSlots.setItem(slot, stack);
        context.getSource()
                .sendSuccess(
                        () -> Component.literal("Set " + COMMAND_VANITY_SLOTS.entrySet().stream()
                                .filter(entry -> entry.getValue() == slot)
                                .findFirst()
                                .orElseThrow()
                                .getKey()
                                + " for "
                                + player.getName().getString()),
                        true);
        return 1;
    }

    @Environment(EnvType.CLIENT)
    public static void registerClient() {
        ScreenEvents.AFTER_INIT.register(ChiseledArmorSlotsEventHandler::afterScreenInit);
    }

    @Environment(EnvType.CLIENT)
    private static void afterScreenInit(Minecraft client, Screen screen, int width, int height) {
        if (!(screen instanceof InventoryScreen) && !(screen instanceof GuiInventoryArmorSlots)) {
            return;
        }
        addArmorButton(client, screen);
        ScreenKeyboardEvents.afterKeyPress(screen).register(ChiseledArmorSlotsEventHandler::afterKeyPress);
    }

    @Environment(EnvType.CLIENT)
    private static void addArmorButton(Minecraft client, Screen screen) {
        Player player = client.player;
        if (player == null || player.isCreative() || !(screen instanceof AbstractContainerScreen<?> menuScreen)) {
            return;
        }

        boolean armorSlotsScreen = screen instanceof GuiInventoryArmorSlots;
        boolean add = ChiseledArmorSlotsHandler.get(player).hasArmor();
        ArmorButtonVisibiltyMode mode = Configs.armorButtonVisibiltyMode;
        if (!add) {
            add = armorSlotsScreen || mode == ArmorButtonVisibiltyMode.ALWAYS;
        }
        if (!add && mode != ArmorButtonVisibiltyMode.NEVER) {
            add = inventoryMakesButtonVisible(player, mode);
        }
        if (!add) {
            return;
        }

        GuiButtonArmorSlots button =
                new GuiButtonArmorSlots(menuScreen, armorSlotsScreen ? "Back" : "Chiseled Armor");
        if (screen instanceof GuiInventoryArmorSlots armorScreen) {
            button.setHelpMode(armorScreen.isInHelpMode());
        }
        Screens.getWidgets(screen).add(button);
    }

    @Environment(EnvType.CLIENT)
    private static boolean inventoryMakesButtonVisible(Player player, ArmorButtonVisibiltyMode mode) {
        for (ItemStack stack : player.getInventory()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (mode == ArmorButtonVisibiltyMode.ANY_ITEMS) {
                return true;
            }
            if (mode == ArmorButtonVisibiltyMode.CHISELED_ARMOR_ITEMS
                    && ItemStackHelper.isChiseledArmorStack(stack)) {
                return true;
            }
            if (mode == ArmorButtonVisibiltyMode.CHISELED_ARMOR_ITEMS) {
                continue;
            }
            String namespace = BuiltInRegistries.ITEM.getKey(stack.getItem()).getNamespace();
            if (namespace.equals(Reference.MOD_ID)
                    || mode == ArmorButtonVisibiltyMode.EBM_OR_CNB_ITEMS
                            && namespace.equals(ChiselsAndBitsReferences.MOD_ID)) {
                return true;
            }
        }
        return false;
    }

    @Environment(EnvType.CLIENT)
    private static void afterKeyPress(Screen screen, KeyEvent keyEvent) {
        if (keyEvent.key() != GLFW.GLFW_KEY_R
                || !GuiButtonArmorSlots.shouldMoveButton()
                || Configs.armorButtonX.isAtDefaultValue() && Configs.armorButtonY.isAtDefaultValue()) {
            return;
        }

        for (AbstractWidget widget : Screens.getWidgets(screen)) {
            if (widget instanceof GuiButtonArmorSlots button) {
                BitToolSettingsHelper.setArmorButtonPosition(
                        Configs.armorButtonX.getDefaultValue(), Configs.armorButtonY.getDefaultValue());
                button.setPosition();
                return;
            }
        }
    }

    public enum ArmorButtonVisibiltyMode {
        CHISELED_ARMOR_ITEMS,
        EBM_ITEMS,
        EBM_OR_CNB_ITEMS,
        ANY_ITEMS,
        ALWAYS,
        NEVER
    }
}
