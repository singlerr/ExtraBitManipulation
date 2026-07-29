package com.phylogeny.extrabitmanipulation.config;

import com.phylogeny.extrabitmanipulation.reference.Reference;
import me.fzzyhmstrs.fzzy_config.api.SaveType;
import me.fzzyhmstrs.fzzy_config.config.Config;
import me.fzzyhmstrs.fzzy_config.event.api.ServerUpdateContext;
import net.minecraft.resources.Identifier;

abstract class ExtraBitManipulationConfig extends Config
{
	private final boolean synced;

	protected ExtraBitManipulationConfig(String name, boolean synced)
	{
		super(Identifier.fromNamespaceAndPath(Reference.MOD_ID, name));
		this.synced = synced;
	}

	@Override
	public SaveType saveType()
	{
		return synced ? SaveType.SEPARATE : SaveType.OVERWRITE;
	}

	@Override
	public void onSyncClient()
	{
		ConfigHandlerExtraBitManipulation.reload();
	}

	@Override
	public void onUpdateClient()
	{
		ConfigHandlerExtraBitManipulation.reload();
	}

	@Override
	public void onUpdateServer(ServerUpdateContext context)
	{
		ConfigHandlerExtraBitManipulation.reload();
	}
}
