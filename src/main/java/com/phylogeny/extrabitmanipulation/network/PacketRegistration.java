package com.phylogeny.extrabitmanipulation.network;

import com.phylogeny.extrabitmanipulation.network.handler.ServerPacketHandlers;
import com.phylogeny.extrabitmanipulation.network.payload.*;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class PacketRegistration {

    public static void init() {
        // BitToolPayloads
        ServerPlayNetworking.registerGlobalReceiver(BitToolPayloads.SetWrenchModePayload.TYPE,
                ServerPacketHandlers::handleSetWrenchMode);
        ServerPlayNetworking.registerGlobalReceiver(BitToolPayloads.SetBitStackPayloadAdapter.TYPE,
                ServerPacketHandlers::handleSetBitStack);

        // SettingPayloads
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetDirectionPayload.TYPE,
                ServerPacketHandlers::handleSetDirection);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetEndsOpenPayload.TYPE,
                ServerPacketHandlers::handleSetEndsOpen);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetHollowShapePayload.TYPE,
                ServerPacketHandlers::handleSetHollowShape);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetSemiDiameterPayload.TYPE,
                ServerPacketHandlers::handleSetSemiDiameter);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetShapeTypePayload.TYPE,
                ServerPacketHandlers::handleSetShapeType);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetWallThicknessPayload.TYPE,
                ServerPacketHandlers::handleSetWallThickness);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetSculptModePayload.TYPE,
                ServerPacketHandlers::handleSetSculptMode);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetModelAreaModePayload.TYPE,
                ServerPacketHandlers::handleSetModelAreaMode);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetModelSnapModePayload.TYPE,
                ServerPacketHandlers::handleSetModelSnapMode);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetModelGuiOpenPayload.TYPE,
                ServerPacketHandlers::handleSetModelGuiOpen);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetBitGridTargetedPayload.TYPE,
                ServerPacketHandlers::handleSetBitGridTargeted);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.SetOffsetShapePayload.TYPE,
                ServerPacketHandlers::handleSetOffsetShape);
        ServerPlayNetworking.registerGlobalReceiver(SettingPayloads.OverwriteStackBitMappingsPayload.TYPE,
                ServerPacketHandlers::handleOverwriteStackBitMappings);

        // ActionPayloads
        ServerPlayNetworking.registerGlobalReceiver(ActionPayloads.ThrowBitPayload.TYPE,
                ServerPacketHandlers::handleThrowBit);

        // GuiPayloads (Wait, are these Server -> Client or Client -> Server? "Open Gui"
        // usually C -> S request or S -> C open command?)
        // In Forge, "PacketOpenBitMappingGui" was likely C -> S requesting to open? Or
        // S -> C to open?
        // Checking old code: PacketOpenBitMappingGui.java. If it implements
        // IMessageHandler<..., IMessage>, check onMessage context.
        // Assuming Client -> Server requests for now as they are in
        // ServerPacketHandlers.

        // ArmorPayloads
        ServerPlayNetworking.registerGlobalReceiver(ArmorPayloads.SetArmorModePayload.TYPE,
                ServerPacketHandlers::handleSetArmorMode);
        ServerPlayNetworking.registerGlobalReceiver(ArmorPayloads.SetArmorScalePayload.TYPE,
                ServerPacketHandlers::handleSetArmorScale);
        ServerPlayNetworking.registerGlobalReceiver(ArmorPayloads.SetTargetArmorBitsPayload.TYPE,
                ServerPacketHandlers::handleSetTargetArmorBits);
        ServerPlayNetworking.registerGlobalReceiver(ArmorPayloads.SetArmorMovingPartPayload.TYPE,
                ServerPacketHandlers::handleSetArmorMovingPart);
        ServerPlayNetworking.registerGlobalReceiver(ArmorPayloads.CollectArmorBlocksPayload.TYPE,
                ServerPacketHandlers::handleCollectArmorBlocks);
        ServerPlayNetworking.registerGlobalReceiver(ArmorPayloads.CreateBodyPartTemplatePayload.TYPE,
                ServerPacketHandlers::handleCreateBodyPartTemplate);
    }

}
