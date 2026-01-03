package com.phylogeny.extrabitmanipulation.api.jei;

import net.minecraft.util.Identifier;
import com.phylogeny.extrabitmanipulation.ExtraBitManipulation;

/**
 * CycleTimer - Fabric 1.20.4 포팅
 * 
 * JEI 레시피 표시용 사이클 타이머
 */
public class CycleTimer {

	private final int cycleTime;
	private long lastCycleTime;
	private int currentIndex;

	public CycleTimer(int cycleTimeMs) {
		this.cycleTime = cycleTimeMs;
		this.lastCycleTime = System.currentTimeMillis();
		this.currentIndex = 0;
	}

	public int getCycleIndex(int maxIndex) {
		long currentTime = System.currentTimeMillis();
		if (currentTime - lastCycleTime >= cycleTime) {
			lastCycleTime = currentTime;
			currentIndex = (currentIndex + 1) % maxIndex;
		}
		return currentIndex;
	}

	public void reset() {
		currentIndex = 0;
		lastCycleTime = System.currentTimeMillis();
	}
}