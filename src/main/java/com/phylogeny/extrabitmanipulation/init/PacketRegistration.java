package com.phylogeny.extrabitmanipulation.init;

import com.phylogeny.extrabitmanipulation.network.ModPacket;
import com.phylogeny.extrabitmanipulation.network.NetworkChannel;
import com.phylogeny.extrabitmanipulation.packet.PacketAddBitMapping;
import com.phylogeny.extrabitmanipulation.packet.PacketBitMappingsPerTool;
import com.phylogeny.extrabitmanipulation.packet.PacketBitParticles;
import com.phylogeny.extrabitmanipulation.packet.PacketChangeArmorItemList;
import com.phylogeny.extrabitmanipulation.packet.PacketChangeGlOperationList;
import com.phylogeny.extrabitmanipulation.packet.PacketClearStackBitMappings;
import com.phylogeny.extrabitmanipulation.packet.PacketCollectArmorBlocks;
import com.phylogeny.extrabitmanipulation.packet.PacketCreateBodyPartTemplate;
import com.phylogeny.extrabitmanipulation.packet.PacketCreateModel;
import com.phylogeny.extrabitmanipulation.packet.PacketCycleBitWrenchMode;
import com.phylogeny.extrabitmanipulation.packet.PacketCursorStack;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenBitMappingGui;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenChiseledArmorGui;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenInventoryGui;
import com.phylogeny.extrabitmanipulation.packet.PacketOverwriteStackBitMappings;
import com.phylogeny.extrabitmanipulation.packet.PacketPlaceEntityBit;
import com.phylogeny.extrabitmanipulation.packet.PacketReadBlockStates;
import com.phylogeny.extrabitmanipulation.packet.PacketSculpt;
import com.phylogeny.extrabitmanipulation.packet.PacketSetArmorMode;
import com.phylogeny.extrabitmanipulation.packet.PacketSetArmorMovingPart;
import com.phylogeny.extrabitmanipulation.packet.PacketSetArmorScale;
import com.phylogeny.extrabitmanipulation.packet.PacketSetBitStack;
import com.phylogeny.extrabitmanipulation.packet.PacketSetCollectionBox;
import com.phylogeny.extrabitmanipulation.packet.PacketSetDirection;
import com.phylogeny.extrabitmanipulation.packet.PacketSetEndsOpen;
import com.phylogeny.extrabitmanipulation.packet.PacketSetHollowShape;
import com.phylogeny.extrabitmanipulation.packet.PacketSetModelAreaMode;
import com.phylogeny.extrabitmanipulation.packet.PacketSetModelGuiOpen;
import com.phylogeny.extrabitmanipulation.packet.PacketSetModelPartConcealed;
import com.phylogeny.extrabitmanipulation.packet.PacketSetModelSnapMode;
import com.phylogeny.extrabitmanipulation.packet.PacketSetSculptMode;
import com.phylogeny.extrabitmanipulation.packet.PacketSetSemiDiameter;
import com.phylogeny.extrabitmanipulation.packet.PacketSetShapeOffset;
import com.phylogeny.extrabitmanipulation.packet.PacketSetShapeType;
import com.phylogeny.extrabitmanipulation.packet.PacketSetTabAndStateBlockButton;
import com.phylogeny.extrabitmanipulation.packet.PacketSetDesign;
import com.phylogeny.extrabitmanipulation.packet.PacketSetTargetArmorBits;
import com.phylogeny.extrabitmanipulation.packet.PacketSetTargetBitGridVertexes;
import com.phylogeny.extrabitmanipulation.packet.PacketSetWallThickness;
import com.phylogeny.extrabitmanipulation.packet.PacketSetWrechMode;
import com.phylogeny.extrabitmanipulation.packet.PacketSyncArmorSlot;
import com.phylogeny.extrabitmanipulation.packet.PacketThrowBit;
import com.phylogeny.extrabitmanipulation.packet.PacketUseWrench;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

public final class PacketRegistration {
    private static final NetworkChannel CHANNEL = new NetworkChannel();

    private PacketRegistration() {}

    public static void registerCommon() {
        CHANNEL.registerServerbound(PacketSetDirection.TYPE, PacketSetDirection.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetSemiDiameter.TYPE, PacketSetSemiDiameter.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetTargetBitGridVertexes.TYPE, PacketSetTargetBitGridVertexes.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetModelSnapMode.TYPE, PacketSetModelSnapMode.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetTargetArmorBits.TYPE, PacketSetTargetArmorBits.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetWallThickness.TYPE, PacketSetWallThickness.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetArmorMode.TYPE, PacketSetArmorMode.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetArmorMovingPart.TYPE, PacketSetArmorMovingPart.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetArmorScale.TYPE, PacketSetArmorScale.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetModelPartConcealed.TYPE, PacketSetModelPartConcealed.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetBitStack.TYPE, PacketSetBitStack.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetCollectionBox.TYPE, PacketSetCollectionBox.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetModelAreaMode.TYPE, PacketSetModelAreaMode.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetModelGuiOpen.TYPE, PacketSetModelGuiOpen.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetSculptMode.TYPE, PacketSetSculptMode.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetEndsOpen.TYPE, PacketSetEndsOpen.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetShapeOffset.TYPE, PacketSetShapeOffset.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetHollowShape.TYPE, PacketSetHollowShape.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetShapeType.TYPE, PacketSetShapeType.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketCursorStack.TYPE, PacketCursorStack.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetDesign.TYPE, PacketSetDesign.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketClearStackBitMappings.TYPE, PacketClearStackBitMappings.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketBitMappingsPerTool.TYPE, PacketBitMappingsPerTool.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketReadBlockStates.TYPE, PacketReadBlockStates.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketCreateModel.TYPE, PacketCreateModel.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketCollectArmorBlocks.TYPE, PacketCollectArmorBlocks.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketCreateBodyPartTemplate.TYPE, PacketCreateBodyPartTemplate.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSculpt.TYPE, PacketSculpt.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketThrowBit.TYPE, PacketThrowBit.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketUseWrench.TYPE, PacketUseWrench.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketCycleBitWrenchMode.TYPE, PacketCycleBitWrenchMode.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketSetWrechMode.TYPE, PacketSetWrechMode.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketOpenBitMappingGui.TYPE, PacketOpenBitMappingGui.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketOpenChiseledArmorGui.TYPE, PacketOpenChiseledArmorGui.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketOpenInventoryGui.TYPE, PacketOpenInventoryGui.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketChangeArmorItemList.TYPE, PacketChangeArmorItemList.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketChangeGlOperationList.TYPE, PacketChangeGlOperationList.STREAM_CODEC);
        CHANNEL.registerServerbound(PacketAddBitMapping.TYPE, PacketAddBitMapping.STREAM_CODEC);
        CHANNEL.registerServerbound(
                PacketOverwriteStackBitMappings.TYPE, PacketOverwriteStackBitMappings.STREAM_CODEC);
        CHANNEL.registerServerbound(
                PacketSetTabAndStateBlockButton.TYPE, PacketSetTabAndStateBlockButton.STREAM_CODEC);
        CHANNEL.registerClientboundType(PacketBitParticles.TYPE, PacketBitParticles.STREAM_CODEC);
        CHANNEL.registerClientboundType(PacketPlaceEntityBit.TYPE, PacketPlaceEntityBit.STREAM_CODEC);
        CHANNEL.registerClientboundType(PacketSyncArmorSlot.TYPE, PacketSyncArmorSlot.STREAM_CODEC);
        CHANNEL.registerClientboundType(PacketChangeArmorItemList.TYPE, PacketChangeArmorItemList.STREAM_CODEC);
        CHANNEL.registerClientboundType(PacketChangeGlOperationList.TYPE, PacketChangeGlOperationList.STREAM_CODEC);
    }

	public static void sendToServer(ModPacket packet) {
        CHANNEL.sendToServer(packet);
    }

    public static void sendToPlayer(ModPacket packet, ServerPlayer player) {
        CHANNEL.sendToPlayer(packet, player);
    }

    public static void sendToAllAround(
            ModPacket packet, ServerLevel level, double x, double y, double z, double radius) {
        CHANNEL.sendToAllAround(packet, level, x, y, z, radius);
    }
}
