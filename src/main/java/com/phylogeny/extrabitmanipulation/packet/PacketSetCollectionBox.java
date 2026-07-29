package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

public final class PacketSetCollectionBox extends PacketBlockInteraction
{
	public static final CustomPacketPayload.Type<PacketSetCollectionBox> TYPE = type("set_collection_box");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetCollectionBox> STREAM_CODEC =
			CustomPacketPayload.codec(PacketSetCollectionBox::write, PacketSetCollectionBox::new);

	private float playerYaw;
	private boolean useBitGrid;
	private Direction facingBox;

	public PacketSetCollectionBox(float playerYaw, boolean useBitGrid, Direction facingBox,
			BlockPos pos, Direction facingPlacement, Vec3 hit)
	{
		super(pos, facingPlacement, hit);
		this.playerYaw = playerYaw;
		this.useBitGrid = useBitGrid;
		this.facingBox = facingBox;
	}

	private PacketSetCollectionBox(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		buffer.writeFloat(playerYaw);
		buffer.writeBoolean(useBitGrid);
		buffer.writeEnum(facingBox);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		playerYaw = buffer.readFloat();
		useBitGrid = buffer.readBoolean();
		facingBox = buffer.readEnum(Direction.class);
	}

	@Override
	public void server(ServerPlayer player)
	{
		if (!Float.isFinite(playerYaw) || !Double.isFinite(hit.x) || !Double.isFinite(hit.y)
				|| !Double.isFinite(hit.z) || !player.isWithinBlockInteractionRange(pos, 1))
			return;

		ItemStack stack = player.getMainHandItem();
		if (!ItemStackHelper.isChiseledArmorStack(stack))
			return;

		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		ItemChiseledArmor.writeCollectionBoxToNBT(
				nbt, playerYaw, useBitGrid, facingBox, pos, side, hit);
		ItemStackHelper.setNBT(stack, nbt);
		player.containerMenu.broadcastChanges();
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
