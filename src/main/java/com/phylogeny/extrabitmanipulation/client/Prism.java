package com.phylogeny.extrabitmanipulation.client;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

/**
 * Prism - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 프리즘/피라미드 도형 렌더링
 */
@Environment(EnvType.CLIENT)
public class Prism {
	private boolean isPyramid;
	private boolean isTriangular;

	public Prism(boolean isPyramid, boolean isTriangular) {
		this.isPyramid = isPyramid;
		this.isTriangular = isTriangular;
	}

	/**
	 * 프리즘/피라미드 그리기
	 */
	public void draw(PoseStack poseStack, float radius, boolean isOpen) {
		float slope = isPyramid ? radius : 0;
		float slope2 = isTriangular ? radius : 0;
		boolean isCube = !isPyramid && !isTriangular;

		Matrix4f matrix = poseStack.last().pose();

		poseStack.pushPose();
		poseStack.translate(0, radius, isCube ? -radius : 0);
		drawSquare(matrix, radius, isPyramid, slope, slope2);
		poseStack.translate(0, -radius * 2, 0);
		poseStack.scale(1, -1, 1);
		matrix = poseStack.last().pose();
		drawSquare(matrix, radius, isPyramid, slope, slope2);
		poseStack.popPose();

		poseStack.pushPose();
		poseStack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(90));
		matrix = poseStack.last().pose();

		poseStack.pushPose();
		poseStack.translate(0, radius, isCube ? -radius : 0);
		matrix = poseStack.last().pose();
		if (!isTriangular) {
			drawSquare(matrix, radius, isPyramid, slope, 0);
		}
		poseStack.translate(0, -radius * 2, 0);
		poseStack.scale(1, -1, 1);
		matrix = poseStack.last().pose();
		drawSquare(matrix, radius, isPyramid, slope, 0);
		poseStack.popPose();

		poseStack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(90));
		matrix = poseStack.last().pose();

		if (isCube || !isOpen) {
			poseStack.pushPose();
			poseStack.translate(0, isCube ? radius : radius * 2, -radius);
			matrix = poseStack.last().pose();
			drawSquare(matrix, radius, false, isTriangular ? radius : 0, 0);
			poseStack.popPose();
		}

		if (isCube || (!isPyramid && !isOpen)) {
			poseStack.pushPose();
			poseStack.translate(0, isCube ? -radius : 0, -radius);
			matrix = poseStack.last().pose();
			drawSquare(matrix, radius, false, isTriangular ? radius : 0, 0);
			poseStack.popPose();
		}
		poseStack.popPose();
	}

	/**
	 * 사각형 면 그리기
	 */
	private void drawSquare(Matrix4f matrix, float radius, boolean isSlanted, float slope, float slope2) {
		float height = radius * 2;
		float inc = height / 15;
		float ratio = (radius / height) * 4F;
		float halfRadius = -radius * 0.5F;

		Tesselator tesselator = Tesselator.getInstance();
		BufferBuilder buffer = tesselator.getBuilder();

		buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION);
		for (int i = 0; i <= 15; i++) {
			float x = i * inc - radius;
			float y = slope2 > 0 ? halfRadius + x / ratio : 0;
			float x1 = slope > 0 ? 0 : x;
			float y1 = isSlanted ? -slope : y;

			buffer.vertex(matrix, x1, y1, 0).endVertex();
			buffer.vertex(matrix, x, y, height).endVertex();
		}
		tesselator.end();

		buffer.begin(VertexFormat.Mode.DEBUG_LINES, DefaultVertexFormat.POSITION);
		for (int i = 0; i <= 15; i++) {
			float z = i * inc;
			float x = z / ratio;
			float y = isSlanted ? x - radius : 0;
			if (slope == 0) {
				x = radius;
			}

			float s = slope2;
			if (isPyramid && slope2 > 0) {
				s *= (z / height);
			}

			buffer.vertex(matrix, -x, y - s, z).endVertex();
			buffer.vertex(matrix, x, y, z).endVertex();
		}
		tesselator.end();
	}

	/**
	 * 레거시 draw 메서드 (PoseStack 없이)
	 */
	public void draw(float radius, boolean isOpen) {
		float slope = isPyramid ? radius : 0;
		float slope2 = isTriangular ? radius : 0;
		boolean isCube = !isPyramid && !isTriangular;

		GL11.glPushMatrix();
		GL11.glTranslatef(0, radius, isCube ? -radius : 0);
		drawSquareLegacy(radius, isPyramid, slope, slope2);
		GL11.glTranslatef(0, -radius * 2, 0);
		GL11.glScalef(1, -1, 1);
		drawSquareLegacy(radius, isPyramid, slope, slope2);
		GL11.glPopMatrix();

		GL11.glRotatef(90, 0, 0, 1);

		GL11.glPushMatrix();
		GL11.glTranslatef(0, radius, isCube ? -radius : 0);
		if (!isTriangular) {
			drawSquareLegacy(radius, isPyramid, slope, 0);
		}
		GL11.glTranslatef(0, -radius * 2, 0);
		GL11.glScalef(1, -1, 1);
		drawSquareLegacy(radius, isPyramid, slope, 0);
		GL11.glPopMatrix();

		GL11.glRotatef(90, 1, 0, 0);

		if (isCube || !isOpen) {
			GL11.glPushMatrix();
			GL11.glTranslatef(0, isCube ? radius : radius * 2, -radius);
			drawSquareLegacy(radius, false, isTriangular ? radius : 0, 0);
			GL11.glPopMatrix();
		}

		if (isCube || (!isPyramid && !isOpen)) {
			GL11.glPushMatrix();
			GL11.glTranslatef(0, isCube ? -radius : 0, -radius);
			drawSquareLegacy(radius, false, isTriangular ? radius : 0, 0);
			GL11.glPopMatrix();
		}
	}

	private void drawSquareLegacy(float radius, boolean isSlanted, float slope, float slope2) {
		float height = radius * 2;
		float inc = height / 15;
		float ratio = (radius / height) * 4F;
		float halfRadius = -radius * 0.5F;

		GL11.glBegin(GL11.GL_LINES);
		for (int i = 0; i <= 15; i++) {
			float x = i * inc - radius;
			float y = slope2 > 0 ? halfRadius + x / ratio : 0;
			GL11.glVertex3f(slope > 0 ? 0 : x, isSlanted ? -slope : y, 0);
			GL11.glVertex3f(x, y, height);
		}
		GL11.glEnd();

		GL11.glBegin(GL11.GL_LINES);
		for (int i = 0; i <= 15; i++) {
			float z = i * inc;
			float x = z / ratio;
			float y = isSlanted ? x - radius : 0;
			if (slope == 0) {
				x = radius;
			}

			float s = slope2;
			if (isPyramid && slope2 > 0) {
				s *= (z / height);
			}

			GL11.glVertex3f(-x, y - s, z);
			GL11.glVertex3f(x, y, z);
		}
		GL11.glEnd();
	}
}