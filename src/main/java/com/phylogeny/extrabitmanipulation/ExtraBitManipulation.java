package com.phylogeny.extrabitmanipulation;

import com.phylogeny.extrabitmanipulation.api.ChiselsAndBitsAPIAccess;
import com.phylogeny.extrabitmanipulation.init.BlocksExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ItemsExtraBitManipulation;
import com.phylogeny.extrabitmanipulation.init.ModItemGroups;
import com.phylogeny.extrabitmanipulation.network.PacketRegistration;
import com.phylogeny.extrabitmanipulation.screen.ModScreenHandlers;
import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ExtraBitManipulation implements ModInitializer {
	public static final String MOD_ID = "extrabitmanipulation";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Initializing Extra Bit Manipulation");

		// 레지스트리 등록
		BlocksExtraBitManipulation.register();
		ItemsExtraBitManipulation.register();

		// Creative 탭 등록
		ModItemGroups.register();

		// Screen Handler 등록
		ModScreenHandlers.register();

		// ChiselsAndBits API 초기화
		ChiselsAndBitsAPIAccess.initialize();

		// 네트워킹 등록
		// 네트워킹 등록
		PacketRegistration.init();

		// 이벤트 핸들러 초기화
		com.phylogeny.extrabitmanipulation.armor.capability.ArmorEventHandler.init();

		// 이벤트 핸들러 초기화
		com.phylogeny.extrabitmanipulation.armor.capability.ArmorEventHandler.init();

		LOGGER.info("Extra Bit Manipulation initialization complete");
	}
}
