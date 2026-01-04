package com.phylogeny.extrabitmanipulation.armor.model.vanilla;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

import com.phylogeny.extrabitmanipulation.reference.Configs;

public class ModelChiseledArmorLeggings extends ModelChiseledArmorBase {
	public ModelChiseledArmorLeggings(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		float scale = Configs.armorZFightingBufferScale;

		// Required Humanoid parts placeholders
		root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
		root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
		root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.ZERO);
		root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.ZERO);

		// Body
		root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(0, 45)
				.addBox(-4.0F, 7.0F, -2.0F, 8, 5, 4, new CubeDeformation(scale)),
				PartPose.ZERO);

		// Right Leg
		root.addOrReplaceChild("right_leg", CubeListBuilder.create()
				.texOffs(25, 40)
				.addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4,
						new CubeDeformation(scale + Configs.armorZFightingBufferScaleRightLegOrFoot)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));

		// Left Leg
		root.addOrReplaceChild("left_leg", CubeListBuilder.create()
				.texOffs(25, 40)
				.addBox(-2.0F, 0.0F, -2.0F, 4, 10, 4, new CubeDeformation(scale)),
				PartPose.offset(1.9F, 12.0F, 0.0F));

		return LayerDefinition.create(mesh, 86, 64);
	}
}