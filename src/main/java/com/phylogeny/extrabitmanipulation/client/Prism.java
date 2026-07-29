package com.phylogeny.extrabitmanipulation.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

/** Wire geometry shared by the triangular-prism and pyramid sculpting previews. */
@Environment(EnvType.CLIENT)
public final class Prism
{
	private final boolean pyramid;
	private final boolean triangular;

	public Prism(boolean pyramid, boolean triangular)
	{
		this.pyramid = pyramid;
		this.triangular = triangular;
	}

	public List<Segment> segments(float radius, boolean open)
	{
		List<Segment> result = new ArrayList<>();
		PoseStack poses = new PoseStack();
		float slope = pyramid ? radius : 0.0F;
		float triangularSlope = triangular ? radius : 0.0F;
		boolean cube = !pyramid && !triangular;

		poses.pushPose();
		poses.translate(0.0F, radius, cube ? -radius : 0.0F);
		addSquare(result, poses.last().pose(), radius, pyramid, slope, triangularSlope);
		poses.translate(0.0F, -radius * 2.0F, 0.0F);
		poses.scale(1.0F, -1.0F, 1.0F);
		addSquare(result, poses.last().pose(), radius, pyramid, slope, triangularSlope);
		poses.popPose();

		poses.mulPose(Axis.ZP.rotationDegrees(90.0F));
		poses.pushPose();
		poses.translate(0.0F, radius, cube ? -radius : 0.0F);
		if (!triangular)
			addSquare(result, poses.last().pose(), radius, pyramid, slope, 0.0F);
		poses.translate(0.0F, -radius * 2.0F, 0.0F);
		poses.scale(1.0F, -1.0F, 1.0F);
		addSquare(result, poses.last().pose(), radius, pyramid, slope, 0.0F);
		poses.popPose();

		poses.mulPose(Axis.XP.rotationDegrees(90.0F));
		if (cube || !open)
		{
			poses.pushPose();
			poses.translate(0.0F, cube ? radius : radius * 2.0F, -radius);
			addSquare(result, poses.last().pose(), radius, false, triangular ? radius : 0.0F, 0.0F);
			poses.popPose();
		}
		if (cube || !pyramid && !open)
		{
			poses.pushPose();
			poses.translate(0.0F, cube ? -radius : 0.0F, -radius);
			addSquare(result, poses.last().pose(), radius, false, triangular ? radius : 0.0F, 0.0F);
			poses.popPose();
		}
		return List.copyOf(result);
	}

	public void draw(PoseStack poses, VertexConsumer vertices, float radius, boolean open,
			int color, float lineWidth)
	{
		for (Segment segment : segments(radius, open))
		{
			Vector3f normal = new Vector3f(segment.to()).sub(segment.from()).normalize();
			vertices.addVertex(poses.last(), segment.from()).setColor(color)
					.setNormal(poses.last(), normal).setLineWidth(lineWidth);
			vertices.addVertex(poses.last(), segment.to()).setColor(color)
					.setNormal(poses.last(), normal).setLineWidth(lineWidth);
		}
	}

	private void addSquare(List<Segment> result, Matrix4fc transform, float radius,
			boolean slanted, float slope, float triangularSlope)
	{
		float height = radius * 2.0F;
		float increment = height / 15.0F;
		float ratio = radius / height * 4.0F;
		float halfRadius = -radius * 0.5F;
		for (int index = 0; index <= 15; index++)
		{
			float x = index * increment - radius;
			float y = triangularSlope > 0.0F ? halfRadius + x / ratio : 0.0F;
			add(result, transform, slope > 0.0F ? 0.0F : x, slanted ? -slope : y, 0.0F,
					x, y, height);
		}
		for (int index = 0; index <= 15; index++)
		{
			float z = index * increment;
			float x = slope == 0.0F ? radius : z / ratio;
			float y = slanted ? z / ratio - radius : 0.0F;
			float triangularOffset = triangularSlope;
			if (pyramid && triangularSlope > 0.0F)
				triangularOffset *= z / height;
			add(result, transform, -x, y - triangularOffset, z, x, y, z);
		}
	}

	private static void add(List<Segment> result, Matrix4fc transform,
			float x1, float y1, float z1, float x2, float y2, float z2)
	{
		Vector3f from = transform.transformPosition(new Vector3f(x1, y1, z1));
		Vector3f to = transform.transformPosition(new Vector3f(x2, y2, z2));
		if (from.distanceSquared(to) > 1.0E-12F)
			result.add(new Segment(from, to));
	}

	public record Segment(Vector3f from, Vector3f to) {}
}
