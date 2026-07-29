package com.phylogeny.extrabitmanipulation.item;

import com.phylogeny.extrabitmanipulation.item.ItemChiseledArmor.ArmorMovingPart;
import net.minecraft.SharedConstants;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ItemChiseledArmorSelfCheck
{
	private ItemChiseledArmorSelfCheck() {}

	public static void main(String[] args)
	{
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
		AABB box = ItemChiseledArmor.getBodyPartTemplateBox(0, false, Direction.NORTH, Direction.UP,
				BlockPos.ZERO, Vec3.ZERO, 0, ArmorMovingPart.HEAD);
		require(box.equals(new AABB(0.25, 1, 0.25, 0.75, 1.5, 0.75)), "1:1 head template bounds changed");

		Identifier[] models = ArmorMovingPart.initAndGetIconModelLocations();
		require(models.length == 30, "moving-part model count changed");
		require(models[0].toString().equals("extrabitmanipulation:item/moving_part_diamond_head_0"),
				"diamond head model id changed");
	}

	private static void require(boolean condition, String message)
	{
		if (!condition)
			throw new AssertionError(message);
	}
}
