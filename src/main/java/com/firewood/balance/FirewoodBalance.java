package com.firewood.balance;

public final class FirewoodBalance {
	/** Vanilla furnace/smoker recipe time per output stack. */
	public static final int SMELT_TICKS = 200;
	/** Campfire recipes on the stove cook at half recipe time (smoker-style vs campfire). */
	public static final int STOVE_COOK_TIME_DIVISOR = 2;
	/** Max single-log fuel pieces in the stove firebox. */
	public static final int STOVE_FUEL_SLOTS = 6;
	/** One split log piece: two smelts (400 ticks). */
	public static final int FIREWOOD_FUEL_TICKS = SMELT_TICKS * 2;
	/** One wood chip: 1/9 of a firewood (9 chips craft one block). */
	public static final int WOOD_CHIPS_FUEL_TICKS = FIREWOOD_FUEL_TICKS / 9;
	/** Compressed 9× chips: same burn as one firewood. */
	public static final int WOOD_CHIPS_BLOCK_FUEL_TICKS = FIREWOOD_FUEL_TICKS;
	public static final int SPLIT_ACTION_MAX_DISTANCE_SQ = 8 * 8;

	public static final int SMOKE_PARTICLE_INTERVAL_TICKS = 2;
	public static final int HAZARD_EFFECT_INTERVAL_TICKS = 20;
	public static final int TRAPPED_SMOKE_PARTICLES = 6;
	public static final int TRAPPED_SMOKE_BURST_PARTICLES = 12;
	public static final int VENTED_SMOKE_PARTICLES = 2;
	public static final int VENTED_SIGNAL_SMOKE_PARTICLES = 2;
	public static final int EXTRA_TRAPPED_LARGE_SMOKE_PARTICLES = 4;
	public static final int EXTRA_TRAPPED_LARGE_SMOKE_BURST_PARTICLES = 8;
	public static final int SMOKE_INHALATION_DURATION_TICKS = 140;
	public static final int SMOKE_INHALATION_AMPLIFIER = 0;
	public static final int SMOKE_INHALATION_DAMAGE_INTERVAL = 20;
	public static final int SMOKE_POTION_PARTICLE_INTERVAL = 5;
	public static final int LINGERING_SMOKE_CLOUD_PARTICLE_INTERVAL = 2;
	public static final int SMOKE_POTION_DURATION_TICKS = 3600;
	public static final int CARBON_MONOXIDE_POTION_DURATION_TICKS = 900;
	public static final int BEE_SMOKER_DURATION_TICKS = 600;
	public static final int BEE_SMOKER_PARTICLE_INTERVAL_TICKS = 8;

	public static final float SPLIT_MARKER_BASE_SPEED = 0.04f;
	public static final float SPLIT_MARKER_MAX_EXTRA_SPEED = 0.03f;
	public static final float SPLIT_MARKER_ACCEL_PER_TICK = 1.0f / 1200.0f;

	private FirewoodBalance() {
	}
}
