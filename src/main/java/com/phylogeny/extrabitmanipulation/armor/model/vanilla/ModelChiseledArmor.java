package com.phylogeny.extrabitmanipulation.armor.model.vanilla;

import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.monster.ZombieVillager;

import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.Utility;

public class ModelChiseledArmor extends ModelChiseledArmorBase {

	public ModelChiseledArmor(ModelPart root) {
		super(root);
	}

	public static LayerDefinition createBodyLayer() {
		MeshDefinition mesh = new MeshDefinition();
		PartDefinition root = mesh.getRoot();
		float scale = Configs.armorZFightingBufferScale;

		float angle90 = (float) Math.toRadians(90);
		float angle180 = (float) Math.toRadians(180);
		float angle270 = (float) Math.toRadians(270);

		// Head
		PartDefinition head = root.addOrReplaceChild("head", CubeListBuilder.create()
				.texOffs(0, 0).addBox(-5.0F, -9.0F, -5.0F, 10, 1, 10, new CubeDeformation(scale)), PartPose.ZERO);

		head.addOrReplaceChild("headFront1", CubeListBuilder.create().texOffs(44, 0).addBox(-5.0F, -8.0F, -4.0F, 1, 3,
				9, new CubeDeformation(scale)), PartPose.rotation(0.0F, angle270, 0.0F));
		head.addOrReplaceChild("headFront2",
				CubeListBuilder.create().texOffs(0, 0).addBox(0.0F, 0.0F, 0.0F, 2, 2, 1, new CubeDeformation(scale)),
				PartPose.offset(-1.0F, -5.0F, -5.0F));
		head.addOrReplaceChild("headBack1", CubeListBuilder.create().texOffs(44, 0).addBox(-5.0F, -8.0F, -4.0F, 1, 3, 9,
				new CubeDeformation(scale)), PartPose.rotation(0.0F, angle90, 0.0F));
		head.addOrReplaceChild("headBack2",
				CubeListBuilder.create().texOffs(31, 0).addBox(0.0F, 0.0F, 0.0F, 10, 3, 1, new CubeDeformation(scale)),
				PartPose.offset(-5.0F, -5.0F, 4.0F));
		head.addOrReplaceChild("headBack3",
				CubeListBuilder.create().texOffs(0, 4).addBox(0.0F, 0.0F, 0.0F, 4, 1, 1, new CubeDeformation(scale)),
				PartPose.offset(-2.0F, -2.0F, 4.0F));
		head.addOrReplaceChild("headRight1", CubeListBuilder.create().texOffs(44, 0).addBox(-5.0F, -8.0F, -4.0F, 1, 3,
				9, new CubeDeformation(scale)), PartPose.ZERO);
		head.addOrReplaceChild("headRight2",
				CubeListBuilder.create().texOffs(0, 12).addBox(0.0F, 0.0F, 0.0F, 1, 1, 5, new CubeDeformation(scale)),
				PartPose.offset(4.0F, -5.0F, -5.0F));
		head.addOrReplaceChild("headRight3",
				CubeListBuilder.create().texOffs(26, 12).addBox(0.0F, 0.0F, 0.0F, 1, 2, 4, new CubeDeformation(scale)),
				PartPose.offset(4.0F, -5.0F, 0.0F));
		head.addOrReplaceChild("headLeft1", CubeListBuilder.create().texOffs(44, 0).addBox(-5.0F, -8.0F, -4.0F, 1, 3, 9,
				new CubeDeformation(scale)), PartPose.rotation(0.0F, angle180, 0.0F));
		head.addOrReplaceChild("headLeft2",
				CubeListBuilder.create().texOffs(13, 12).addBox(0.0F, 0.0F, 0.0F, 1, 1, 5, new CubeDeformation(scale)),
				PartPose.offset(-5.0F, -5.0F, -5.0F));
		head.addOrReplaceChild("headLeft3",
				CubeListBuilder.create().texOffs(37, 12).addBox(0.0F, 0.0F, 0.0F, 1, 2, 4, new CubeDeformation(scale)),
				PartPose.offset(-5.0F, -5.0F, 0.0F));

		root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO); // Placeholder

		// Body
		PartDefinition body = root.addOrReplaceChild("body", CubeListBuilder.create()
				.texOffs(64, 52).addBox(-5.0F, -1.0F, 2.0F, 10, 11, 1, new CubeDeformation(scale)), PartPose.ZERO);

		body.addOrReplaceChild("bodyRight", CubeListBuilder.create().texOffs(64, 30).addBox(-5.0F, 4.0F, -2.0F, 1, 6, 4,
				new CubeDeformation(scale)), PartPose.ZERO);
		body.addOrReplaceChild("bodyLeft",
				CubeListBuilder.create().texOffs(75, 30).addBox(4.0F, 4.0F, -2.0F, 1, 6, 4, new CubeDeformation(scale)),
				PartPose.ZERO);
		body.addOrReplaceChild("bodyBack", CubeListBuilder.create().texOffs(68, 12).addBox(-4.0F, 10.0F, 2.0F, 8, 1, 1,
				new CubeDeformation(scale)), PartPose.ZERO);
		body.addOrReplaceChild("bodyTop1", CubeListBuilder.create().texOffs(68, 23).addBox(-5.0F, -1.0F, -3.0F, 3, 1, 5,
				new CubeDeformation(scale)), PartPose.ZERO);
		body.addOrReplaceChild("bodyTop2", CubeListBuilder.create().texOffs(68, 16).addBox(2.0F, -1.0F, -3.0F, 3, 1, 5,
				new CubeDeformation(scale)), PartPose.ZERO);
		body.addOrReplaceChild("bodyFront1", CubeListBuilder.create().texOffs(64, 41).addBox(-5.0F, 1.0F, -3.0F, 10, 9,
				1, new CubeDeformation(scale)), PartPose.ZERO);
		body.addOrReplaceChild("bodyFront2", CubeListBuilder.create().texOffs(68, 9).addBox(-4.0F, 10.0F, -3.0F, 8, 1,
				1, new CubeDeformation(scale)), PartPose.ZERO);
		body.addOrReplaceChild("bodyFront3", CubeListBuilder.create().texOffs(68, 6).addBox(-3.0F, 11.0F, -3.0F, 6, 1,
				1, new CubeDeformation(scale)), PartPose.ZERO);
		body.addOrReplaceChild("bodyFront4",
				CubeListBuilder.create().texOffs(68, 3).addBox(-5.0F, 0.0F, -3.0F, 4, 1, 1, new CubeDeformation(scale)),
				PartPose.ZERO);
		body.addOrReplaceChild("bodyFront5",
				CubeListBuilder.create().texOffs(68, 0).addBox(1.0F, 0.0F, -3.0F, 4, 1, 1, new CubeDeformation(scale)),
				PartPose.ZERO);

		// Right Arm
		PartDefinition rightArm = root.addOrReplaceChild("right_arm", CubeListBuilder.create(),
				PartPose.offset(-5.0F, 2.0F, 0.0F));
		rightArm.addOrReplaceChild("armRightTop",
				CubeListBuilder.create().texOffs(0, 22).addBox(-7.0F, -11.0F, -3.0F, 6, 1, 6,
						new CubeDeformation(scale)),
				PartPose.offsetAndRotation(-5.0F, 8.0F, 0.0F, 0.0F, angle180, 0.0F));
		rightArm.addOrReplaceChild("armRightfront1",
				CubeListBuilder.create().texOffs(25, 23).addBox(6.0F, -2.0F, -3.0F, 3, 5, 1,
						new CubeDeformation(scale)),
				PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, angle180, 0.0F));
		rightArm.addOrReplaceChild("armRightFront2",
				CubeListBuilder.create().texOffs(43, 25).addBox(3.0F, -2.0F, -3.0F, 3, 3, 1,
						new CubeDeformation(scale)),
				PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, angle180, 0.0F));
		rightArm.addOrReplaceChild("armRightBack1",
				CubeListBuilder.create().texOffs(34, 31).addBox(6.0F, -2.0F, 2.0F, 3, 5, 1, new CubeDeformation(scale)),
				PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, angle180, 0.0F));
		rightArm.addOrReplaceChild("armRightBack2",
				CubeListBuilder.create().texOffs(52, 25).addBox(3.0F, -2.0F, 2.0F, 3, 3, 1, new CubeDeformation(scale)),
				PartPose.offsetAndRotation(5.0F, 0.0F, 0.0F, 0.0F, angle180, 0.0F));
		rightArm.addOrReplaceChild("armRightSide",
				CubeListBuilder.create().texOffs(49, 40).addBox(10.0F, -3.0F, -3.0F, 1, 6, 6,
						new CubeDeformation(scale)),
				PartPose.offsetAndRotation(7.0F, 0.0F, 0.0F, 0.0F, angle180, 0.0F));

		// Left Arm
		PartDefinition leftArm = root.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(0, 30)
				.addBox(-2.0F, -3.0F, -3.0F, 6, 1, 6, new CubeDeformation(scale)), PartPose.offset(5.0F, 2.0F, 0.0F));
		leftArm.addOrReplaceChild("armLeftFront1", CubeListBuilder.create().texOffs(25, 31).addBox(-4.0F, -4.0F, -3.0F,
				3, 5, 1, new CubeDeformation(scale)), PartPose.offset(5.0F, 2.0F, 0.0F));
		leftArm.addOrReplaceChild("armLeftFront2", CubeListBuilder.create().texOffs(43, 33).addBox(-7.0F, -4.0F, -3.0F,
				3, 3, 1, new CubeDeformation(scale)), PartPose.offset(5.0F, 2.0F, 0.0F));
		leftArm.addOrReplaceChild("armLeftBack1", CubeListBuilder.create().texOffs(34, 23).addBox(-4.0F, -4.0F, 2.0F, 3,
				5, 1, new CubeDeformation(scale)), PartPose.offset(5.0F, 2.0F, 0.0F));
		leftArm.addOrReplaceChild("armLeftBack2", CubeListBuilder.create().texOffs(52, 33).addBox(-7.0F, -4.0F, 2.0F, 3,
				3, 1, new CubeDeformation(scale)), PartPose.offset(5.0F, 2.0F, 0.0F));
		leftArm.addOrReplaceChild("armLeftSide", CubeListBuilder.create().texOffs(49, 40).addBox(-4.0F, -5.0F, -3.0F, 1,
				6, 6, new CubeDeformation(scale)), PartPose.offset(7.0F, 2.0F, 0.0F));

		// Right Foot
		float scale2 = scale + Configs.armorZFightingBufferScaleRightLegOrFoot;
		PartDefinition rightLeg = root.addOrReplaceChild("right_leg", CubeListBuilder.create().texOffs(16, 57).addBox(
				-3.0F, 11.0F, -3.0F, 6, 1, 6, new CubeDeformation(scale2)), PartPose.offset(-1.9F, 12.0F, 0.0F));
		rightLeg.addOrReplaceChild("footRightFront", CubeListBuilder.create().texOffs(0, 57).addBox(0.0F, -6.0F, -3.0F,
				5, 5, 1, new CubeDeformation(scale2)), PartPose.offset(-1.9F, 12.0F, 0.0F));
		rightLeg.addOrReplaceChild("footRightBack",
				CubeListBuilder.create().texOffs(0, 57).addBox(-4.0F, -6.0F, -3.0F, 5, 5, 1,
						new CubeDeformation(scale2)),
				PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, angle180, 0.0F));
		rightLeg.addOrReplaceChild("footRightSide1",
				CubeListBuilder.create().texOffs(0, 57).addBox(-2.0F, -6.0F, -1.0F, 5, 5, 1,
						new CubeDeformation(scale2)),
				PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, angle90, 0.0F));
		rightLeg.addOrReplaceChild("footRightSide2",
				CubeListBuilder.create().texOffs(0, 57).addBox(-2.0F, -6.0F, -5.0F, 5, 5, 1,
						new CubeDeformation(scale2)),
				PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, angle270, 0.0F));

		// Left Foot
		PartDefinition leftLeg = root.addOrReplaceChild("left_leg", CubeListBuilder.create().texOffs(16, 57)
				.addBox(-3.0F, 11.0F, -3.0F, 6, 1, 6, new CubeDeformation(scale)), PartPose.offset(1.9F, 12.0F, 0.0F));
		leftLeg.addOrReplaceChild("footLeftFront",
				CubeListBuilder.create().texOffs(0, 57).addBox(0.0F, -6.0F, -3.0F, 5, 5, 1, new CubeDeformation(scale)),
				PartPose.offset(-1.9F, 12.0F, 0.0F));
		leftLeg.addOrReplaceChild("footLeftBack",
				CubeListBuilder.create().texOffs(0, 57).addBox(-4.0F, -6.0F, -3.0F, 5, 5, 1,
						new CubeDeformation(scale)),
				PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, angle180, 0.0F));
		leftLeg.addOrReplaceChild("footLeftSide1",
				CubeListBuilder.create().texOffs(0, 57).addBox(-2.0F, -6.0F, -1.0F, 5, 5, 1,
						new CubeDeformation(scale)),
				PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, angle90, 0.0F));
		leftLeg.addOrReplaceChild("footLeftSide2",
				CubeListBuilder.create().texOffs(0, 57).addBox(-2.0F, -6.0F, -5.0F, 5, 5, 1,
						new CubeDeformation(scale)),
				PartPose.offsetAndRotation(-1.9F, 12.0F, 0.0F, 0.0F, angle270, 0.0F));

		return LayerDefinition.create(mesh, 86, 64);
	}

	@Override
	public void setupAnim(LivingEntity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
			float netHeadYaw, float headPitch) {
		if (entity instanceof ArmorStand) {
			ArmorStand entityArmorStand = (ArmorStand) entity;
			this.head.xRot = ((float) Math.PI / 180F) * entityArmorStand.getHeadPose().getX();
			this.head.yRot = ((float) Math.PI / 180F) * entityArmorStand.getHeadPose().getY();
			this.head.zRot = ((float) Math.PI / 180F) * entityArmorStand.getHeadPose().getZ();
			this.head.setPos(0.0F, 1.0F, 0.0F);
			this.body.xRot = ((float) Math.PI / 180F) * entityArmorStand.getBodyPose().getX();
			this.body.yRot = ((float) Math.PI / 180F) * entityArmorStand.getBodyPose().getY();
			this.body.zRot = ((float) Math.PI / 180F) * entityArmorStand.getBodyPose().getZ();
			this.leftArm.xRot = ((float) Math.PI / 180F) * entityArmorStand.getLeftArmPose().getX();
			this.leftArm.yRot = ((float) Math.PI / 180F) * entityArmorStand.getLeftArmPose().getY();
			this.leftArm.zRot = ((float) Math.PI / 180F) * entityArmorStand.getLeftArmPose().getZ();
			this.rightArm.xRot = ((float) Math.PI / 180F) * entityArmorStand.getRightArmPose().getX();
			this.rightArm.yRot = ((float) Math.PI / 180F) * entityArmorStand.getRightArmPose().getY();
			this.rightArm.zRot = ((float) Math.PI / 180F) * entityArmorStand.getRightArmPose().getZ();
			this.leftLeg.xRot = ((float) Math.PI / 180F) * entityArmorStand.getLeftLegPose().getX();
			this.leftLeg.yRot = ((float) Math.PI / 180F) * entityArmorStand.getLeftLegPose().getY();
			this.leftLeg.zRot = ((float) Math.PI / 180F) * entityArmorStand.getLeftLegPose().getZ();
			this.leftLeg.setPos(1.9F, 11.0F, 0.0F);
			this.rightLeg.xRot = ((float) Math.PI / 180F) * entityArmorStand.getRightLegPose().getX();
			this.rightLeg.yRot = ((float) Math.PI / 180F) * entityArmorStand.getRightLegPose().getY();
			this.rightLeg.zRot = ((float) Math.PI / 180F) * entityArmorStand.getRightLegPose().getZ();
			this.rightLeg.setPos(-1.9F, 11.0F, 0.0F);
			this.hat.copyFrom(this.head);
			return;
		}

		this.head.y = entity instanceof ZombieVillager ? -Utility.PIXEL_F * 2 : 0.0F;

		super.setupAnim(entity, limbSwing, limbSwingAmount, ageInTicks, netHeadYaw, headPitch);

		if (entity instanceof Zombie) {
			boolean flag = ((Zombie) entity).isAggressive();
			float f = Mth.sin(this.attackTime * (float) Math.PI);
			float f1 = Mth.sin((1.0F - (1.0F - this.attackTime) * (1.0F - this.attackTime)) * (float) Math.PI);
			this.rightArm.zRot = 0.0F;
			this.leftArm.zRot = 0.0F;
			this.rightArm.yRot = -(0.1F - f * 0.6F);
			this.leftArm.yRot = 0.1F - f * 0.6F;
			float f2 = -(float) Math.PI / (flag ? 1.5F : 2.25F);
			this.rightArm.xRot = f2;
			this.leftArm.xRot = f2;
			this.rightArm.xRot += f * 1.2F - f1 * 0.4F;
			this.leftArm.xRot += f * 1.2F - f1 * 0.4F;
			this.rightArm.zRot += Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
			this.leftArm.zRot -= Mth.cos(ageInTicks * 0.09F) * 0.05F + 0.05F;
			this.rightArm.xRot += Mth.sin(ageInTicks * 0.067F) * 0.05F;
			this.leftArm.xRot -= Mth.sin(ageInTicks * 0.067F) * 0.05F;
		}
	}

}