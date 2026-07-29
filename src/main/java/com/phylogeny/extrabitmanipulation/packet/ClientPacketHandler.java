package com.phylogeny.extrabitmanipulation.packet;

import com.phylogeny.extrabitmanipulation.armor.capability.ChiseledArmorSlotsHandler;
import com.phylogeny.extrabitmanipulation.client.gui.armor.GuiChiseledArmor;
import com.phylogeny.extrabitmanipulation.container.ContainerPlayerInventory;
import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import com.phylogeny.extrabitmanipulation.init.ParticlesExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.RenderLayersExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.network.ModPacket;
import java.util.function.Consumer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public final class ClientPacketHandler
{
	private ClientPacketHandler() {}

	public static void register()
	{
		register(PacketBitParticles.TYPE, ClientPacketHandler::handle);
		register(PacketPlaceEntityBit.TYPE, ClientPacketHandler::handle);
		register(PacketSyncArmorSlot.TYPE, ClientPacketHandler::handle);
		register(PacketChangeArmorItemList.TYPE, ClientPacketHandler::handle);
		register(PacketChangeGlOperationList.TYPE, ClientPacketHandler::handle);
	}

	private static <T extends ModPacket> void register(CustomPacketPayload.Type<T> type, Consumer<T> handler)
	{
		ClientPlayNetworking.registerGlobalReceiver(
				type, (packet, context) -> context.client().execute(() -> handler.accept(packet)));
	}

	private static void handle(PacketBitParticles packet)
	{
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null)
			return;

		double x = packet.locBit.x;
		double y = packet.locBit.y;
		double z = packet.locBit.z;
		if (packet.flag == 0)
		{
			for (int i = 0; i < 3; i++)
				level.addParticle(ParticleTypes.FLAME,
						x - packet.width * 0.5D + packet.width * level.getRandom().nextDouble(),
						y - packet.height * 0.5D + packet.height * level.getRandom().nextDouble(),
						z - packet.width * 0.5D + packet.width * level.getRandom().nextDouble(), 0.0D, 0.0D, 0.0D);
			return;
		}

		for (int i = 0; i < 8; i++)
		{
			level.addParticle(ParticlesExtraBitManipulation.BIT_SPLASH, x, y, z, 0.0D, 0.0D, 0.0D);
			if (packet.flag == 4)
				level.addParticle(ParticleTypes.CLOUD,
						packet.locEntity.x + level.getRandom().nextDouble(),
						packet.locEntity.y + level.getRandom().nextDouble(),
						packet.locEntity.z + level.getRandom().nextDouble(), 0.0D, 0.0D, 0.0D);
		}

		if (packet.flag != 2)
			return;

		int count = Mth.clamp((int)(packet.width * packet.width * packet.height * 6.25D), 1, 50);
		for (int i = 0; i < count; i++)
		{
			level.addParticle(ParticlesExtraBitManipulation.BIT_SPLASH, x, y, z, 0.0D, 0.0D, 0.0D);
			level.addParticle(ParticleTypes.CLOUD,
					packet.locEntity.x - packet.width * 0.5D + packet.width * level.getRandom().nextDouble(),
					packet.locEntity.y + packet.height * level.getRandom().nextDouble(),
					packet.locEntity.z - packet.width * 0.5D + packet.width * level.getRandom().nextDouble(), 0.0D, 0.0D, 0.0D);
		}
	}

	private static void handle(PacketPlaceEntityBit packet)
	{
		if (Minecraft.getInstance().level != null)
			EntityBit.placeBit(Minecraft.getInstance().level, packet.bitStack, packet.pos,
					packet.hitVec, packet.sideHit, false);
	}

	private static void handle(PacketSyncArmorSlot packet)
	{
		if (Minecraft.getInstance().level == null || packet.index < 0
				|| packet.index >= ChiseledArmorSlotsHandler.COUNT_SLOTS_TOTAL)
			return;

		Entity entity = Minecraft.getInstance().level.getEntity(packet.playerId);
		if (entity instanceof Player player)
			ChiseledArmorSlotsHandler.get(player).setItem(packet.index, packet.stack);
	}

	private static void handle(PacketChangeArmorItemList packet)
	{
		Player player = Minecraft.getInstance().player;
		if (player == null || !(player.containerMenu instanceof ContainerPlayerInventory))
			return;
		invalidateRenderCache(packet, player);
		if (packet.apply(player))
			refreshLists(packet, true, packet.listOperation == PacketChangeArmorItemList.ListOperation.ADD,
					packet.listOperation == PacketChangeArmorItemList.ListOperation.REMOVE
							? packet.armorItemIndex : -1);
	}

	private static void handle(PacketChangeGlOperationList packet)
	{
		Player player = Minecraft.getInstance().player;
		if (player == null || !(player.containerMenu instanceof ContainerPlayerInventory))
			return;
		invalidateRenderCache(packet, player);
		if (packet.apply(player))
			refreshLists(packet, false, false, -1);
	}

	private static void invalidateRenderCache(PacketChangeChiseledArmorList packet, Player player)
	{
		ItemStack stack = packet.armorStack(player);
		if (stack.isEmpty())
			return;
		CompoundTag root = packet.initializeAndGetRoot(stack);
		RenderLayersExtraBitManipulation.removeFromRenderMaps(packet.getArmorData(root));
	}

	private static void refreshLists(PacketChangeChiseledArmorList packet, boolean armorItemList,
			boolean scrollToEnd, int removedOperationList)
	{
		if (packet.refreshLists && Minecraft.getInstance().gui.screen() instanceof GuiChiseledArmor gui)
			gui.refreshListsAndSelectEntry(packet.selectedEntry, armorItemList, scrollToEnd, removedOperationList);
	}
}
