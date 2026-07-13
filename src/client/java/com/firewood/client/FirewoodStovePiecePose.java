package com.firewood.client;

import com.firewood.block.entity.FirewoodStoveBlockEntity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.util.RandomSource;

/** Six logs in one row along firebox X (cavity x 3–13), pile-style ber piece proportions. */
public final class FirewoodStovePiecePose {
	private static final float CAVITY_X0 = 3.0f / 16.0f;
	private static final float CAVITY_WIDTH = 10.0f / 16.0f;
	private static final float CAVITY_Z = 7.0f / 16.0f;

	private FirewoodStovePiecePose() {
	}

	public static int pileReferenceSlotForRender(int stoveSlot) {
		return stoveSlot;
	}

	public static void translateToStoveCell(PoseStack matrices, int stoveSlot) {
		float cellWidth = CAVITY_WIDTH / (float) FirewoodStoveBlockEntity.FUEL_SLOTS;
		// Model row is +X; BER rotates by -facing.toYRot(), which mirrors X — invert so slot 0 is left after facing.
		int visualColumn = (FirewoodStoveBlockEntity.FUEL_SLOTS - 1) - stoveSlot;
		float x0 = CAVITY_X0 + visualColumn * cellWidth - 4.0f * cellWidth;
		matrices.translate(x0, 1.0f / 16.0f, CAVITY_Z);
	}

	public static void applyStoveLogPose(PoseStack matrices, RandomSource rng, int stoveSlot) {
		matrices.translate(0.5f, FirewoodPiecePose.PIECE_CENTER_Y, FirewoodPiecePose.PIECE_CENTER_Z);
		matrices.mulPose(Axis.YP.rotationDegrees(90.0f));
		matrices.translate(-0.5f, -FirewoodPiecePose.PIECE_CENTER_Y, -FirewoodPiecePose.PIECE_CENTER_Z);
		FirewoodPiecePose.applyPieceVariation(matrices, rng, stoveSlot);
	}

	private static final float[][] FOOD_OFFSETS = {
			{-0.18f, -0.18f},
			{0.18f, -0.18f},
			{-0.18f, 0.18f},
			{0.18f, 0.18f},
	};

	/** Fixed yaw per slot (degrees); varied but not rigid 90° steps like four campfire facings. */
	private static final float[] FOOD_Y_ROT = {25.0f, -55.0f, 70.0f, -20.0f};

	public static void translateToFoodSlot(PoseStack matrices, int foodIndex) {
		float[] offset = FOOD_OFFSETS[foodIndex % FOOD_OFFSETS.length];
		matrices.translate(0.5f + offset[0], 1.0625f, 0.5f + offset[1]);
		matrices.mulPose(Axis.YP.rotationDegrees(FOOD_Y_ROT[foodIndex % FOOD_Y_ROT.length]));
		matrices.mulPose(Axis.XP.rotationDegrees(90.0f));
		matrices.scale(0.375f, 0.375f, 0.375f);
	}
}
