package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.armor.ModelPartConcealer;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ModelMovingPart;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class PacketSetModelPartConcealed extends PacketArmorSlotInt
{
	public static final CustomPacketPayload.Type<PacketSetModelPartConcealed> TYPE =
			type("set_model_part_concealed");
	public static final StreamCodec<RegistryFriendlyByteBuf, PacketSetModelPartConcealed> STREAM_CODEC =
			CustomPacketPayload.codec(PacketSetModelPartConcealed::write, PacketSetModelPartConcealed::new);

	private boolean overlay;
	private boolean remove;

	public PacketSetModelPartConcealed(@Nullable ArmorType armorType, int armorSet,
			ModelMovingPart part, boolean overlay, boolean remove)
	{
		super(armorType, armorSet, part.ordinal());
		this.overlay = overlay;
		this.remove = remove;
	}

	private PacketSetModelPartConcealed(FriendlyByteBuf buffer)
	{
		super(buffer);
		overlay = buffer.readBoolean();
		remove = buffer.readBoolean();
	}

	@Override
	public void write(FriendlyByteBuf buffer)
	{
		super.write(buffer);
		buffer.writeBoolean(overlay);
		buffer.writeBoolean(remove);
	}

	@Override
	public void read(FriendlyByteBuf buffer)
	{
		super.read(buffer);
		overlay = buffer.readBoolean();
		remove = buffer.readBoolean();
	}

	@Override
	public void server(ServerPlayer player)
	{
		ItemStack stack = armorStack(player);
		if (stack.isEmpty())
			return;

		CompoundTag nbt = ItemStackHelper.getNBTOrNew(stack);
		ModelPartConcealer concealer = ModelPartConcealer.loadFromNBT(nbt);
		if (concealer == null)
			concealer = new ModelPartConcealer();
		concealer.addOrRemove(value, overlay, remove);
		concealer.saveToNBT(nbt);
		ItemStackHelper.setNBT(stack, nbt);
		syncEditedStack(player, stack);
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
