package com.phylogeny.extrabitmanipulation.armor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.helper.ItemStackHelper;
import com.phylogeny.extrabitmanipulation.reference.Configs;
import com.phylogeny.extrabitmanipulation.reference.NBTKeys;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * ArmorItem - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * Chiseled Armor 아이템 데이터
 */
public class ArmorItem {

	private List<GlOperation> glOperations = new ArrayList<>();
	private ItemStack stack;

	public ArmorItem() {
		stack = ItemStack.EMPTY;
	}

	public ArmorItem(ItemStack stack) {
		this.stack = stack;
	}

	public ArmorItem(CompoundTag nbt) {
		stack = ItemStackHelper.loadStackFromNBT(nbt, NBTKeys.ARMOR_ITEM);
		GlOperation.loadListFromNBT(nbt, NBTKeys.ARMOR_GL_OPERATIONS, glOperations);
	}

	public void addGlOperation(GlOperation glOperation) {
		glOperations.add(glOperation);
	}

	public void addGlOperation(int index, GlOperation glOperation) {
		glOperations.add(index, glOperation);
	}

	public void removeGlOperation(int index) {
		if (index >= 0 && index < glOperations.size()) {
			glOperations.remove(index);
		}
	}

	public List<GlOperation> getGlOperations() {
		return new ArrayList<>(glOperations);
	}

	/**
	 * 갑옷 렌더링
	 */
	@Environment(EnvType.CLIENT)
	public void render(PoseStack poseStack, MultiBufferSource bufferSource,
			LivingEntity entity, int packedLight, float scale, boolean isRightLegOrFoot) {
		if (stack.isEmpty())
			return;

		float scale2 = 32 * scale + Configs.armorZFightingBufferScale;
		if (isRightLegOrFoot) {
			scale2 += Configs.armorZFightingBufferScaleRightLegOrFoot;
		}

		poseStack.pushPose();
		poseStack.scale(scale2, scale2, scale2);

		// ChiselsAndBits 블록이 아닌 경우 추가 스케일링 (vanilla blocks need 0.5x scale)
		if (ChiselsAndBitsAPIAccess.isApiAvailable()) {
			try {
				mod.chiselsandbits.api.ItemType itemType = ChiselsAndBitsAPIAccess.apiInstance.getItemType(stack);
				if (itemType != mod.chiselsandbits.api.ItemType.CHISELED_BLOCK) {
					// Non-chiseled blocks need additional scaling to fit properly
					poseStack.scale(0.5f, 0.5f, 0.5f);
				}
			} catch (Exception e) {
				// If API call fails, assume it's a regular block
				poseStack.scale(0.5f, 0.5f, 0.5f);
			}
		}

		Minecraft.getInstance().getItemRenderer().renderStatic(
				stack, ItemDisplayContext.NONE, packedLight,
				net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,
				poseStack, bufferSource, entity.level(), 0);

		poseStack.popPose();
	}

	/**
	 * GL Operations 실행 (PoseStack 기반)
	 */
	@Environment(EnvType.CLIENT)
	public void executeGlOperations(PoseStack poseStack) {
		for (GlOperation op : glOperations) {
			op.execute(poseStack);
		}
	}

	public boolean isEmpty() {
		return stack.isEmpty();
	}

	public void saveToNBT(CompoundTag nbt) {
		ItemStackHelper.saveStackToNBT(nbt, stack, NBTKeys.ARMOR_ITEM);
		GlOperation.saveListToNBT(nbt, NBTKeys.ARMOR_GL_OPERATIONS, glOperations);
	}

	public ItemStack getStack() {
		return stack;
	}

	public void setStack(ItemStack stack) {
		this.stack = stack;
	}
}