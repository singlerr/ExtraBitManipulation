package com.phylogeny.extrabitmanipulation.client;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.client.gui.GuiBitToolSettingsMenu;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.PacketRegistration;
import com.phylogeny.extrabitmanipulation.packet.PacketOpenBitMappingGui;
import com.phylogeny.extrabitmanipulation.packet.PacketThrowBit;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import mod.chiselsandbits.api.ItemType;
import mod.chiselsandbits.api.ModKeyBinding;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public final class BitThrowInputHandler
{
	private static final long BIT_REPEAT_NANOS = 150_000_000L;
	private static boolean modeMenuWasDown;
	private static boolean bitThrowWasDown;
	private static long lastBitThrowNanos;

	private BitThrowInputHandler() {}

	public static void register()
	{
		ClientTickEvents.END_CLIENT_TICK.register(client ->
		{
			KeyBindingsExtraBitManipulation.THROW_BIT.getKeyBinding().consumeClick();
			KeyBindingsExtraBitManipulation.THROW_BIT_BIT_BAG.getKeyBinding().consumeClick();
			boolean openBitMapping = KeyBindingsExtraBitManipulation.OPEN_BIT_MAPPING_GUI.getKeyBinding().consumeClick();
			boolean editDesign = KeyBindingsExtraBitManipulation.EDIT_DESIGN.getKeyBinding().consumeClick();
			if (client.player == null)
			{
				modeMenuWasDown = false;
				bitThrowWasDown = false;
				return;
			}

			ItemStack stack = client.player.getMainHandItem();
			if (client.gui.screen() == null
					&& (openBitMapping && ItemStackHelper.isModelingToolStack(stack)
							&& ItemStackHelper.hasKey(stack, NBTKeys.SAVED_STATES)
						|| editDesign && ItemStackHelper.isDesignStack(stack)))
				PacketRegistration.sendToServer(new PacketOpenBitMappingGui());

			boolean modeMenuDown = ChiselsAndBitsAPIAccess.apiInstance.getKeyBinding(ModKeyBinding.MODE_MENU).isDown();
			if (client.gui.screen() instanceof GuiBitToolSettingsMenu menu)
			{
				if (!modeMenuDown)
					menu.requestClose();
			}
			else if (modeMenuDown && !modeMenuWasDown && client.gui.screen() == null
					&& (ItemStackHelper.isBitToolStack(stack) || ItemStackHelper.isChiseledArmorStack(stack)))
			{
				client.gui.setScreen(new GuiBitToolSettingsMenu());
			}
			modeMenuWasDown = modeMenuDown;

			ItemType type = ChiselsAndBitsAPIAccess.apiInstance.getItemType(stack);
			boolean bitThrowDown = type == ItemType.CHISELED_BIT
					&& KeyBindingsExtraBitManipulation.THROW_BIT.isKeyDown();
			boolean bagThrowDown = type == ItemType.BIT_BAG
					&& KeyBindingsExtraBitManipulation.THROW_BIT_BIT_BAG.isKeyDown();
			long now = System.nanoTime();
			if (bagThrowDown || InputRepeatGate.shouldFire(bitThrowDown, bitThrowWasDown,
					now - lastBitThrowNanos, BIT_REPEAT_NANOS))
			{
				PacketRegistration.sendToServer(new PacketThrowBit());
				if (bitThrowDown)
					lastBitThrowNanos = now;
			}
			bitThrowWasDown = bitThrowDown;
		});
	}
}
