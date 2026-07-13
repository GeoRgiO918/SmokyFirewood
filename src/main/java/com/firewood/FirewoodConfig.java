package com.firewood;

/**
 * Runtime toggles (future: Cloth Config / JSON).
 */
public final class FirewoodConfig {
	private FirewoodConfig() {
	}

	/** Glass blocks let smoke rise through the column when true. */
	public static boolean ventThroughGlass = true;

	public static int hazardHorizontalRadius = 10;

	public static int hazardVerticalRadius = 6;

	/** Maximum total connected chimney-path length before smoke starts trapping. */
	public static int chimneyTraceLengthLimit = 24;

	/** Extra smoke particles while burning with poor ventilation. */
	public static boolean extraSmokeWhenTrapped = true;

	/** Smoke load produced by one active source per smoke tick. */
	public static float smokeLoadPerSource = 1.0f;

	/** Maximum smoke load one outlet cap can vent per smoke tick. */
	public static float maxSmokeLoadPerCap = 8.0f;
}
