package com.firewood.smoke;

public interface SmokeBlockView {
	SmokeBlockKind getKind(GridPos pos);

	boolean canSeeSky(GridPos pos);

	int getMinBuildHeight();

	int getMaxBuildHeight();
}
