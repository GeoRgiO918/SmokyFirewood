package com.firewood.block;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Matches {@code PoseStack} Y rotation used by pile/rack BER: {@code Axis.YP.rotationDegrees(-facing.toYRot())}.
 */
public final class BlockShapeRotation {
	private BlockShapeRotation() {
	}

	public static VoxelShape rotateHorizontal(VoxelShape shape, Direction facing) {
		return rotateY(shape, -facing.toYRot());
	}

	public static VoxelShape rotateY(VoxelShape shape, float degrees) {
		float normalized = normalizeDegrees(degrees);
		if (normalized == 0.0f) {
			return shape;
		}
		VoxelShape rotated = Shapes.empty();
		for (AABB box : shape.toAabbs()) {
			rotated = Shapes.or(rotated, Shapes.create(rotateBoxY(box, normalized)));
		}
		return rotated;
	}

	private static float normalizeDegrees(float degrees) {
		float wrapped = degrees % 360.0f;
		if (wrapped <= -180.0f) {
			wrapped += 360.0f;
		} else if (wrapped > 180.0f) {
			wrapped -= 360.0f;
		}
		return Math.abs(wrapped) < 1.0e-4f ? 0.0f : wrapped;
	}

	private static AABB rotateBoxY(AABB box, float degrees) {
		float radians = (float) Math.toRadians(degrees);
		float cos = (float) Math.cos(radians);
		float sin = (float) Math.sin(radians);
		double minX = 1.0;
		double minZ = 1.0;
		double maxX = 0.0;
		double maxZ = 0.0;
		double[] xs = {box.minX, box.minX, box.maxX, box.maxX};
		double[] zs = {box.minZ, box.maxZ, box.minZ, box.maxZ};
		for (int i = 0; i < 4; i++) {
			double x = xs[i] - 0.5;
			double z = zs[i] - 0.5;
			double rotatedX = 0.5 + x * cos + z * sin;
			double rotatedZ = 0.5 - x * sin + z * cos;
			minX = Math.min(minX, rotatedX);
			maxX = Math.max(maxX, rotatedX);
			minZ = Math.min(minZ, rotatedZ);
			maxZ = Math.max(maxZ, rotatedZ);
		}
		return new AABB(minX, box.minY, minZ, maxX, box.maxY, maxZ);
	}
}
