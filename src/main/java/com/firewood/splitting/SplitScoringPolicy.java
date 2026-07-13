package com.firewood.splitting;

/**
 * Shared split scoring rules used by both client UI and server reward logic.
 * Server remains authoritative by recomputing tier from the marker position.
 */
public final class SplitScoringPolicy {
	private static final float EXCELLENT_CENTER_DISTANCE = 0.12f;
	private static final float GOOD_CENTER_DISTANCE = 0.35f;
	private static final float POOR_CENTER_DISTANCE = 0.65f;

	private SplitScoringPolicy() {
	}

	public static float clampMarkerPosition(float markerPosition) {
		return Math.max(0.0f, Math.min(1.0f, markerPosition));
	}

	public static SplitTier resolveTier(float markerPosition) {
		float clamped = clampMarkerPosition(markerPosition);
		float centerDistance = Math.abs(clamped - 0.5f) * 2.0f;
		if (centerDistance < EXCELLENT_CENTER_DISTANCE) {
			return SplitTier.EXCELLENT;
		}
		if (centerDistance < GOOD_CENTER_DISTANCE) {
			return SplitTier.GOOD;
		}
		if (centerDistance < POOR_CENTER_DISTANCE) {
			return SplitTier.POOR;
		}
		return SplitTier.MISS;
	}
}
