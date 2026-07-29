package com.phylogeny.extrabitmanipulation.config;

public class ConfigRecipe extends ConfigNamed
{
	public boolean isEnabled, isShaped, useOreDictionary;
	public String[] recipe;
	private boolean isEnabledDefault, isShapedDefault, useOreDictionaryDefault;
	private String[] recipeDefault;
	
	public ConfigRecipe(String itemTitle, boolean isEnabledDefault, boolean isShapedDefault, boolean useOreDictionaryDefault, String... recipeDefault)
	{
		super(itemTitle);
		this.isEnabledDefault = isEnabledDefault;
		this.isShapedDefault = isShapedDefault;
		this.useOreDictionaryDefault = useOreDictionaryDefault;
		this.recipeDefault = recipeDefault.clone();
		apply(isEnabledDefault, isShapedDefault, useOreDictionaryDefault, recipeDefault);
	}

	public void apply(boolean isEnabled, boolean isShaped, boolean useOreDictionary, String... recipe)
	{
		this.isEnabled = isEnabled;
		this.isShaped = isShaped;
		this.useOreDictionary = useOreDictionary;
		this.recipe = recipe.clone();
	}
	
	public boolean getIsEnabledDefault()
	{
		return isEnabledDefault;
	}
	
	public boolean getIsShapedDefault()
	{
		return isShapedDefault;
	}
	
	public boolean getUseOreDictionaryDefault()
	{
		return useOreDictionaryDefault;
	}
	
	public String[] getRecipeDefault()
	{
		return recipeDefault.clone();
	}
	
}
