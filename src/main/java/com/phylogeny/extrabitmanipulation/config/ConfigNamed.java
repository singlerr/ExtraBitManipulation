package com.phylogeny.extrabitmanipulation.config;

/**
 * ConfigNamed - Fabric 1.20.4 (Mojang Official Mappings)
 * 
 * 이름이 있는 설정 항목 인터페이스
 */
public interface ConfigNamed {

	/**
	 * 설정 항목의 이름
	 */
	String getName();

	/**
	 * 설정 항목의 키 (저장/로드용)
	 */
	default String getKey() {
		return getName().toLowerCase().replace(" ", "_");
	}
}