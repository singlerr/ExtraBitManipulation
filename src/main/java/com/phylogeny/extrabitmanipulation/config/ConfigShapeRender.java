package com.phylogeny.extrabitmanipulation.config;

public class ConfigShapeRender extends ConfigNamed
{
	public boolean renderOuterShape, renderInnerShape;
	private boolean renderOuterShapeDefault, renderInnerShapeDefault;
	public float outerShapeAlpha, innerShapeAlpha, red, green, blue;
	private int outerShapeAlphaDefault, innerShapeAlphaDefault, redDefault, greenDefault, blueDefault;
	public float lineWidth;
	private float lineWidthDefault;
	
	public ConfigShapeRender(String title, boolean renderOuterShapeDefault, boolean renderInnerShapeDefault, int outerShapeAlphaDefault,
			int innerShapeAlphaDefault, int redDefault, int greenDefault, int blueDefault, float lineWidthDefault)
	{
		super(title);
		this.renderOuterShapeDefault = renderOuterShapeDefault;
		this.renderInnerShapeDefault = renderInnerShapeDefault;
		this.outerShapeAlphaDefault = outerShapeAlphaDefault;
		this.innerShapeAlphaDefault = innerShapeAlphaDefault;
		this.redDefault = redDefault;
		this.greenDefault = greenDefault;
		this.blueDefault = blueDefault;
		this.lineWidthDefault = lineWidthDefault;
		apply(renderOuterShapeDefault, renderInnerShapeDefault, outerShapeAlphaDefault,
				innerShapeAlphaDefault, redDefault, greenDefault, blueDefault, lineWidthDefault);
	}

	public void apply(boolean renderOuterShape, boolean renderInnerShape, int outerShapeAlpha,
			int innerShapeAlpha, int red, int green, int blue, float lineWidth)
	{
		this.renderOuterShape = renderOuterShape;
		this.renderInnerShape = renderInnerShape;
		this.outerShapeAlpha = outerShapeAlpha / 255.0F;
		this.innerShapeAlpha = innerShapeAlpha / 255.0F;
		this.red = red / 255.0F;
		this.green = green / 255.0F;
		this.blue = blue / 255.0F;
		this.lineWidth = lineWidth;
	}
	
	public boolean getRenderOuterShapeDefault()
	{
		return renderOuterShapeDefault;
	}
	
	public boolean getRenderInnerShapeDefault()
	{
		return renderInnerShapeDefault;
	}
	
	public int getOuterShapeAlphaDefault()
	{
		return outerShapeAlphaDefault;
	}
	
	public int getInnerShapeAlphaDefault()
	{
		return innerShapeAlphaDefault;
	}
	
	public int getRedDefault()
	{
		return redDefault;
	}
	
	public int getGreenDefault()
	{
		return greenDefault;
	}
	
	public int getBlueDefault()
	{
		return blueDefault;
	}
	
	public float getLineWidthDefault()
	{
		return lineWidthDefault;
	}
	
}
