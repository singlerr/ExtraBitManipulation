package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import java.util.ArrayList;
import java.util.List;
import mod.chiselsandbits.api.IBitBag;
import mod.chiselsandbits.api.ItemType;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

public final class PacketThrowBit extends PacketEmpty
{
	public static final CustomPacketPayload.Type<PacketThrowBit> TYPE = type("throw_bit");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketThrowBit> STREAM_CODEC =
			CustomPacketPayload.codec(PacketThrowBit::write, PacketThrowBit::new);

	public PacketThrowBit() {}

	private PacketThrowBit(FriendlyByteBuf buffer)
	{
		super(buffer);
	}

	@Override
	public void server(ServerPlayer player)
	{
		if (!Configs.thrownBitsEnabled)
		{
			MinecraftServer server = player.level().getServer();
			boolean multiplayer = server != null && (server.isDedicatedServer() || server.getPlayerCount() > 1);
			player.sendSystemMessage(Component.literal("Bit throwing is disabled" + (multiplayer ? " on this server." : ".")));
			return;
		}

		ItemStack heldStack = player.getMainHandItem();
		boolean isBit = ChiselsAndBitsAPIAccess.apiInstance.getItemType(heldStack) == ItemType.CHISELED_BIT;
		ItemStack bitStack = isBit ? heldStack : takeBitFromBag(player, heldStack);
		if (bitStack.isEmpty())
			return;

		EntityBit entityBit = new EntityBit(player.level(), player, bitStack);
		entityBit.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F,
				isBit ? Configs.thrownBitVelocity : Configs.thrownBitVelocityBitBag,
				isBit ? Configs.thrownBitInaccuracy : Configs.thrownBitInaccuracyBitBag);
		player.level().addFreshEntity(entityBit);
		player.level().playSound(null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW,
				SoundSource.NEUTRAL, 0.5F, 0.4F / (player.getRandom().nextFloat() * 0.4F + 0.8F));

		if (isBit && !player.getAbilities().instabuild)
			heldStack.shrink(1);
	}

	private static ItemStack takeBitFromBag(ServerPlayer player, ItemStack stack)
	{
		IBitBag bitBag = ChiselsAndBitsAPIAccess.apiInstance.getBitbag(stack);
		if (bitBag == null)
			return ItemStack.EMPTY;

		if (Configs.bitBagBitSelectionMode == BitBagBitSelectionMode.RANDOM)
		{
			List<Integer> occupiedSlots = new ArrayList<>();
			for (int slot = 0; slot < bitBag.getSlots(); slot++)
				if (!bitBag.extractItem(slot, 1, true).isEmpty())
					occupiedSlots.add(slot);
			return occupiedSlots.isEmpty() ? ItemStack.EMPTY
					: bitBag.extractItem(occupiedSlots.get(player.getRandom().nextInt(occupiedSlots.size())), 1, false);
		}

		boolean reverse = Configs.bitBagBitSelectionMode == BitBagBitSelectionMode.END_TO_BEGINNING;
		int slot = reverse ? bitBag.getSlots() - 1 : 0;
		int end = reverse ? -1 : bitBag.getSlots();
		int step = reverse ? -1 : 1;
		for (; slot != end; slot += step)
		{
			ItemStack bit = bitBag.extractItem(slot, 1, false);
			if (!bit.isEmpty())
				return bit;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}

	public enum BitBagBitSelectionMode
	{
		RANDOM, BEGINNING_TO_END, END_TO_BEGINNING
	}
}
