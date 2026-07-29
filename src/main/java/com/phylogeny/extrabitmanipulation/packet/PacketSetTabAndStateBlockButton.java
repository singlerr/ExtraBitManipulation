package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.container.ContainerHeldItem;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

public final class PacketSetTabAndStateBlockButton extends ModPacket
{
	private static final int TAB_COUNT = 4;

	public static final CustomPacketPayload.Type<PacketSetTabAndStateBlockButton> TYPE =
			type("set_tab_and_state_block_button");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetTabAndStateBlockButton> STREAM_CODEC =
			CustomPacketPayload.codec(PacketSetTabAndStateBlockButton::write,
					PacketSetTabAndStateBlockButton::new);

	private int tabSelected;
	private boolean stateButtonSelected;

	public PacketSetTabAndStateBlockButton(int tabSelected, boolean stateButtonSelected)
	{
		this.tabSelected = tabSelected;
		this.stateButtonSelected = stateButtonSelected;
	}

	private PacketSetTabAndStateBlockButton(FriendlyByteBuf buffer)
	{
		read(buffer);
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		buffer.writeInt(tabSelected);
		buffer.writeBoolean(stateButtonSelected);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		tabSelected = buffer.readInt();
		stateButtonSelected = buffer.readBoolean();
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = ContainerHeldItem.getOpenHeldStack(player);
		if (!isValidTab(tabSelected) || !ItemStackHelper.isModelingToolStack(stack))
			return;

		ItemStackHelper.updateNBT(stack, nbt ->
		{
			nbt.putInt(NBTKeys.TAB_SETTING, tabSelected);
			nbt.putBoolean(NBTKeys.BUTTON_STATE_BLOCK_SETTING, stateButtonSelected);
		});
		player.containerMenu.broadcastChanges();
	}

	static boolean isValidTab(int tab)
	{
		return tab >= 0 && tab < TAB_COUNT;
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
