package com.phylogeny.extrabitmanipulation.api;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;

/**
 * ChiselsAndBits API 접근 클래스
 * 
 * Forge 버전에서는 @ChiselsAndBitsAddon 어노테이션을 사용했지만,
 * Fabric 버전에서는 다른 방식으로 API를 획득합니다.
 */
import mod.chiselsandbits.api.IChiselAndBitsAPI;
import mod.chiselsandbits.api.ChiselsAndBitsAddon;

/**
 * ChiselsAndBits API 접근 클래스
 */
public class ChiselsAndBitsAPIAccess {
	public static IChiselAndBitsAPI apiInstance;

	public static void initialize() {
		// API initialization logic (Fabric)
		// Usually done via entrypoint or event, but for now we expect it to be injected
		// or retrieved
		// Placeholder: ModComponents might provide it or it's a service
	}

	// Called by C&B via entrypoint if we were an addon, but in Fabric we might
	// check API
	public static void setApi(IChiselAndBitsAPI api) {
		apiInstance = api;
	}

	public static IChiselAndBitsAPI getApiInstance() {
		return apiInstance;
	}

	// Alias for getApiInstance to match some usages if any
	public static IChiselAndBitsAPI getApi() {
		return apiInstance;
	}

	public static boolean isApiAvailable() {
		return apiInstance != null;
	}
}