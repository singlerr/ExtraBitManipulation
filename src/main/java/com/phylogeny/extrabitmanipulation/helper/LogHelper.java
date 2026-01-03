package com.phylogeny.extrabitmanipulation.helper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;

/**
 * LogHelper - Fabric 1.20.4 포팅 (Mojang Official Mappings)
 * 
 * 로깅 유틸리티 클래스
 */
public class LogHelper {
	private static final Logger LOGGER = LoggerFactory.getLogger(ExtraBitManipulation.MOD_ID);

	public static Logger getLogger() {
		return LOGGER;
	}
}