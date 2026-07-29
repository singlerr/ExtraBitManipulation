package com.phylogeny.extrabitmanipulation.mixin.client;

import java.util.List;
import net.minecraft.client.gui.components.ChatComponent;
import net.minecraft.client.multiplayer.chat.GuiMessage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(ChatComponent.class)
public interface ChatComponentAccessor
{
	@Accessor("allMessages")
	List<GuiMessage> extrabitmanipulation$getAllMessages();

	@Invoker("refreshTrimmedMessages")
	void extrabitmanipulation$refreshTrimmedMessages();
}
