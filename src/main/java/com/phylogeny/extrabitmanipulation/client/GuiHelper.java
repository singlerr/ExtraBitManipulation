package com.phylogeny.extrabitmanipulation.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.MutableTriple;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Matrix4f;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.opengl.GL11;

/**
 * GuiHelper - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * GUI 관련 유틸리티 메서드
 */
@Environment(EnvType.CLIENT)
public class GuiHelper {

	private static Minecraft getMinecraft() {
		return Minecraft.getInstance();
	}

	/**
	 * GL Scissor 활성화
	 */
	public static void glScissor(int x, int y, int width, int height) {
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		double scaleFactor = getMinecraft().getWindow().getGuiScale();
		int windowHeight = getMinecraft().getWindow().getHeight();
		GL11.glScissor(
				(int) (x * scaleFactor),
				(int) (windowHeight - (y + height) * scaleFactor),
				(int) (width * scaleFactor),
				(int) (height * scaleFactor));
	}

	/**
	 * GL Scissor 비활성화
	 */
	public static void glScissorDisable() {
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
	}

	/**
	 * GUI 스케일 팩터 가져오기
	 */
	public static double getScaleFactor() {
		return getMinecraft().getWindow().getGuiScale();
	}

	/**
	 * GUI 스케일 팩터 가져오기 (int 버전)
	 */
	public static int getScaleFactorInt() {
		return (int) getMinecraft().getWindow().getGuiScale();
	}

	/**
	 * 현재 열린 Screen 가져오기
	 */
	public static Screen getOpenGui() {
		return getMinecraft().screen;
	}

	/**
	 * 커서가 박스 안에 있는지 확인
	 */
	public static boolean isCursorInsideBox(AABB box, int mouseX, int mouseY) {
		return box.inflate(1).contains(new Vec3(mouseX, mouseY, 0));
	}

	/**
	 * 사각형 그리기
	 */
	public static void drawRect(GuiGraphics graphics, double left, double top, double right, double bottom, int color) {
		graphics.fill((int) left, (int) top, (int) right, (int) bottom, color);
	}

	/**
	 * 텍스처 사각형 그리기
	 */
	public static void drawTexturedRect(double left, double top, double right, double bottom) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionTexShader);

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder buffer = tesselator.getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		buffer.vertex(left, top, 0).uv(0, 0).endVertex();
		buffer.vertex(left, bottom, 0).uv(0, 1).endVertex();
		buffer.vertex(right, bottom, 0).uv(1, 1).endVertex();
		buffer.vertex(right, top, 0).uv(1, 0).endVertex();
		tesselator.end();

		RenderSystem.disableBlend();
	}

	/**
	 * 텍스처 사각형 그리기 (GuiGraphics 버전)
	 */
	public static void drawTexturedRect(GuiGraphics graphics, double left, double top, double right, double bottom) {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.setShader(GameRenderer::getPositionTexShader);

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder buffer = tesselator.getBuilder();
		buffer.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		buffer.vertex(left, top, 0).uv(0, 0).endVertex();
		buffer.vertex(left, bottom, 0).uv(0, 1).endVertex();
		buffer.vertex(right, bottom, 0).uv(1, 1).endVertex();
		buffer.vertex(right, top, 0).uv(1, 0).endVertex();
		tesselator.end();

		RenderSystem.disableBlend();
	}

	/**
	 * 텍스처 사각형 그리기 (int 파라미터 오버로드)
	 */
	public static void drawTexturedRect(GuiGraphics graphics, int left, double top, int right, double bottom) {
		drawTexturedRect(graphics, (double) left, top, (double) right, bottom);
	}

	/**
	 * 버튼들의 호버 텍스트 그리기
	 */
	public static void drawHoveringTextForButtons(GuiGraphics graphics, Screen screen,
			net.minecraft.client.gui.Font font, int mouseX, int mouseY) {
		// Iterate through screen's renderables to find buttons and render tooltips
		// This is a simplified version - actual implementation depends on button types
	}

	/**
	 * 스케일 변경
	 */
	public static Pair<Float, Boolean> changeScale(float scale, float amount, float max) {
		amount *= scale;
		float previewStackInitialScale = scale;
		scale += amount;
		if (scale < 0.1f) {
			scale = 0.1F;
			return new ImmutablePair<>(previewStackInitialScale, true);
		}
		if (scale > max) {
			scale = max;
			return new ImmutablePair<>(previewStackInitialScale, true);
		}
		return new ImmutablePair<>(scale, false);
	}

	/**
	 * 객체 드래그 처리
	 */
	public static Triple<Vec3, Vec3, Float> dragObject(int clickedMouseButton, float deltaX, float deltaY,
			Vec3 translationInitialVec, Vec3 rotationVec, float scale, float scaleMax,
			float rotationMultiplierX, float rotationMultiplierY, boolean affectRotation) {

		MutableTriple<Vec3, Vec3, Float> triple = new MutableTriple<>(translationInitialVec, rotationVec, scale);

		if (clickedMouseButton == 0) {
			if (Screen.hasShiftDown() || Screen.hasControlDown()) {
				triple.setRight(changeScale(scale, deltaY * 0.05F, scaleMax).getLeft());
			} else if (affectRotation) {
				double angleX = rotationVec.x - (deltaY / scale) * rotationMultiplierX;
				double angleY = rotationVec.y - (deltaX / scale) * rotationMultiplierY;
				if (angleX < -90 || angleX > 90) {
					angleX = 90 * (angleX > 0 ? 1 : -1);
				}
				triple.setMiddle(new Vec3(angleX, angleY, 0));
			}
		} else if (clickedMouseButton == 1) {
			triple.setLeft(new Vec3(translationInitialVec.x - deltaX, translationInitialVec.y - deltaY, 0));
		}
		return triple;
	}

	/**
	 * 마우스 휠로 객체 스케일 조정
	 */
	public static Pair<Vec3, Float> scaleObjectWithMouseWheel(Screen screen, AABB box,
			Vec3 translationVec, float scale, float scaleMax, float yOffset, double scrollDelta) {

		MutablePair<Vec3, Float> pair = new MutablePair<>(translationVec, scale);
		if (scrollDelta == 0) {
			return pair;
		}

		Minecraft mc = Minecraft.getInstance();
		double mouseX = mc.mouseHandler.xpos() * screen.width / mc.getWindow().getWidth();
		double mouseY = screen.height - mc.mouseHandler.ypos() * screen.height / mc.getWindow().getHeight() - 1;

		if (!isCursorInsideBox(box, (int) mouseX, (int) mouseY)) {
			return pair;
		}

		float amount = (float) scrollDelta;
		Pair<Float, Boolean> scaleNew = changeScale(scale, amount * 0.005F, scaleMax);
		if (scaleNew.getRight()) {
			return pair;
		}

		pair.setRight(scaleNew.getLeft());
		float x = (float) (mouseX - (translationVec.x + (box.maxX + box.minX) * 0.5));
		float y = (float) (mouseY - (translationVec.y + yOffset + (box.maxY + box.minY) * 0.5));
		float offset = (amount / -30) * 0.15F;
		pair.setLeft(translationVec.add(x * offset, y * offset, 0));
		return pair;
	}

	/**
	 * Shift 키가 눌려있는지 확인
	 */
	public static boolean isShiftKeyDown() {
		return Screen.hasShiftDown();
	}

	/**
	 * Ctrl 키가 눌려있는지 확인
	 */
	public static boolean isCtrlKeyDown() {
		return Screen.hasControlDown();
	}

	/**
	 * Alt 키가 눌려있는지 확인
	 */
	public static boolean isAltKeyDown() {
		return Screen.hasAltDown();
	}
}