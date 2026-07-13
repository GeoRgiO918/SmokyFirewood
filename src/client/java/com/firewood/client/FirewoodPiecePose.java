package com.firewood.client;

import com.firewood.firewood.FirewoodStackInBlockLimits;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.util.RandomSource;

/**
 * Shared cell layout + slight pose wobble for one firewood voxel (pile + rack BER).
 * Texture crop: {@code firewood_ber_piece} JSON. Do <b>not</b> add {@code Axis.XP} quarter-turns here — they make end
 * grain look rotated ~90° vs neighbours; keep only small {@code Axis.ZP} tilt around the piece centre.
 */
public final class FirewoodPiecePose {
	private FirewoodPiecePose() {
	}

	public static final float PIECE_CENTER_Y = 0.125f;
	public static final float PIECE_CENTER_Z = 0.0625f;

	private static final float Z_WOBBLE_DEG = 5.0f;

	/** Move origin to pile/rack cell for {@code slot} (row along Y, col along Z). */
	public static void translateToCell(PoseStack matrices, int slot) {
		int row = slot / FirewoodStackInBlockLimits.STRIPS_ALONG_Z;
		int col = slot % FirewoodStackInBlockLimits.STRIPS_ALONG_Z;
		float y0 = row / (float) FirewoodStackInBlockLimits.ROWS_ALONG_Y;
		float z0 = col / (float) FirewoodStackInBlockLimits.STRIPS_ALONG_Z;
		matrices.translate(0.0f, y0, z0);
	}

	/**
	 * Light Z jitter, small roll around Z at piece centre (subtle “not factory” look). Stable RNG from
	 * {@link FirewoodBerPieceVisual} seeds. No XP/YP 90° steps — those skew end caps vs adjacent logs.
	 */
	public static void applyPieceVariation(PoseStack matrices, RandomSource rng, int slotDepthBiasIndex) {
		matrices.translate(0.0f, 0.0f, (rng.nextFloat() - 0.5f) * (1.0f / 16.0f));

		matrices.translate(0.5f, PIECE_CENTER_Y, PIECE_CENTER_Z);
		matrices.mulPose(Axis.ZP.rotationDegrees((rng.nextFloat() - 0.5f) * 2.0f * Z_WOBBLE_DEG));
		matrices.translate(-0.5f, -PIECE_CENTER_Y, -PIECE_CENTER_Z);

		matrices.translate(0.0f, slotDepthBiasIndex * (1.0f / 8192.0f), 0.0f);
	}
}
