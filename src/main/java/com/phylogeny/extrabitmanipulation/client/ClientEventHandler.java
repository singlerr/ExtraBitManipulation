package com.phylogeny.extrabitmanipulation.client;

import com.google.common.base.Stopwatch;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.RenderLayersExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * ClientEventHandler - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 클라이언트 이벤트 핸들러 - Fabric 이벤트 시스템 사용
 */
@Environment(EnvType.CLIENT)
public class ClientEventHandler {

	private static float millisecondsElapsed;
	private static Stopwatch timer;
	private static Vec3 drawnStartPoint = null;
	private static net.minecraft.core.Vec3i drawnStartPointModelingTool = null;

	// 텍스처 리소스 위치
	private static final ResourceLocation ARROW_HEAD = new ResourceLocation(Reference.MOD_ID,
			"textures/overlays/arrow_head.png");
	private static final ResourceLocation ARROW_BIDIRECTIONAL = new ResourceLocation(Reference.MOD_ID,
			"textures/overlays/arrow_bidirectional.png");
	private static final ResourceLocation ARROW_CYCLICAL = new ResourceLocation(Reference.MOD_ID,
			"textures/overlays/arrow_cyclical.png");
	private static final ResourceLocation CIRCLE = new ResourceLocation(Reference.MOD_ID,
			"textures/overlays/circle.png");
	private static final ResourceLocation INVERSION = new ResourceLocation(Reference.MOD_ID,
			"textures/overlays/inversion.png");

	// 방향 순환 배열
	private static final int[] DIRECTION_FORWARD = new int[] { 2, 0, 5, 4, 1, 3 };
	private static final int[] DIRECTION_BACKWARD = new int[] { 1, 4, 0, 5, 3, 2 };
	private static final int[] AXIS_FORWARD = new int[] { 2, 3, 4, 5, 0, 1 };
	private static final int[] AXIS_BACKWARD = new int[] { 4, 5, 0, 1, 2, 3 };
	private static final int[] SHAPE_CURVED = new int[] { 1, 2, 0, 0, 0, 0, 0 };
	private static final int[] SHAPE_FLAT = new int[] { 3, 3, 3, 6, 3, 3, 3 };

	private static boolean keyThrowBitIsDown;
	private static final double BOUNDING_BOX_OFFSET = 0.0020000000949949026D;

	private static Map<UUID, ItemStack[]> invisibleArmorMap = new HashMap<>();

	/**
	 * 이벤트 등록
	 */
	public static void register() {
		ExtraBitManipulation.LOGGER.info("Registering client event handlers");

		// 서버 연결 시 렌더 맵 초기화
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			client.execute(() -> {
				RenderLayersExtraBitManipulation.clearRenderMaps();
			});
		});

		// 클라이언트 틱
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.player != null) {
				handleClientTick(client);
			}
		});

		// 월드 렌더링 후
		WorldRenderEvents.AFTER_ENTITIES.register(ClientEventHandler::onWorldRender);

		ExtraBitManipulation.LOGGER.info("Client event handlers registered");
	}

	/**
	 * 클라이언트 틱 처리
	 */
	private static void handleClientTick(Minecraft client) {
		if (timer == null) {
			timer = Stopwatch.createStarted();
		}

		Player player = client.player;
		if (player == null)
			return;

		ItemStack stack = player.getMainHandItem();

		// 키 바인딩 처리
		handleKeyBindings(client, player, stack);

		// 비트 던지기 처리
		handleThrowBit(player, stack);
	}

	/**
	 * 키 바인딩 처리
	 */
	private static void handleKeyBindings(Minecraft client, Player player, ItemStack stack) {
		// 키 바인딩이 등록되지 않았으면 리턴
		if (KeyBindingsExtraBitManipulation.EDIT_DESIGN == null)
			return;

		if (KeyBindingsExtraBitManipulation.EDIT_DESIGN.consumeClick()) {
			if (stack.hasTag() && ItemStackHelper.isDesignStack(stack)) {
				openBitMappingGui();
			}
		}

		if (KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_GUI != null &&
				KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_GUI.consumeClick()) {
			// TODO: 갑옷 GUI 열기 패킷 전송
		}

		if (KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_SLOTS_GUI != null &&
				KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_SLOTS_GUI.consumeClick()) {
			// TODO: 갑옷 슬롯 GUI 열기 패킷 전송
		}

		if (KeyBindingsExtraBitManipulation.OPEN_BIT_MAPPING_GUI != null &&
				KeyBindingsExtraBitManipulation.OPEN_BIT_MAPPING_GUI.consumeClick()) {
			if (ItemStackHelper.isModelingToolStack(stack) && ItemStackHelper.hasKey(stack, NBTKeys.SAVED_STATES)) {
				openBitMappingGui();
			}
		}
	}

	/**
	 * 비트 던지기 처리
	 */
	private static void handleThrowBit(Player player, ItemStack stack) {
		if (!keyThrowBitIsDown)
			return;

		// TODO: ChiselsAndBits API로 비트 타입 확인 및 패킷 전송
	}

	/**
	 * 비트 매핑 GUI 열기
	 */
	private static void openBitMappingGui() {
		// TODO: 패킷을 통해 서버에 GUI 열기 요청
	}

	/**
	 * 월드 렌더링 이벤트
	 */
	private static void onWorldRender(WorldRenderContext context) {
		Minecraft client = Minecraft.getInstance();
		if (client.player == null)
			return;

		ItemStack stack = client.player.getMainHandItem();

		// 도구별 오버레이 렌더링
		if (ItemStackHelper.isSculptingToolStack(stack)) {
			renderSculptingToolOverlay(context, client.player, stack);
		} else if (ItemStackHelper.isModelingToolStack(stack)) {
			renderModelingToolOverlay(context, client.player, stack);
		} else if (ItemStackHelper.isBitWrenchStack(stack)) {
			renderBitWrenchOverlay(context, client.player, stack);
		}
	}

	/**
	 * 조각 도구 오버레이 렌더링
	 */
	private static void renderSculptingToolOverlay(WorldRenderContext context, Player player, ItemStack stack) {
		HitResult hitResult = Minecraft.getInstance().hitResult;
		if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK)
			return;

		BlockHitResult blockHit = (BlockHitResult) hitResult;

		// TODO: Shape 미리보기 렌더링 구현
		// - ConfigShapeRender 설정에 따라 색상 결정
		// - 현재 선택된 Shape 타입에 따라 도형 렌더링
	}

	/**
	 * 모델링 도구 오버레이 렌더링
	 */
	private static void renderModelingToolOverlay(WorldRenderContext context, Player player, ItemStack stack) {
		HitResult hitResult = Minecraft.getInstance().hitResult;
		if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK)
			return;

		BlockHitResult blockHit = (BlockHitResult) hitResult;

		// TODO: 모델링 영역 미리보기 렌더링 구현
	}

	/**
	 * 비트 렌치 오버레이 렌더링
	 */
	private static void renderBitWrenchOverlay(WorldRenderContext context, Player player, ItemStack stack) {
		if (Configs.disableOverlays)
			return;

		HitResult hitResult = Minecraft.getInstance().hitResult;
		if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK)
			return;

		BlockHitResult blockHit = (BlockHitResult) hitResult;

		// TODO: 비트 렌치 오버레이 렌더링 구현
		// - 회전/미러링/이동 모드에 따른 시각적 피드백
	}

	/**
	 * Semi-Diameter 순환
	 */
	public static void cycleSemiDiameter(Player player, ItemStack stack, boolean forward) {
		// TODO: BitToolSettingsHelper 연동
	}

	/**
	 * Direction 순환
	 */
	public static void cycleDirection(Player player, ItemStack stack, boolean forward) {
		// TODO: BitToolSettingsHelper 연동
	}

	/**
	 * Shape Type 순환
	 */
	public static void cycleShapeType(Player player, ItemStack stack, Item item) {
		// TODO: BitToolSettingsHelper 연동
	}

	/**
	 * Wall Thickness 순환
	 */
	public static void cycleWallThickness(Player player, ItemStack stack, boolean forward) {
		// TODO: BitToolSettingsHelper 연동
	}

	/**
	 * Hollow Shape 토글
	 */
	public static void toggleHollowShape(Player player, ItemStack stack, Item item) {
		// TODO: BitToolSettingsHelper 연동
	}

	/**
	 * Open Ends 토글
	 */
	public static void toggleOpenEnds(Player player, ItemStack stack) {
		// TODO: BitToolSettingsHelper 연동
	}

	/**
	 * Bit Grid Targeted 토글
	 */
	public static void toggleBitGridTargeted(Player player, ItemStack stack) {
		// TODO: BitToolSettingsHelper 연동
	}

	/**
	 * Sculpt Mode 순환
	 */
	public static void cycleSculptMode(Player player, ItemStack stack, boolean forward) {
		// TODO: BitToolSettingsHelper 연동
	}

	// ========== Getter/Setter ==========

	public static Vec3 getDrawnStartPoint() {
		return drawnStartPoint;
	}

	public static void setDrawnStartPoint(Vec3 point) {
		drawnStartPoint = point;
	}

	public static net.minecraft.core.Vec3i getDrawnStartPointModelingTool() {
		return drawnStartPointModelingTool;
	}

	public static void setDrawnStartPointModelingTool(net.minecraft.core.Vec3i point) {
		drawnStartPointModelingTool = point;
	}
}