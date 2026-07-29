package com.phylogeny.extrabitmanipulation.client;

import com.phylogeny.extrabitmanipulation.mixin.client.ChatComponentAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.BlockStateModelSet;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

@Environment(EnvType.CLIENT)
public final class ClientHelper
{
	private static final int TOOL_MESSAGE_ID = 627250;
	private static Component lastToolMessage;
	private static Identifier boundTexture;

	private ClientHelper() {}

	private static Minecraft minecraft()
	{
		return Minecraft.getInstance();
	}

	public static Minecraft getThreadListener()
	{
		return minecraft();
	}

	public static ClientLevel getWorld()
	{
		return minecraft().level;
	}

	public static LocalPlayer getPlayer()
	{
		return minecraft().player;
	}

	public static ItemStack getHeldItemMainhand()
	{
		LocalPlayer player = getPlayer();
		return player == null ? ItemStack.EMPTY : player.getMainHandItem();
	}

	public static HitResult getObjectMouseOver()
	{
		return minecraft().hitResult;
	}

	public static void spawnParticle(Particle particle)
	{
		if (particle != null)
			minecraft().particleEngine.add(particle);
	}

	/** Replaces the previous EBM tool-status line instead of filling the chat history. */
	public static void printChatMessageWithDeletion(String text)
	{
		ChatComponent chat = minecraft().gui.hud.getChat();
		ChatComponentAccessor access = (ChatComponentAccessor) chat;
		if (lastToolMessage != null)
		{
			access.extrabitmanipulation$getAllMessages().removeIf(message -> message.content() == lastToolMessage);
			access.extrabitmanipulation$refreshTrimmedMessages();
		}
		lastToolMessage = Component.literal(text).withStyle(style ->
				style.withInsertion("extrabitmanipulation:" + TOOL_MESSAGE_ID));
		chat.addClientSystemMessage(lastToolMessage);
	}

	/**
	 * Keeps the legacy bind-then-draw helper contract while 26.2 render extraction passes the
	 * identifier to the render state rather than mutating global GL texture state.
	 */
	public static void bindTexture(Identifier resource)
	{
		minecraft().getTextureManager().getTexture(resource);
		boundTexture = resource;
	}

	public static Identifier getBoundTexture()
	{
		return boundTexture;
	}

	public static ItemModelResolver getItemModelResolver()
	{
		return minecraft().getItemModelResolver();
	}

	/** Legacy name retained for callers being ported from RenderItem. */
	public static ItemModelResolver getRenderItem()
	{
		return getItemModelResolver();
	}

	public static EntityRenderDispatcher getRenderManager()
	{
		return minecraft().getEntityRenderDispatcher();
	}

	public static EntityRenderDispatcher getEntityRenderDispatcher()
	{
		return getRenderManager();
	}

	public static BlockStateModelSet getBlockModelShapes()
	{
		return minecraft().getModelManager().getBlockStateModelSet();
	}

	public static BlockColors getBlockColors()
	{
		return minecraft().getBlockColors();
	}

	public static void playSound(SoundEvent sound)
	{
		minecraft().getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.0F));
	}

	static void clearTransientState()
	{
		lastToolMessage = null;
		boundTexture = null;
	}
}
