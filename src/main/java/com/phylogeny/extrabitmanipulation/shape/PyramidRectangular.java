package com.phylogeny.extrabitmanipulation.shape;

/**
 * PyramidRectangular - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 */
public class PyramidRectangular extends SlopedAsymmetricalShape {

	@Override
	protected boolean isPointIn2DShape(float val, float semiDiameter1, float semiDiameter2, float dv1, float dv2) {
		float h = centerY - val;
		float s1 = Math.abs(((h + (inverted ? -semiDiameter1 : semiDiameter1)) * a) / height);
		float s2 = Math.abs(((h + (inverted ? -semiDiameter2 : semiDiameter2)) * c) / height);
		return isPointInRectangle(dv1, dv2, s1, s2);
	}
}