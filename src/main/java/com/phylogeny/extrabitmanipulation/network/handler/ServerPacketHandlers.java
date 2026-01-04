package com.phylogeny.extrabitmanipulation.network.handler;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemBitWrench;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.network.payload.CycleBitWrenchModePayload;
import com.phylogeny.extrabitmanipulation.network.payload.BitToolPayloads;
import com.phylogeny.extrabitmanipulation.network.payload.SettingPayloads;
import com.phylogeny.extrabitmanipulation.network.payload.ArmorPayloads;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;

import mod.chiselsandbits.api.IBitBrush;
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import net.fabricmc.fabric.api.networking.v1.PacketSender;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;

/**
 * 서버 측 패킷 핸들러 모음 - Mojang Official Mappings
 * Fabric Networking API v1 (0.97.x+) handler signatures
 */
public class ServerPacketHandlers {

    /**
     * Bit Wrench 모드 순환 패킷 처리
     */
    public static void handleCycleBitWrenchMode(
            CycleBitWrenchModePayload payload,
            ServerPlayer player,
            PacketSender responseSender) {

        // 메인 스레드에서 실행
        player.server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (ItemStackHelper.isBitWrenchStack(stack)) {
                ((ItemBitWrench) stack.getItem()).cycleModes(stack, payload.forward());
            }
        });
    }

    /**
     * Bit Wrench 모드 변경 처리
     */
    public static void handleSetWrenchMode(
            BitToolPayloads.SetWrenchModePayload payload,
            ServerPlayer player,
            PacketSender responseSender) {

        player.server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (ItemStackHelper.isBitWrenchStack(stack)) {
                ((ItemBitWrench) stack.getItem()).initialize(stack);
                ItemStackHelper.getNBT(stack).putInt(com.phylogeny.extrabitmanipulation.reference.NBTKeys.WRENCH_MODE,
                        payload.forward() ? 1 : 0);
                player.inventoryMenu.broadcastChanges();
            }
        });
    }

    /**
     * Bit Stack 설정 처리 (Sculpting Tool 등)
     * Sets the bit type for sculpting tools based on the provided ItemStack
     */
    public static void handleSetBitStack(
            BitToolPayloads.SetBitStackPayloadAdapter payload,
            ServerPlayer player,
            PacketSender responseSender) {

        player.server.execute(() -> {
            try {
                ItemStack heldStack = player.getMainHandItem();
                if (!(heldStack.getItem() instanceof ItemSculptingTool)) {
                    return;
                }

                IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
                if (api == null) {
                    return;
                }

                ItemStack bitStack = payload.bitStack();
                CompoundTag nbt = ItemStackHelper.getNBTOrNew(heldStack);

                if (payload.isWire()) {
                    // Wire bit setting
                    if (bitStack.isEmpty()) {
                        nbt.remove(NBTKeys.SET_BIT_WIRE);
                    } else {
                        IBitBrush brush = api.createBrush(bitStack);
                        if (brush != null) {
                            nbt.putInt(NBTKeys.SET_BIT_WIRE, brush.getStateID());
                        }
                    }
                } else {
                    // Regular bit setting
                    if (bitStack.isEmpty()) {
                        nbt.remove(NBTKeys.SET_BIT);
                    } else {
                        IBitBrush brush = api.createBrush(bitStack);
                        if (brush != null) {
                            nbt.putInt(NBTKeys.SET_BIT, brush.getStateID());
                        }
                    }
                }

                heldStack.setTag(nbt);
                player.inventoryMenu.broadcastChanges();
            } catch (Exception e) {
                // InvalidBitItem or other API exceptions
            }
        });
    }

    // ==================== SettingPayloads Handlers ====================

    public static void handleSetDirection(SettingPayloads.SetDirectionPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setDirection(player,
                player.getMainHandItem(), payload.direction().get3DDataValue()));
    }

    public static void handleSetEndsOpen(SettingPayloads.SetEndsOpenPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setEndsOpen(player,
                player.getMainHandItem(), payload.endsOpen()));
    }

    public static void handleSetHollowShape(SettingPayloads.SetHollowShapePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setHollowShape(player,
                player.getMainHandItem(), payload.hollowShape()));
    }

    public static void handleSetSemiDiameter(SettingPayloads.SetSemiDiameterPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setSemiDiameter(player,
                player.getMainHandItem(), payload.semiDiameter()));
    }

    public static void handleSetShapeType(SettingPayloads.SetShapeTypePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setShapeType(player,
                player.getMainHandItem(), payload.shapeType()));
    }

    public static void handleSetWallThickness(SettingPayloads.SetWallThicknessPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setWallThickness(player,
                player.getMainHandItem(), payload.wallThickness()));
    }

    public static void handleSetSculptMode(SettingPayloads.SetSculptModePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setSculptMode(player,
                player.getMainHandItem(), payload.mode()));
    }

    public static void handleSetModelAreaMode(SettingPayloads.SetModelAreaModePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setModelAreaMode(player,
                player.getMainHandItem(), payload.mode()));
    }

    public static void handleSetModelSnapMode(SettingPayloads.SetModelSnapModePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setModelSnapMode(player,
                player.getMainHandItem(), payload.mode()));
    }

    public static void handleSetModelGuiOpen(SettingPayloads.SetModelGuiOpenPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setModelGuiOpen(player,
                player.getMainHandItem(), payload.open()));
    }

    public static void handleSetBitGridTargeted(SettingPayloads.SetBitGridTargetedPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setBitGridTargeted(player,
                player.getMainHandItem(), payload.targeted()));
    }

    public static void handleSetOffsetShape(SettingPayloads.SetOffsetShapePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper.setShapeOffset(player,
                player.getMainHandItem(), payload.offset()));
    }

    public static void handleOverwriteStackBitMappings(SettingPayloads.OverwriteStackBitMappingsPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (stack.isEmpty()) {
                return;
            }
            // Apply the bit mappings to the server-side item
            com.phylogeny.extrabitmanipulation.helper.BitIOHelper.writeStateToBitMapToNBT(
                    stack, payload.key(), payload.bitMap(), payload.saveStatesById());
            player.inventoryMenu.broadcastChanges();
        });
    }

    // ==================== ActionPayloads Handlers ====================

    public static void handleThrowBit(
            com.phylogeny.extrabitmanipulation.network.payload.ActionPayloads.ThrowBitPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> {
            // Get the bit item from main hand if it's a bit
            IChiselAndBitsAPI api = ChiselsAndBitsAPIAccess.apiInstance;
            if (api == null) {
                return;
            }

            ItemStack heldStack = player.getMainHandItem();
            if (heldStack.isEmpty()) {
                return;
            }

            try {
                // Check if held item is a bit
                IBitBrush brush = api.createBrush(heldStack);
                if (brush == null || brush.isAir()) {
                    return;
                }

                // Create and spawn the EntityBit
                EntityBit entityBit = new EntityBit(EntityBit.TYPE, player.level(), player, heldStack.copy());
                entityBit.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
                player.level().addFreshEntity(entityBit);

                // Consume one bit from the stack
                if (!player.getAbilities().instabuild) {
                    heldStack.shrink(1);
                }
                player.inventoryMenu.broadcastChanges();
            } catch (Exception e) {
                // Not a valid bit item
            }
        });
    }

    // ==================== ArmorPayloads Handlers ====================

    public static void handleSetArmorMode(ArmorPayloads.SetArmorModePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (ItemStackHelper.isChiseledArmorStack(stack)) {
                BitToolSettingsHelper.setArmorMode(player, stack, payload.mode());
            }
        });
    }

    public static void handleSetArmorScale(ArmorPayloads.SetArmorScalePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (ItemStackHelper.isChiseledArmorStack(stack)) {
                BitToolSettingsHelper.setArmorScale(player, stack, payload.scale());
            }
        });
    }

    public static void handleSetTargetArmorBits(ArmorPayloads.SetTargetArmorBitsPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (ItemStackHelper.isChiseledArmorStack(stack)) {
                BitToolSettingsHelper.setArmorBitsTargeted(player, stack, payload.targetBits());
            }
        });
    }

    public static void handleSetArmorMovingPart(ArmorPayloads.SetArmorMovingPartPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> {
            ItemStack stack = ItemStackHelper.getChiseledArmorStack(player, payload.armorTypeOrdinal(),
                    payload.indexArmorSet());
            if (!stack.isEmpty()) {
                BitToolSettingsHelper.setArmorMovingPart(player, stack, payload.partIndex(),
                        payload.armorTypeOrdinal());
            }
        });
    }

    public static void handleCollectArmorBlocks(ArmorPayloads.CollectArmorBlocksPayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (ItemStackHelper.isChiseledArmorStack(stack)) {
                ItemChiseledArmor.collectArmorBlocks(player, payload.collectionData());
            }
        });
    }

    public static void handleCreateBodyPartTemplate(ArmorPayloads.CreateBodyPartTemplatePayload payload,
            ServerPlayer player, PacketSender responseSender) {
        player.server.execute(() -> {
            ItemStack stack = player.getMainHandItem();
            if (!ItemStackHelper.isChiseledArmorStack(stack)) {
                return;
            }

            ItemChiseledArmor armor = (ItemChiseledArmor) stack.getItem();
            ItemChiseledArmor.ArmorMovingPart[] movingParts = armor.MOVING_PARTS;
            if (payload.movingPartOrdinal() < 0 || payload.movingPartOrdinal() >= movingParts.length) {
                return;
            }

            // Reconstruct templateData from payload
            BitToolSettingsHelper.ArmorBodyPartTemplateData templateData = 
                    new BitToolSettingsHelper.ArmorBodyPartTemplateData(
                            payload.mode(), payload.scale(), movingParts[payload.movingPartOrdinal()]);

            // Execute the template creation on server side
            ItemChiseledArmor.createBodyPartTemplate(player, player.level(), 
                    payload.pos(), payload.facing(), payload.hit(), templateData);
        });
    }

}
