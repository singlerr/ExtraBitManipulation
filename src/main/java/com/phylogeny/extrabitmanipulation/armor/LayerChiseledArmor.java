package com.phylogeny.extrabitmanipulation.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.armor.model.vanilla.ChiseledArmorShellModel;
import com.phylogeny.extrabitmanipulation.client.render.ChiseledArmorRenderStateAccess;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor;
import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorType;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import com.phylogeny.extrabitmanipulation.reference.Utility;
import java.util.List;
import mod.chiselsandbits.api.ItemType;
import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.monster.vex.VexModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.IllagerRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.monster.illager.AbstractIllager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.item.equipment.ArmorMaterials;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

/** Renders the items stored in chiseled-armor data on the parent entity model. */
public final class LayerChiseledArmor<S extends LivingEntityRenderState, M extends EntityModel<? super S>>
		extends RenderLayer<S, M>
{
	private static final float PIXEL = Utility.PIXEL_F;
	private static final Identifier DIAMOND_SHELL_TEXTURE =
			ExtraBitManipulation.id("textures/armor/chiseled_armor_diamond.png");
	private static final Identifier IRON_SHELL_TEXTURE =
			ExtraBitManipulation.id("textures/armor/chiseled_armor_iron.png");

	private final ItemModelResolver itemModelResolver;

	public LayerChiseledArmor(RenderLayerParent<S, M> parent, ItemModelResolver itemModelResolver)
	{
		super(parent);
		this.itemModelResolver = itemModelResolver;
	}

	@Override
	public void submit(PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state,
			float yRot, float xRot)
	{
		ChiseledArmorRenderStateAccess access = (ChiseledArmorRenderStateAccess) state;
		LivingEntity owner = access.extrabitmanipulation$getArmorOwner();
		if (owner == null)
			return;

		Parts parts = resolveParts(getParentModel());
		List<ItemStack> vanityArmor = access.extrabitmanipulation$getVanityArmor();
		for (ArmorType armorType : ArmorType.values())
		{
			int replacementSlot = armorType.ordinal();
			boolean vanityOverridesEquipment = replacementSlot < vanityArmor.size()
					&& isChiseledArmor(vanityArmor.get(replacementSlot), armorType);

			if (!vanityOverridesEquipment)
				renderStack(access.extrabitmanipulation$getEquipment(armorType.getEquipmentSlot()), armorType,
						parts, owner, poseStack, collector, packedLight, state);

			for (int slot = armorType.ordinal(); slot < vanityArmor.size(); slot += ArmorType.values().length)
				renderStack(vanityArmor.get(slot), armorType, parts, owner, poseStack, collector, packedLight, state);
		}
	}

	private void renderStack(ItemStack stack, ArmorType armorType, Parts parts, LivingEntity owner,
			PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state)
	{
		if (!(stack.getItem() instanceof ItemChiseledArmor armor) || armor.armorType != armorType)
			return;

		DataChiseledArmorPiece armorPiece = getArmorPiece(stack, armorType);
		if (ChiseledArmorShellModel.shouldRender(Configs.armorModelRenderMode,
				ItemStackHelper.isChiseledArmorNotEmpty(stack)))
			renderShell(stack, armor, parts, owner, poseStack, collector, packedLight);
		if (armorPiece == null)
			return;

		switch (armorType)
		{
			case HELMET -> renderHead(armorPiece, parts, owner, poseStack, collector, packedLight, state);
			case CHESTPLATE ->
			{
				renderPart(armorPiece, 0, parts.root(), parts.body(), 0.0F, 8.0F, false,
						owner, poseStack, collector, packedLight, state);
				boolean crossed = parts.crossedArms() != null
						&& (!(state instanceof IllagerRenderState illager)
								|| illager.armPose == AbstractIllager.IllagerArmPose.CROSSED);
				renderSleeve(armorPiece, 1, HumanoidArm.RIGHT, crossed, parts, owner,
						poseStack, collector, packedLight, state);
				renderSleeve(armorPiece, 2, HumanoidArm.LEFT, crossed, parts, owner,
						poseStack, collector, packedLight, state);
			}
			case LEGGINGS ->
			{
				renderPart(armorPiece, 0, parts.root(), parts.body(), 0.0F, 4.0F, false,
						owner, poseStack, collector, packedLight, state);
				renderLegs(armorPiece, 1, 2, 8.0F, parts, owner, poseStack, collector, packedLight, state);
			}
			case BOOTS ->
			{
				poseStack.pushPose();
				poseStack.translate(0.0F, PIXEL * Configs.armorZFightingBufferTranslationFeet, 0.0F);
				renderLegs(armorPiece, 0, 1, 4.0F, parts, owner, poseStack, collector, packedLight, state);
				poseStack.popPose();
			}
		}
	}

	private void renderShell(ItemStack stack, ItemChiseledArmor armor, Parts parts, LivingEntity owner,
			PoseStack poseStack, SubmitNodeCollector collector, int packedLight)
	{
		ChiseledArmorShellModel.Parts shell = ChiseledArmorShellModel.get(
				Configs.armorZFightingBufferScale, Configs.armorZFightingBufferScaleRightLegOrFoot);
		Identifier texture = armor.getArmorMaterial() == ArmorMaterials.DIAMOND
				? DIAMOND_SHELL_TEXTURE : IRON_SHELL_TEXTURE;
		int overlay = OverlayTexture.NO_OVERLAY;
		switch (armor.armorType)
		{
			case HELMET -> renderShellPart(shell.head(), parts.root(), null, parts.head(), owner instanceof ZombieVillager,
					stack, texture, poseStack, collector, packedLight, overlay);
			case CHESTPLATE ->
			{
				renderShellPart(shell.body(), parts.root(), null, parts.body(), false,
						stack, texture, poseStack, collector, packedLight, overlay);
				renderShellPart(shell.rightArm(), parts.root(), parts.armParent(), parts.rightArm(), false,
						stack, texture, poseStack, collector, packedLight, overlay);
				renderShellPart(shell.leftArm(), parts.root(), parts.armParent(), parts.leftArm(), false,
						stack, texture, poseStack, collector, packedLight, overlay);
			}
			case LEGGINGS ->
			{
				renderShellPart(shell.pelvis(), parts.root(), null, parts.body(), false,
						stack, texture, poseStack, collector, packedLight, overlay);
				renderShellPart(shell.rightLeg(), parts.root(), null, parts.rightLeg(), false,
						stack, texture, poseStack, collector, packedLight, overlay);
				renderShellPart(shell.leftLeg(), parts.root(), null, parts.leftLeg(), false,
						stack, texture, poseStack, collector, packedLight, overlay);
			}
			case BOOTS ->
			{
				renderShellPart(shell.rightBoot(), parts.root(), null, parts.rightLeg(), false,
						stack, texture, poseStack, collector, packedLight, overlay);
				renderShellPart(shell.leftBoot(), parts.root(), null, parts.leftLeg(), false,
						stack, texture, poseStack, collector, packedLight, overlay);
			}
		}
	}

	private static void renderShellPart(ModelPart shellPart, ModelPart root, ModelPart parent,
			ModelPart modelPart, boolean zombieVillagerHead, ItemStack stack, Identifier texture,
			PoseStack poseStack, SubmitNodeCollector collector, int packedLight, int overlay)
	{
		if (shellPart == null || root == null || modelPart == null)
			return;
		poseStack.pushPose();
		root.translateAndRotate(poseStack);
		if (parent != null)
			parent.translateAndRotate(poseStack);
		modelPart.translateAndRotate(poseStack);
		if (zombieVillagerHead)
			poseStack.translate(0.0F, -2.0F * PIXEL, 0.0F);
		collector.submitModelPart(shellPart, poseStack, RenderTypes.armorCutoutNoCull(texture),
				packedLight, overlay, null);
		if (stack.hasFoil())
			collector.submitModelPart(shellPart, poseStack, RenderTypes.armorEntityGlint(),
					packedLight, overlay, null);
		poseStack.popPose();
	}

	private void renderHead(DataChiseledArmorPiece armorPiece, Parts parts, LivingEntity owner,
			PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state)
	{
		if (parts.head() == null)
			return;

		poseStack.pushPose();
		parts.root().translateAndRotate(poseStack);
		parts.head().translateAndRotate(poseStack);
		poseStack.translate(0.0F, -PIXEL * (8.0F + Configs.armorZFightingBufferScale), 0.0F);
		poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
		poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
		if (owner instanceof Villager || owner instanceof ZombieVillager || owner instanceof AbstractIllager)
			poseStack.translate(0.0F, PIXEL * 2.0F, 0.0F);

		renderItems(armorPiece, 0, false, owner, poseStack, collector, packedLight, state);
		poseStack.popPose();
	}

	private void renderLegs(DataChiseledArmorPiece armorPiece, int rightPart, int leftPart, float offsetY,
			Parts parts, LivingEntity owner, PoseStack poseStack, SubmitNodeCollector collector,
			int packedLight, S state)
	{
		if (parts.rightLeg() != null)
			renderPart(armorPiece, rightPart, parts.root(), parts.rightLeg(),
					parts.vex() ? -PIXEL * 2.0F : 0.0F, offsetY, true,
					owner, poseStack, collector, packedLight, state);
		if (!parts.vex() && parts.leftLeg() != null)
			renderPart(armorPiece, leftPart, parts.root(), parts.leftLeg(), 0.0F, offsetY, false,
					owner, poseStack, collector, packedLight, state);
	}

	private void renderSleeve(DataChiseledArmorPiece armorPiece, int partIndex, HumanoidArm arm,
			boolean crossed, Parts parts, LivingEntity owner, PoseStack poseStack,
			SubmitNodeCollector collector, int packedLight, S state)
	{
		ModelPart armPart = arm == HumanoidArm.RIGHT ? parts.rightArm() : parts.leftArm();
		if (!crossed && armPart == null)
			return;

		poseStack.pushPose();
		int armOffset;
		if (crossed)
		{
			parts.root().translateAndRotate(poseStack);
			parts.crossedArms().translateAndRotate(poseStack);
			armOffset = 6;
		}
		else if (getParentModel() instanceof ArmedModel<?> armedModel && !parts.vex())
		{
			translateToArm(armedModel, state, arm, poseStack);
			armOffset = 1;
		}
		else
		{
			parts.root().translateAndRotate(poseStack);
			if (parts.armParent() != null)
				parts.armParent().translateAndRotate(poseStack);
			armPart.translateAndRotate(poseStack);
			armOffset = 1;
		}

		poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
		poseStack.translate((arm == HumanoidArm.LEFT ? -armOffset : armOffset) * PIXEL, -6.0F * PIXEL, 0.0F);
		renderItems(armorPiece, partIndex, false, owner, poseStack, collector, packedLight, state);
		poseStack.popPose();
	}

	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void translateToArm(ArmedModel model, LivingEntityRenderState state, HumanoidArm arm,
			PoseStack poseStack)
	{
		model.translateToHand(state, arm, poseStack);
	}

	private void renderPart(DataChiseledArmorPiece armorPiece, int partIndex, ModelPart root,
			ModelPart modelPart, float offsetX, float offsetY, boolean rightLegOrFoot,
			LivingEntity owner, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state)
	{
		if (modelPart == null)
			return;

		poseStack.pushPose();
		root.translateAndRotate(poseStack);
		modelPart.translateAndRotate(poseStack);
		poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
		poseStack.translate(offsetX, -offsetY * PIXEL, 0.0F);
		renderItems(armorPiece, partIndex, rightLegOrFoot, owner, poseStack, collector, packedLight, state);
		poseStack.popPose();
	}

	private void renderItems(DataChiseledArmorPiece armorPiece, int partIndex, boolean rightLegOrFoot,
			LivingEntity owner, PoseStack poseStack, SubmitNodeCollector collector, int packedLight, S state)
	{
		for (ArmorItem armorItem : armorPiece.getArmorItemsForPart(partIndex))
		{
			if (armorItem.isEmpty())
				continue;

			ItemStackRenderState itemState = new ItemStackRenderState();
			ItemStack childStack = armorItem.getStack();
			itemModelResolver.updateForLiving(itemState, childStack, ItemDisplayContext.NONE, owner);
			if (itemState.isEmpty())
				continue;

			Matrix4f transform = new Matrix4f();
			GlOperation.apply(armorPiece.getGlobalGlOperations(true), transform);
			armorItem.applyOperations(transform);
			GlOperation.apply(armorPiece.getGlobalGlOperations(false), transform);

			float scale = 32.0F * PIXEL + Configs.armorZFightingBufferScale;
			if (rightLegOrFoot)
				scale += Configs.armorZFightingBufferScaleRightLegOrFoot;
			if (ChiselsAndBitsAPIAccess.apiInstance.getItemType(childStack) != ItemType.CHISELED_BLOCK)
				scale *= 0.5F;

			poseStack.pushPose();
			poseStack.mulPose(transform);
			poseStack.scale(scale, scale, scale);
			poseStack.translate(-0.5F, -0.5F, -0.5F);
			itemState.submit(poseStack, collector, packedLight,
					LivingEntityRenderer.getOverlayCoords(state, 0.0F), state.outlineColor);
			poseStack.popPose();
		}
	}

	private static boolean isChiseledArmor(ItemStack stack, ArmorType armorType)
	{
		return stack.getItem() instanceof ItemChiseledArmor armor && armor.armorType == armorType;
	}

	private static DataChiseledArmorPiece getArmorPiece(ItemStack stack, ArmorType armorType)
	{
		if (!(stack.getItem() instanceof ItemChiseledArmor armor) || armor.armorType != armorType)
			return null;

		CustomData customData = stack.get(DataComponents.CUSTOM_DATA);
		if (customData == null)
			return null;

		CompoundTag armorData = customData.copyTag().getCompoundOrEmpty(NBTKeys.ARMOR_DATA);
		if (!armorData.getBooleanOr(NBTKeys.ARMOR_NOT_EMPTY, false)
				|| armorData.getIntOr(NBTKeys.ARMOR_TYPE, -1) != armorType.ordinal())
			return null;
		return ChiseledArmorStackHandeler.resolveArmorPiece(armorData);
	}

	private static Parts resolveParts(EntityModel<?> model)
	{
		ModelPart root = model.root();
		if (model instanceof HumanoidModel<?> humanoid)
			return new Parts(root, humanoid.head, humanoid.body, null, humanoid.rightLeg, humanoid.leftLeg,
					humanoid.rightArm, humanoid.leftArm, null, false);

		ModelPart head = child(root, "head");
		ModelPart body = child(root, "body");
		if (model instanceof VexModel)
			return new Parts(root, head, body, null, body, null,
					child(body, "right_arm"), child(body, "left_arm"), body, true);

		return new Parts(root, head, body, child(root, "arms"), child(root, "right_leg"),
				child(root, "left_leg"), child(root, "right_arm"), child(root, "left_arm"), null, false);
	}

	private static ModelPart child(ModelPart parent, String name)
	{
		return parent != null && parent.hasChild(name) ? parent.getChild(name) : null;
	}

	private record Parts(ModelPart root, ModelPart head, ModelPart body, ModelPart crossedArms,
			ModelPart rightLeg, ModelPart leftLeg, ModelPart rightArm, ModelPart leftArm,
			ModelPart armParent, boolean vex) {}
}
