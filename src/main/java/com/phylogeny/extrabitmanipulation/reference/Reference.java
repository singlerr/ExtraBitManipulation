package com.phylogeny.extrabitmanipulation.reference;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;

/**
 * Reference - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 모드 기본 상수들
 */
public class Reference {
	public static final String MOD_ID = ExtraBitManipulation.MOD_ID;
	public static final String MOD_NAME = "Extra Bit Manipulation";
	public static final String MOD_PATH = "com.phylogeny." + MOD_ID;
	public static final String VERSION = "@VERSION@";

	// Fabric에서는 fabric.mod.json에 정의됨
	public static final String MC_VERSIONS_ACCEPTED = "1.20.4";

	// 의존성 모드 ID들
	public static final String CHISELS_AND_BITS_ID = ChiselsAndBitsReferences.MOD_ID;
}