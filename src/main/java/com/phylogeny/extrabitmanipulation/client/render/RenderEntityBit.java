package com.phylogeny.extrabitmanipulation.client.render;

import com.phylogeny.extrabitmanipulation.entity.EntityBit;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;

@Environment(EnvType.CLIENT)
public final class RenderEntityBit extends ThrownItemRenderer<EntityBit>
{
	public RenderEntityBit(EntityRendererProvider.Context context)
	{
		super(context);
	}
}
