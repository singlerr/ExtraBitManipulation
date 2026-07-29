package com.phylogeny.extrabitmanipulation.api.jei;

import net.minecraft.client.resources.language.I18n;

/**
 * This class is taken by permission from JEI.
 *
 * @author mezz
 */
public final class Translator
{
	private Translator() {}
	
	public static String translateToLocal(String key)
	{
		return I18n.get(key);
	}
	
	public static String translateToLocalFormatted(String key, Object... format)
	{
		return I18n.get(key, format);
	}
	
}
