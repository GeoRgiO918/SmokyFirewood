package com.firewood.smoke;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

final class MapSmokeBlockView implements SmokeBlockView {
	private final Map<GridPos, SmokeBlockKind> blocks = new HashMap<>();
	private final Set<GridPos> openSky = new HashSet<>();
	private final int minY;
	private final int height;

	MapSmokeBlockView(int minY, int height) {
		this.minY = minY;
		this.height = height;
	}

	MapSmokeBlockView set(GridPos pos, SmokeBlockKind kind) {
		blocks.put(pos, kind);
		return this;
	}

	void markOpenSky(GridPos pos) {
		openSky.add(pos);
	}

	@Override
	public SmokeBlockKind getKind(GridPos pos) {
		return blocks.getOrDefault(pos, SmokeBlockKind.AIR);
	}

	@Override
	public boolean canSeeSky(GridPos pos) {
		return openSky.contains(pos);
	}

	@Override
	public int getMinBuildHeight() {
		return minY;
	}

	@Override
	public int getMaxBuildHeight() {
		return minY + height;
	}
}
