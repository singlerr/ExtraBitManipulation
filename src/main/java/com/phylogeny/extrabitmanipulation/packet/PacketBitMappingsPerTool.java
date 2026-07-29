package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PacketBitMappingsPerTool extends PacketBoolean {
    public static final CustomPacketPayload.Type<PacketBitMappingsPerTool> TYPE =
            type("bit_mappings_per_tool");
    public static final StreamCodec<RegistryFriendlyByteBuf, PacketBitMappingsPerTool> STREAM_CODEC =
            CustomPacketPayload.codec(PacketBitMappingsPerTool::write, PacketBitMappingsPerTool::new);

    public PacketBitMappingsPerTool(boolean perTool) {
        super(perTool);
    }

    private PacketBitMappingsPerTool(FriendlyByteBuf buffer) {
        super(buffer);
    }

    @Override
    public void server(ServerPlayer player) {
        ItemStack stack = ContainerHeldItem.getOpenHeldStack(player);
        if (ItemStackHelper.isModelingToolStack(stack)) {
            ItemStackHelper.setBoolean(player, stack, value, NBTKeys.BIT_MAPS_PER_TOOL);
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
