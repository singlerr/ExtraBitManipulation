package com.phylogeny.extrabitmanipulation.armor.model.vanilla;

import com.phylogeny.extrabitmanipulation.init.ModelRegistration.ArmorModelRenderMode;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** The original EBM worn-armor shell, rebuilt with the native 26.2 model API. */
public final class ChiseledArmorShellModel
{
	private static final float ANGLE_90 = (float)Math.toRadians(90.0D);
	private static final float ANGLE_180 = (float)Math.toRadians(180.0D);
	private static final float ANGLE_270 = (float)Math.toRadians(270.0D);
	private static float cachedScale = Float.NaN;
	private static float cachedRightScale = Float.NaN;
	private static Parts cached;

	private ChiseledArmorShellModel() {}

	public static Parts get(float scale, float rightLegOrFootExtra)
	{
		float rightScale = scale + rightLegOrFootExtra;
		if (cached == null || Float.floatToIntBits(scale) != Float.floatToIntBits(cachedScale)
				|| Float.floatToIntBits(rightScale) != Float.floatToIntBits(cachedRightScale))
		{
			cachedScale = scale;
			cachedRightScale = rightScale;
			cached = create(scale, rightScale);
		}
		return cached;
	}

	public static boolean shouldRender(ArmorModelRenderMode mode, boolean hasChiseledContents)
	{
		return mode == ArmorModelRenderMode.ALWAYS
				|| (mode == null || mode == ArmorModelRenderMode.IF_EMPTY) && !hasChiseledContents;
	}

	private static Parts create(float scale, float rightScale)
	{
		CubeDeformation normal = new CubeDeformation(scale);
		CubeDeformation right = new CubeDeformation(rightScale);
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();

		PartDefinition head = root.addOrReplaceChild("head",
				CubeListBuilder.create().texOffs(0, 0).addBox(-5.0F, -9.0F, -5.0F, 10.0F, 1.0F, 10.0F, normal),
				PartPose.ZERO);
		add(head, "front_1", 44, 0, -5, -8, -4, 1, 3, 9, normal,
				PartPose.rotation(0.0F, ANGLE_270, 0.0F));
		add(head, "front_2", 0, 0, 0, 0, 0, 2, 2, 1, normal,
				PartPose.offset(-1.0F, -5.0F, -5.0F));
		add(head, "back_1", 44, 0, -5, -8, -4, 1, 3, 9, normal,
				PartPose.rotation(0.0F, ANGLE_90, 0.0F));
		add(head, "back_2", 31, 0, 0, 0, 0, 10, 3, 1, normal,
				PartPose.offset(-5.0F, -5.0F, 4.0F));
		add(head, "back_3", 0, 4, 0, 0, 0, 4, 1, 1, normal,
				PartPose.offset(-2.0F, -2.0F, 4.0F));
		add(head, "right_1", 44, 0, -5, -8, -4, 1, 3, 9, normal, PartPose.ZERO);
		add(head, "right_2", 0, 12, 0, 0, 0, 1, 1, 5, normal,
				PartPose.offset(4.0F, -5.0F, -5.0F));
		add(head, "right_3", 26, 12, 0, 0, 0, 1, 2, 4, normal,
				PartPose.offset(4.0F, -5.0F, 0.0F));
		add(head, "left_1", 44, 0, -5, -8, -4, 1, 3, 9, normal,
				PartPose.rotation(0.0F, ANGLE_180, 0.0F));
		add(head, "left_2", 13, 12, 0, 0, 0, 1, 1, 5, normal,
				PartPose.offset(-5.0F, -5.0F, -5.0F));
		add(head, "left_3", 37, 12, 0, 0, 0, 1, 2, 4, normal,
				PartPose.offset(-5.0F, -5.0F, 0.0F));

		CubeListBuilder bodyCubes = CubeListBuilder.create()
				.texOffs(64, 52).addBox(-5, -1, 2, 10, 11, 1, normal)
				.texOffs(64, 30).addBox(-5, 4, -2, 1, 6, 4, normal)
				.texOffs(75, 30).addBox(4, 4, -2, 1, 6, 4, normal)
				.texOffs(68, 12).addBox(-4, 10, 2, 8, 1, 1, normal)
				.texOffs(68, 23).addBox(-5, -1, -3, 3, 1, 5, normal)
				.texOffs(68, 16).addBox(2, -1, -3, 3, 1, 5, normal)
				.texOffs(64, 41).addBox(-5, 1, -3, 10, 9, 1, normal)
				.texOffs(68, 9).addBox(-4, 10, -3, 8, 1, 1, normal)
				.texOffs(68, 6).addBox(-3, 11, -3, 6, 1, 1, normal)
				.texOffs(68, 3).addBox(-5, 0, -3, 4, 1, 1, normal)
				.texOffs(68, 0).addBox(1, 0, -3, 4, 1, 1, normal);
		root.addOrReplaceChild("body", bodyCubes, PartPose.ZERO);

		PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		add(rightArm, "top", 0, 22, -7, -11, -3, 6, 1, 6, normal,
				PartPose.offsetAndRotation(-5, 8, 0, 0, ANGLE_180, 0));
		add(rightArm, "front_1", 25, 23, 6, -2, -3, 3, 5, 1, normal,
				PartPose.offsetAndRotation(5, 0, 0, 0, ANGLE_180, 0));
		add(rightArm, "front_2", 43, 25, 3, -2, -3, 3, 3, 1, normal,
				PartPose.offsetAndRotation(5, 0, 0, 0, ANGLE_180, 0));
		add(rightArm, "back_1", 34, 31, 6, -2, 2, 3, 5, 1, normal,
				PartPose.offsetAndRotation(5, 0, 0, 0, ANGLE_180, 0));
		add(rightArm, "back_2", 52, 25, 3, -2, 2, 3, 3, 1, normal,
				PartPose.offsetAndRotation(5, 0, 0, 0, ANGLE_180, 0));
		add(rightArm, "side", 49, 40, 10, -3, -3, 1, 6, 6, normal,
				PartPose.offsetAndRotation(7, 0, 0, 0, ANGLE_180, 0));

		PartDefinition leftArm = root.addOrReplaceChild("left_arm",
				CubeListBuilder.create().texOffs(0, 30).addBox(-2, -3, -3, 6, 1, 6, normal), PartPose.ZERO);
		add(leftArm, "front_1", 25, 31, -4, -4, -3, 3, 5, 1, normal, PartPose.offset(5, 2, 0));
		add(leftArm, "front_2", 43, 33, -7, -4, -3, 3, 3, 1, normal, PartPose.offset(5, 2, 0));
		add(leftArm, "back_1", 34, 23, -4, -4, 2, 3, 5, 1, normal, PartPose.offset(5, 2, 0));
		add(leftArm, "back_2", 52, 33, -7, -4, 2, 3, 3, 1, normal, PartPose.offset(5, 2, 0));
		add(leftArm, "side", 49, 40, -4, -5, -3, 1, 6, 6, normal, PartPose.offset(7, 2, 0));

		root.addOrReplaceChild("pelvis",
				CubeListBuilder.create().texOffs(0, 45).addBox(-4, 7, -2, 8, 5, 4, normal), PartPose.ZERO);
		root.addOrReplaceChild("right_leg",
				CubeListBuilder.create().texOffs(25, 40).addBox(-2, 0, -2, 4, 10, 4, right), PartPose.ZERO);
		root.addOrReplaceChild("left_leg",
				CubeListBuilder.create().texOffs(25, 40).addBox(-2, 0, -2, 4, 10, 4, normal), PartPose.ZERO);

		PartDefinition rightBoot = root.addOrReplaceChild("right_boot",
				CubeListBuilder.create().texOffs(16, 57).addBox(-3, 11, -3, 6, 1, 6, right), PartPose.ZERO);
		add(rightBoot, "front", 0, 57, 0, -6, -3, 5, 5, 1, right, PartPose.offset(-1.9F, 12, 0));
		add(rightBoot, "back", 0, 57, -4, -6, -3, 5, 5, 1, right,
				PartPose.offsetAndRotation(-1.9F, 12, 0, 0, ANGLE_180, 0));
		add(rightBoot, "side_1", 0, 57, -2, -6, -1, 5, 5, 1, right,
				PartPose.offsetAndRotation(-1.9F, 12, 0, 0, ANGLE_90, 0));
		add(rightBoot, "side_2", 0, 57, -2, -6, -5, 5, 5, 1, right,
				PartPose.offsetAndRotation(-1.9F, 12, 0, 0, ANGLE_270, 0));

		PartDefinition leftBoot = root.addOrReplaceChild("left_boot",
				CubeListBuilder.create().texOffs(16, 57).addBox(-3, 11, -3, 6, 1, 6, normal), PartPose.ZERO);
		add(leftBoot, "front", 0, 57, 0, -6, -3, 5, 5, 1, normal, PartPose.offset(-1.9F, 12, 0));
		add(leftBoot, "back", 0, 57, -4, -6, -3, 5, 5, 1, normal,
				PartPose.offsetAndRotation(-1.9F, 12, 0, 0, ANGLE_180, 0));
		add(leftBoot, "side_1", 0, 57, -2, -6, -1, 5, 5, 1, normal,
				PartPose.offsetAndRotation(-1.9F, 12, 0, 0, ANGLE_90, 0));
		add(leftBoot, "side_2", 0, 57, -2, -6, -5, 5, 5, 1, normal,
				PartPose.offsetAndRotation(-1.9F, 12, 0, 0, ANGLE_270, 0));

		ModelPart baked = LayerDefinition.create(mesh, 86, 64).bakeRoot();
		return new Parts(baked.getChild("head"), baked.getChild("body"), baked.getChild("right_arm"),
				baked.getChild("left_arm"), baked.getChild("pelvis"), baked.getChild("right_leg"),
				baked.getChild("left_leg"), baked.getChild("right_boot"), baked.getChild("left_boot"));
	}

	private static void add(PartDefinition parent, String name, int textureX, int textureY,
			float x, float y, float z, float width, float height, float depth,
			CubeDeformation deformation, PartPose pose)
	{
		parent.addOrReplaceChild(name, CubeListBuilder.create().texOffs(textureX, textureY)
				.addBox(x, y, z, width, height, depth, deformation), pose);
	}

	public static void main(String[] args)
	{
		Parts parts = create(0.003125F, 0.00625F);
		require(hasGeometry(parts.head()), "helmet shell must contain geometry");
		require(hasGeometry(parts.body()) && hasGeometry(parts.rightArm()) && hasGeometry(parts.leftArm()),
				"chestplate shell must contain torso and sleeve geometry");
		require(hasGeometry(parts.pelvis()) && hasGeometry(parts.rightLeg()) && hasGeometry(parts.leftLeg()),
				"leggings shell must contain pelvis and leg geometry");
		require(hasGeometry(parts.rightBoot()) && hasGeometry(parts.leftBoot()),
				"boots shell must contain both feet");
		require(shouldRender(ArmorModelRenderMode.IF_EMPTY, false), "IF_EMPTY must show an empty shell");
		require(!shouldRender(ArmorModelRenderMode.IF_EMPTY, true), "IF_EMPTY must hide a filled shell");
		require(!shouldRender(ArmorModelRenderMode.NEVER, false), "NEVER must hide the shell");
		require(shouldRender(ArmorModelRenderMode.ALWAYS, true), "ALWAYS must show the shell");
	}

	private static boolean hasGeometry(ModelPart part)
	{
		return part.getAllParts().stream().anyMatch(candidate -> !candidate.isEmpty());
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}

	public record Parts(ModelPart head, ModelPart body, ModelPart rightArm, ModelPart leftArm,
			ModelPart pelvis, ModelPart rightLeg, ModelPart leftLeg, ModelPart rightBoot, ModelPart leftBoot) {}
}
