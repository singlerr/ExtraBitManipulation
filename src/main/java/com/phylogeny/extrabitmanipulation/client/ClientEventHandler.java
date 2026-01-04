package com.phylogeny.extrabitmanipulation.client;

import com.google.common.base.Stopwatch;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.client.render.RenderHelper;
import com.phylogeny.extrabitmanipulation.config.ConfigShapeRender;
import com.phylogeny.extrabitmanipulation.config.ConfigShapeRenderPair;
import com.phylogeny.extrabitmanipulation.helper.BitToolSettingsHelper;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.init.KeyBindingsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.RenderLayersExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.item.ItemSculptingTool;
import com.phylogeny.extrabitmanipulation.network.payload.SettingPayloads;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Reference;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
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

		// 스크린 초기화 후 (Armor 버튼 추가용)
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT
				.register((client, screen, scaledWidth, scaledHeight) -> {
					onScreenInit(client, screen);
				});

		ExtraBitManipulation.LOGGER.info("Client event handlers registered");
	}

	private static void onScreenInit(Minecraft client, net.minecraft.client.gui.screens.Screen screen) {
		// Note: GuiButtonArmorSlots can be added here for inventory screens
		// Implementation would add armor slot buttons to EffectRenderingInventoryScreen instances
		// This is an optional UI enhancement for quick access to chiseled armor slots
		// if (screen instanceof EffectRenderingInventoryScreen) { ... }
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
			// Send packet to server to open chiseled armor GUI
			ClientPlayNetworking.send(new com.phylogeny.extrabitmanipulation.network.payload.GuiPayloads.OpenChiseledArmorGuiPayload());
		}

		if (KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_SLOTS_GUI != null &&
				KeyBindingsExtraBitManipulation.OPEN_CHISELED_ARMOR_SLOTS_GUI.consumeClick()) {
			// Send packet to server to open chiseled armor slots GUI
			ClientPlayNetworking.send(new com.phylogeny.extrabitmanipulation.network.payload.GuiPayloads.OpenInventoryGuiPayload());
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

		// Check if the held item is a bit using C&B API
		com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess api = 
				new com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess();
		mod.chiselsandbits.api.IChiselAndBitsAPI apiInstance = 
				com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess.apiInstance;
		
		if (apiInstance != null && !stack.isEmpty()) {
			try {
				if (apiInstance.getItemType(stack) == mod.chiselsandbits.api.ItemType.CHISELED_BIT) {
					// Send throw bit packet to server
					ClientPlayNetworking.send(new com.phylogeny.extrabitmanipulation.network.payload.ActionPayloads.ThrowBitPayload());
				}
			} catch (Exception e) {
				// Not a valid bit
			}
		}
	}

	/**
	 * 비트 매핑 GUI 열기
	 */
	private static void openBitMappingGui() {
		// For container screens, we need to request the server to open the menu
		// The server will then open the screen via a menu provider
		ClientPlayNetworking.send(new com.phylogeny.extrabitmanipulation.network.payload.GuiPayloads.OpenBitMappingGuiPayload());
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

		// Check if shape preview rendering is enabled
		if (!ConfigShapeRender.isRenderShapePreview())
			return;

		BlockHitResult blockHit = (BlockHitResult) hitResult;
		CompoundTag nbt = stack.getOrCreateTag();
		ItemSculptingTool tool = (ItemSculptingTool) stack.getItem();

		// Get settings from NBT
		int semiDiameter = BitToolSettingsHelper.getSemiDiameter(nbt);
		int shapeType = BitToolSettingsHelper.getShapeType(nbt, tool.isCurved());
		int direction = BitToolSettingsHelper.getDirection(nbt);
		boolean isRemoveMode = tool.removeBits();

		// Get preview colors based on mode
		ConfigShapeRenderPair colorPair = ConfigShapeRenderPair.getDefault();
		float red, green, blue;
		if (isRemoveMode) {
			red = colorPair.getColorRemoveRed();
			green = colorPair.getColorRemoveGreen();
			blue = colorPair.getColorRemoveBlue();
		} else {
			red = colorPair.getColorAddRed();
			green = colorPair.getColorAddGreen();
			blue = colorPair.getColorAddBlue();
		}
		float alpha = (float) ConfigShapeRender.getPreviewAlpha();

		// Calculate center point
		Vec3 hitPos = blockHit.getLocation();
		boolean targetBitGrid = BitToolSettingsHelper.isBitGridTargeted(nbt);
		Vec3 center;
		if (targetBitGrid) {
			// Snap to bit grid (1/16 block)
			double px = Math.floor(hitPos.x * 16) / 16.0 + 0.03125;
			double py = Math.floor(hitPos.y * 16) / 16.0 + 0.03125;
			double pz = Math.floor(hitPos.z * 16) / 16.0 + 0.03125;
			center = new Vec3(px, py, pz);
		} else {
			center = hitPos;
		}

		// Calculate radius in world units (semiDiameter is in bits, 16 bits = 1 block)
		double radius = semiDiameter / 16.0;

		// Get camera position
		Vec3 cameraPos = context.camera().getPosition();

		// Render based on shape type
		if (tool.isCurved()) {
			// Curved shapes: Sphere (0), Cylinder (1), Cone (2)
			switch (shapeType) {
				case 0: // Sphere
					RenderHelper.renderSphereOutline(context.matrixStack(), cameraPos,
							center, radius, red, green, blue, alpha, 16);
					break;
				case 1: // Cylinder
					RenderHelper.renderCylinderOutline(context.matrixStack(), cameraPos,
							center, radius, radius * 2, direction, red, green, blue, alpha, 16);
					break;
				case 2: // Cone
					// For cone, render as cylinder with tapering (simplified)
					RenderHelper.renderCylinderOutline(context.matrixStack(), cameraPos,
							center, radius, radius * 2, direction, red, green, blue, alpha, 16);
					break;
				default:
					RenderHelper.renderSphereOutline(context.matrixStack(), cameraPos,
							center, radius, red, green, blue, alpha, 16);
					break;
			}
		} else {
			// Flat shapes: Cube (3), Triangular Prism (4), Square Pyramid (5)
			// For simplicity, render all as boxes for now
			AABB box = new AABB(
					center.x - radius, center.y - radius, center.z - radius,
					center.x + radius, center.y + radius, center.z + radius);
			RenderHelper.renderBoxOutline(context.matrixStack(), cameraPos,
					box, red, green, blue, alpha);
		}
	}

	/**
	 * 모델링 도구 오버레이 렌더링
	 */
	private static void renderModelingToolOverlay(WorldRenderContext context, Player player, ItemStack stack) {
		HitResult hitResult = Minecraft.getInstance().hitResult;
		if (hitResult == null || hitResult.getType() != HitResult.Type.BLOCK)
			return;

		BlockHitResult blockHit = (BlockHitResult) hitResult;
		CompoundTag nbt = stack.getOrCreateTag();

		// Check if we have a drawn start point for area selection
		if (drawnStartPointModelingTool != null) {
			// Get camera position
			Vec3 cameraPos = context.camera().getPosition();

			// Calculate selection box from start point to current hit
			net.minecraft.core.BlockPos hitPos = blockHit.getBlockPos();
			int minX = Math.min(drawnStartPointModelingTool.getX(), hitPos.getX());
			int minY = Math.min(drawnStartPointModelingTool.getY(), hitPos.getY());
			int minZ = Math.min(drawnStartPointModelingTool.getZ(), hitPos.getZ());
			int maxX = Math.max(drawnStartPointModelingTool.getX(), hitPos.getX()) + 1;
			int maxY = Math.max(drawnStartPointModelingTool.getY(), hitPos.getY()) + 1;
			int maxZ = Math.max(drawnStartPointModelingTool.getZ(), hitPos.getZ()) + 1;

			AABB box = new AABB(minX, minY, minZ, maxX, maxY, maxZ);

			// Render selection box in blue
			RenderHelper.renderBoxOutline(context.matrixStack(), cameraPos,
					box, 0.3f, 0.6f, 1.0f, 0.8f);
			RenderHelper.renderBoxFilled(context.matrixStack(), cameraPos,
					box, 0.2f, 0.4f, 0.8f, 0.2f);
		} else {
			// Render single block highlight
			net.minecraft.core.BlockPos hitPos = blockHit.getBlockPos();
			Vec3 cameraPos = context.camera().getPosition();

			AABB box = new AABB(hitPos.getX(), hitPos.getY(), hitPos.getZ(),
					hitPos.getX() + 1, hitPos.getY() + 1, hitPos.getZ() + 1);

			// Render in green
			RenderHelper.renderBoxOutline(context.matrixStack(), cameraPos,
					box, 0.3f, 1.0f, 0.3f, 0.8f);
		}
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
		CompoundTag nbt = stack.getOrCreateTag();

		// Get wrench mode: 0 = rotate/mirror, 1 = translate
		int wrenchMode = nbt.getInt(NBTKeys.WRENCH_MODE);

		net.minecraft.core.BlockPos hitPos = blockHit.getBlockPos();
		Vec3 cameraPos = context.camera().getPosition();

		// Create box for the targeted block
		AABB box = new AABB(hitPos.getX(), hitPos.getY(), hitPos.getZ(),
				hitPos.getX() + 1, hitPos.getY() + 1, hitPos.getZ() + 1);

		// Render block highlight with mode-specific color
		float red, green, blue;
		if (wrenchMode == 0) {
			// Rotate/Mirror mode - orange
			red = 1.0f;
			green = 0.6f;
			blue = 0.2f;
		} else {
			// Translate mode - cyan
			red = 0.2f;
			green = 0.8f;
			blue = 1.0f;
		}

		RenderHelper.renderBoxOutline(context.matrixStack(), cameraPos,
				box, red, green, blue, 0.8f);

		// Add directional indicator based on clicked face
		net.minecraft.core.Direction face = blockHit.getDirection();
		Vec3 faceCenter = Vec3.atCenterOf(hitPos).add(
				face.getStepX() * 0.5, face.getStepY() * 0.5, face.getStepZ() * 0.5);

		// Render small box at face center as indicator
		double indicatorSize = 0.1;
		AABB indicatorBox = new AABB(
				faceCenter.x - indicatorSize, faceCenter.y - indicatorSize, faceCenter.z - indicatorSize,
				faceCenter.x + indicatorSize, faceCenter.y + indicatorSize, faceCenter.z + indicatorSize);

		RenderHelper.renderBoxFilled(context.matrixStack(), cameraPos,
				indicatorBox, red, green, blue, 0.6f);
	}

	/**
	 * Semi-Diameter 순환
	 */
	public static void cycleSemiDiameter(Player player, ItemStack stack, boolean forward) {
		CompoundTag nbt = stack.getOrCreateTag();
		int current = BitToolSettingsHelper.getSemiDiameter(nbt);
		int max = Configs.maxSemiDiameter * 16; // Convert blocks to bits
		int newValue;
		
		if (forward) {
			newValue = current + 1;
			if (newValue > max) newValue = 1;
		} else {
			newValue = current - 1;
			if (newValue < 1) newValue = max;
		}
		
		BitToolSettingsHelper.setSemiDiameter(player, stack, newValue);
		ClientPlayNetworking.send(new SettingPayloads.SetSemiDiameterPayload(newValue));
	}

	/**
	 * Direction 순환
	 */
	public static void cycleDirection(Player player, ItemStack stack, boolean forward) {
		CompoundTag nbt = stack.getOrCreateTag();
		int current = BitToolSettingsHelper.getDirection(nbt);
		int[] cycleArray = forward ? DIRECTION_FORWARD : DIRECTION_BACKWARD;
		int newValue = cycleArray[current % 6];
		
		BitToolSettingsHelper.setDirection(player, stack, newValue);
		ClientPlayNetworking.send(new SettingPayloads.SetDirectionPayload(
				net.minecraft.core.Direction.from3DDataValue(newValue)));
	}

	/**
	 * Shape Type 순환
	 */
	public static void cycleShapeType(Player player, ItemStack stack, Item item) {
		if (!(item instanceof ItemSculptingTool tool)) return;
		
		CompoundTag nbt = stack.getOrCreateTag();
		boolean isCurved = tool.isCurved();
		int current = BitToolSettingsHelper.getShapeType(nbt, isCurved);
		int[] cycleArray = isCurved ? SHAPE_CURVED : SHAPE_FLAT;
		
		// Cycle to next shape type
		int newValue = (current + 1) % (isCurved ? 3 : 7);
		
		BitToolSettingsHelper.setShapeType(player, stack, newValue);
		ClientPlayNetworking.send(new SettingPayloads.SetShapeTypePayload(newValue));
	}

	/**
	 * Wall Thickness 순환
	 */
	public static void cycleWallThickness(Player player, ItemStack stack, boolean forward) {
		CompoundTag nbt = stack.getOrCreateTag();
		int current = BitToolSettingsHelper.getWallThickness(nbt);
		int max = Configs.maxWallThickness;
		int newValue;
		
		if (forward) {
			newValue = current + 1;
			if (newValue > max) newValue = 1;
		} else {
			newValue = current - 1;
			if (newValue < 1) newValue = max;
		}
		
		BitToolSettingsHelper.setWallThickness(player, stack, newValue);
		ClientPlayNetworking.send(new SettingPayloads.SetWallThicknessPayload(newValue));
	}

	/**
	 * Hollow Shape 토글
	 */
	public static void toggleHollowShape(Player player, ItemStack stack, Item item) {
		CompoundTag nbt = stack.getOrCreateTag();
		boolean current = BitToolSettingsHelper.isHollowShape(nbt);
		boolean newValue = !current;
		
		BitToolSettingsHelper.setHollowShape(player, stack, newValue);
		ClientPlayNetworking.send(new SettingPayloads.SetHollowShapePayload(newValue));
	}

	/**
	 * Open Ends 토글
	 */
	public static void toggleOpenEnds(Player player, ItemStack stack) {
		CompoundTag nbt = stack.getOrCreateTag();
		boolean current = BitToolSettingsHelper.areEndsOpen(nbt);
		boolean newValue = !current;
		
		BitToolSettingsHelper.setEndsOpen(player, stack, newValue);
		ClientPlayNetworking.send(new SettingPayloads.SetEndsOpenPayload(newValue));
	}

	/**
	 * Bit Grid Targeted 토글
	 */
	public static void toggleBitGridTargeted(Player player, ItemStack stack) {
		CompoundTag nbt = stack.getOrCreateTag();
		boolean current = BitToolSettingsHelper.isBitGridTargeted(nbt);
		boolean newValue = !current;
		
		BitToolSettingsHelper.setBitGridTargeted(player, stack, newValue);
		ClientPlayNetworking.send(new SettingPayloads.SetBitGridTargetedPayload(newValue));
	}

	/**
	 * Sculpt Mode 순환
	 */
	public static void cycleSculptMode(Player player, ItemStack stack, boolean forward) {
		CompoundTag nbt = stack.getOrCreateTag();
		int current = BitToolSettingsHelper.getSculptMode(nbt);
		int maxMode = ItemSculptingTool.MODE_TITLES.length - 1;
		int newValue;
		
		if (forward) {
			newValue = current + 1;
			if (newValue > maxMode) newValue = 0;
		} else {
			newValue = current - 1;
			if (newValue < 0) newValue = maxMode;
		}
		
		BitToolSettingsHelper.setSculptMode(player, stack, newValue);
		ClientPlayNetworking.send(new SettingPayloads.SetSculptModePayload(newValue));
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