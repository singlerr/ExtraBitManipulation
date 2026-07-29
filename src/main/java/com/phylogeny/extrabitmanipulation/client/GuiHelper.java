package com.phylogeny.extrabitmanipulation.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.phylogeny.extrabitmanipulation.client.gui.button.GuiButtonBase;
import com.phylogeny.extrabitmanipulation.mixin.client.GuiRenderStateAccessor;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.BlitRenderState;
import net.minecraft.client.renderer.state.gui.ColoredRectangleRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.MutablePair;
import org.apache.commons.lang3.tuple.MutableTriple;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.commons.lang3.tuple.Triple;
import org.joml.Matrix3x2f;

@Environment(EnvType.CLIENT)
public final class GuiHelper
{
	private static double pendingScroll;

	private GuiHelper() {}

	private static Minecraft minecraft()
	{
		return Minecraft.getInstance();
	}

	public static void glScissor(int x, int y, int width, int height)
	{
		int scale = getScaleFactor();
		int windowHeight = minecraft().getWindow().getHeight();
		RenderSystem.enableScissorForRenderTypeDraws(
				x * scale, windowHeight - (y + height) * scale, width * scale, height * scale);
	}

	public static void glScissorDisable()
	{
		RenderSystem.disableScissorForRenderTypeDraws();
	}

	public static int getScaleFactor()
	{
		return minecraft().getWindow().getGuiScale();
	}

	public static Screen getOpenGui()
	{
		return minecraft().gui.screen();
	}

	public static boolean isCursorInsideBox(AABB box, int mouseX, int mouseY)
	{
		return box.inflate(1.0D).contains(mouseX, mouseY, 0.0D);
	}

	public static void drawRect(GuiGraphicsExtractor graphics,
			double left, double top, double right, double bottom, int color)
	{
		graphics.fill((int) left, (int) top, (int) right, (int) bottom, color);
	}

	/** Legacy immediate-style adapter; it appends to the current 26.2 GUI render state. */
	public static void drawRect(double left, double top, double right, double bottom, int color)
	{
		guiRenderState().addGuiElement(new ColoredRectangleRenderState(
				RenderPipelines.GUI, TextureSetup.noTexture(), new Matrix3x2f(),
				(int) left, (int) top, (int) right, (int) bottom, color, color, null));
	}

	public static void drawTexturedRect(GuiGraphicsExtractor graphics,
			double left, double top, double right, double bottom)
	{
		Identifier texture = requireBoundTexture();
		graphics.blit(RenderPipelines.GUI_TEXTURED, texture, (int) left, (int) top,
				0.0F, 0.0F, (int) (right - left), (int) (bottom - top), 1, 1, 1, 1);
	}

	/** Legacy bind-then-draw adapter backed by a BlitRenderState rather than GL state. */
	public static void drawTexturedRect(double left, double top, double right, double bottom)
	{
		AbstractTexture texture = minecraft().getTextureManager().getTexture(requireBoundTexture());
		TextureSetup setup = TextureSetup.singleTexture(texture.getTextureView(), texture.getSampler());
		guiRenderState().addGuiElement(new BlitRenderState(RenderPipelines.GUI_TEXTURED, setup,
				new Matrix3x2f(), (int) left, (int) top, (int) right, (int) bottom,
				0.0F, 1.0F, 0.0F, 1.0F, 0xFFFFFFFF, null));
	}

	public static void drawHoveringTextForButtons(GuiGraphicsExtractor graphics,
			List<? extends AbstractWidget> buttons, int mouseX, int mouseY)
	{
		for (AbstractWidget button : buttons)
		{
			if (button instanceof GuiButtonBase base && button.visible && button.isHovered())
			{
				List<Component> text = base.getHoverText().stream()
						.map(line -> (Component) Component.literal(line)).toList();
				if (!text.isEmpty())
					graphics.setComponentTooltipForNextFrame(minecraft().font, text, mouseX, mouseY);
				return;
			}
		}
	}

	public static Pair<Float, Boolean> changeScale(float scale, float amount, float max)
	{
		amount *= scale;
		float initial = scale;
		scale += amount;
		if (scale < 0.1F || scale > max)
			return new ImmutablePair<>(initial, true);
		return new ImmutablePair<>(scale, false);
	}

	public static Triple<Vec3, Vec3, Float> dragObject(int clickedMouseButton, float deltaX, float deltaY,
			Vec3 translationInitialVec, Vec3 rotationVec, float scale, float scaleMax,
			float rotationMultiplierX, float rotationMultiplierY, boolean affectRotation)
	{
		MutableTriple<Vec3, Vec3, Float> result =
				new MutableTriple<>(translationInitialVec, rotationVec, scale);
		if (clickedMouseButton == 0)
		{
			if (minecraft().hasShiftDown() || minecraft().hasControlDown())
			{
				result.setRight(changeScale(scale, deltaY * 0.05F, scaleMax).getLeft());
			}
			else if (affectRotation)
			{
				double angleX = rotationVec.x - deltaY / scale * rotationMultiplierX;
				double angleY = rotationVec.y - deltaX / scale * rotationMultiplierY;
				angleX = Math.clamp(angleX, -90.0D, 90.0D);
				result.setMiddle(new Vec3(angleX, angleY, 0.0D));
			}
		}
		else if (clickedMouseButton == 1)
		{
			result.setLeft(new Vec3(
					translationInitialVec.x - deltaX, translationInitialVec.y - deltaY, 0.0D));
		}
		return result;
	}

	public static Pair<Vec3, Float> scaleObjectWithMouseWheel(Screen screen, AABB box,
			Vec3 translationVec, float scale, float scaleMax, float yOffset)
	{
		return scaleObjectWithMouseWheel(screen, box, translationVec, scale, scaleMax, yOffset,
				consumeScroll());
	}

	public static Pair<Vec3, Float> scaleObjectWithMouseWheel(Screen screen, AABB box,
			Vec3 translationVec, float scale, float scaleMax, float yOffset, double scrollDelta)
	{
		MutablePair<Vec3, Float> result = new MutablePair<>(translationVec, scale);
		if (scrollDelta == 0.0D)
			return result;

		double mouseX = minecraft().mouseHandler.getScaledXPos(minecraft().getWindow());
		double mouseY = minecraft().mouseHandler.getScaledYPos(minecraft().getWindow());
		if (!isCursorInsideBox(box, (int) mouseX, (int) mouseY))
			return result;

		float amount = (float) scrollDelta;
		Pair<Float, Boolean> changed = changeScale(scale, amount * 0.005F, scaleMax);
		if (changed.getRight())
			return result;

		result.setRight(changed.getLeft());
		float x = (float) (mouseX - (translationVec.x + (box.maxX + box.minX) * 0.5D));
		float y = (float) (mouseY - (translationVec.y + yOffset + (box.maxY + box.minY) * 0.5D));
		float offset = amount / -30.0F * 0.15F;
		result.setLeft(translationVec.add(x * offset, y * offset, 0.0D));
		return result;
	}

	public static void recordScroll(double amount)
	{
		pendingScroll += amount;
	}

	private static double consumeScroll()
	{
		double amount = pendingScroll;
		pendingScroll = 0.0D;
		return amount;
	}

	private static Identifier requireBoundTexture()
	{
		Identifier texture = ClientHelper.getBoundTexture();
		if (texture == null)
			throw new IllegalStateException("drawTexturedRect called before ClientHelper.bindTexture");
		return texture;
	}

	private static GuiRenderState guiRenderState()
	{
		return ((GuiRenderStateAccessor) minecraft().gui).extrabitmanipulation$getGuiRenderState();
	}
}
