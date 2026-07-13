package com.firewood.firewood;

/**
 * Single place for how many single logs fit in one block (pile) and on the rack (one rack slot = one pile cell).
 * <p>
 * Early design / {@code docs/mod.md} scope used {@value #EARLY_DESIGN_MAX_LOGS} logs per block; implementation uses
 * {@value #MAX_LOGS} in an {@value #STRIPS_ALONG_Z}×{@value #ROWS_ALONG_Y} voxel grid. The literal {@code 8} in layout
 * math is strips along Z, not the old cap.
 * <p>
 * <b>If you change {@link #MAX_LOGS}</b> (or grid width): update Java ({@code FirewoodPileBlock}, {@code FirewoodRackBlockEntity},
 * rack render state/renderer), run {@code scripts/gen_firewood_pile_assets.py}, refresh {@code assets/.../blockstates}
 * and pile models, comparator math, and both {@code docs/mod.md} and {@code docs/fabric-minecraft-api.md}.
 */
public final class FirewoodStackInBlockLimits {
	private FirewoodStackInBlockLimits() {
	}

	/** Original written scope (candles / sea pickle style); kept for doc cross-reference only. */
	public static final int EARLY_DESIGN_MAX_LOGS = 8;

	/** Current max single logs in one pile block and rack slot count (must stay aligned). */
	public static final int MAX_LOGS = 32;

	/** Voxel strips along block Z per row (8 in an 8×4 grid). Not the same as {@link #MAX_LOGS}. */
	public static final int STRIPS_ALONG_Z = 8;

	/** Voxel rows along block Y; must equal {@link #MAX_LOGS} / {@link #STRIPS_ALONG_Z}. */
	public static final int ROWS_ALONG_Y = MAX_LOGS / STRIPS_ALONG_Z;
}
