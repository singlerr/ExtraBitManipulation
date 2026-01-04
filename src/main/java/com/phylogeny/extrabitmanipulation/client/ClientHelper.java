package com.phylogeny.extrabitmanipulation.client;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * ClientHelper - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 클라이언트 유틸리티 메서드
 */
@Environment(EnvType.CLIENT)
public class ClientHelper {

	private static Minecraft getMinecraft() {
		return Minecraft.getInstance();
	}

	public static Level getWorld() {
		return getMinecraft().level;
	}

	public static Player getPlayer() {
		return getMinecraft().player;
	}

	public static ItemStack getHeldItemMainhand() {
		Player player = getPlayer();
		return player != null ? player.getMainHandItem() : ItemStack.EMPTY;
	}

	public static HitResult getObjectMouseOver() {
		return getMinecraft().hitResult;
	}

	/**
	 * 파티클 생성
	 */
	public static void spawnParticle(Level level, Vec3 particlePos, ParticleSplashBit particle) {
		if (level != null && particle != null) {
			getMinecraft().particleEngine.add(particle);
		}
	}

	/**
	 * 채팅 메시지 출력 (삭제 가능)
	 */
	public static void printChatMessageWithDeletion(String text) {
		Minecraft mc = getMinecraft();
		if (mc.gui != null && mc.gui.getChat() != null) {
			mc.gui.getChat().addMessage(Component.literal(text));
		}
	}

	/**
	 * 텍스처 바인딩
	 */
	public static void bindTexture(ResourceLocation resource) {
		getMinecraft().getTextureManager().bindForSetup(resource);
	}

	/**
	 * ItemRenderer 가져오기 (1.20.4에서는 ItemRenderer)
	 */
	public static ItemRenderer getItemRenderer() {
		return getMinecraft().getItemRenderer();
	}

	/**
	 * EntityRenderDispatcher 가져오기 (이전 RenderManager)
	 */
	public static EntityRenderDispatcher getEntityRenderDispatcher() {
		return getMinecraft().getEntityRenderDispatcher();
	}

	/**
	 * BlockModelShaper 가져오기 (이전 BlockModelShapes)
	 */
	public static BlockModelShaper getBlockModelShaper() {
		return getMinecraft().getBlockRenderer().getBlockModelShaper();
	}

	/**
	 * BlockModelShaper 가져오기 (별칭 - 이전 버전 호환성)
	 */
	public static BlockModelShaper getBlockModelShapes() {
		return getBlockModelShaper();
	}

	/**
	 * ItemColors 가져오기
	 * In 1.20.4 Fabric, ItemColors is stored in the Minecraft instance
	 * but requires mixin or accessor to get. For now, return a default color approach.
	 */
	public static int getItemColor(ItemStack stack, int tintIndex) {
		// Default implementation - returns white (no tint)
		// In a full implementation, this would use an accessor mixin to get ItemColors
		return 0xFFFFFFFF;
	}

	/**
	 * 현재 partial tick 가져오기
	 */
	public static float getPartialTick() {
		return getMinecraft().getFrameTime();
	}

	/**
	 * 게임이 일시정지 상태인지 확인
	 */
	public static boolean isPaused() {
		return getMinecraft().isPaused();
	}
}