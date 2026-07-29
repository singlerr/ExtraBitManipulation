package com.phylogeny.extrabitmanipulation.client.render;

import com.phylogeny.extrabitmanipulation.client.ClientHelper;
import com.phylogeny.extrabitmanipulation.mixin.client.GuiRenderStateAccessor;
import com.phylogeny.extrabitmanipulation.mixin.client.ItemStackRenderStateAccessor;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.item.TrackingItemStackRenderState;
import net.minecraft.client.renderer.state.gui.GuiItemRenderState;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.resources.model.cuboid.ItemTransform;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix3x2f;
import org.joml.Vector3f;

/**
 * Extracts a block/item preview into the 26.2 GUI render state.
 *
 * <p>The old implementation rendered baked quads immediately with OpenGL. Item model extraction
 * now already handles ordinary baked models, special renderers, tints and foil layers, so this
 * adapter only applies the legacy preview rotation/scale and submits a {@link GuiItemRenderState}.
 */
@Environment(EnvType.CLIENT)
public final class RenderState
{
	private RenderState() {}

	public static void renderStateIntoGUI(GuiGraphicsExtractor graphics, BlockState state, int x, int y)
	{
		renderItemIntoGUI(graphics, new ItemStack(state.getBlock()), x, y, 0.0F, 0.0F, -1.0F);
	}

	/** Legacy call shape for screens that append directly to Minecraft's active GUI state. */
	public static void renderStateIntoGUI(BlockState state, int x, int y)
	{
		renderItemIntoGUI(new ItemStack(state.getBlock()), x, y, 0.0F, 0.0F, -1.0F);
	}

	public static TrackingItemStackRenderState getItemModelWithOverrides(ItemStack stack)
	{
		TrackingItemStackRenderState renderState = new TrackingItemStackRenderState();
		Minecraft minecraft = Minecraft.getInstance();
		ClientHelper.getItemModelResolver().updateForTopItem(renderState, stack,
				ItemDisplayContext.NONE, minecraft.level, minecraft.player, 0);
		return renderState;
	}

	public static void renderStateModelIntoGUI(GuiGraphicsExtractor graphics, BlockState state,
			ItemStack stack, boolean renderAsSpecialModel, int x, int y,
			float angleX, float angleY, float scale)
	{
		ItemStack preview = stack.isEmpty() ? new ItemStack(state.getBlock()) : stack;
		renderItemIntoGUI(graphics, preview, x, y, angleX, angleY, scale);
	}

	public static void renderStateModelIntoGUI(BlockState state, ItemStack stack,
			boolean renderAsSpecialModel, int x, int y, float angleX, float angleY, float scale)
	{
		ItemStack preview = stack.isEmpty() ? new ItemStack(state.getBlock()) : stack;
		renderItemIntoGUI(preview, x, y, angleX, angleY, scale);
	}

	public static void renderItemIntoGUI(GuiGraphicsExtractor graphics, ItemStack stack,
			int x, int y, float angleX, float angleY, float scale)
	{
		TrackingItemStackRenderState renderState = prepare(stack, angleX, angleY, scale);
		if (renderState.isEmpty())
			return;

		graphics.pose().pushMatrix();
		graphics.pose().translate(x + 8.0F, y + 8.0F);
		graphics.guiRenderState.addItem(new GuiItemRenderState(new Matrix3x2f(graphics.pose()),
				renderState, -8, -8, graphics.scissorStack.peek()));
		graphics.pose().popMatrix();
	}

	/** Legacy immediate-style adapter backed by the active extracted GUI state. */
	public static void renderItemIntoGUI(ItemStack stack, int x, int y,
			float angleX, float angleY, float scale)
	{
		TrackingItemStackRenderState renderState = prepare(stack, angleX, angleY, scale);
		if (renderState.isEmpty())
			return;

		Matrix3x2f pose = new Matrix3x2f().translate(x + 8.0F, y + 8.0F);
		guiRenderState().addItem(new GuiItemRenderState(pose, renderState, -8, -8, null));
	}

	private static TrackingItemStackRenderState prepare(ItemStack stack,
			float angleX, float angleY, float requestedScale)
	{
		TrackingItemStackRenderState renderState = getItemModelWithOverrides(stack);
		if (renderState.isEmpty())
			return renderState;

		float scale = requestedScale < 0.0F ? automaticScale(renderState) : requestedScale;
		ItemTransform transform = new ItemTransform(new Vector3f(angleX, angleY, 0.0F),
				new Vector3f(), new Vector3f(scale));
		ItemStackRenderStateAccessor accessor = (ItemStackRenderStateAccessor) (Object) renderState;
		for (int layer = 0; layer < accessor.extrabitmanipulation$getActiveLayerCount(); layer++)
			accessor.extrabitmanipulation$getLayers()[layer].setItemTransform(transform);
		return renderState;
	}

	private static float automaticScale(TrackingItemStackRenderState renderState)
	{
		AABB bounds = renderState.getModelBoundingBox();
		double size = Math.max(bounds.getXsize(), Math.max(bounds.getYsize(), bounds.getZsize()));
		return size > 0.0D && Double.isFinite(size) ? (float) Math.min(1.0D, 1.0D / size) : 1.0F;
	}

	private static GuiRenderState guiRenderState()
	{
		return ((GuiRenderStateAccessor) Minecraft.getInstance().gui)
				.extrabitmanipulation$getGuiRenderState();
	}
}
