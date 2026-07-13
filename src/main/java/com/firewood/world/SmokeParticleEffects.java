package com.firewood.world;

import com.firewood.registry.ModParticles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;

public final class SmokeParticleEffects {
	private SmokeParticleEffects() {
	}

	public static void spawnEntityPlume(ServerLevel level, LivingEntity entity, int count) {
		spawnPlume(
				level,
				ModParticles.FIREWOOD_SMOKE,
				entity.getX(),
				entity.getY() + entity.getBbHeight() * 0.35,
				entity.getZ(),
				entity.getBbWidth() * 0.55,
				entity.getBbHeight() * 0.45,
				count,
				0.06,
				false
		);
	}

	public static void spawnCloudPlume(ServerLevel level, double x, double y, double z, float radius, int count) {
		spawnPlume(
				level,
				ModParticles.FIREWOOD_SMOKE,
				x,
				y,
				z,
				radius * 0.75,
				Math.min(1.25, radius * 0.65),
				count,
				0.07,
				true
		);
	}

	private static void spawnPlume(
			ServerLevel level,
			ParticleOptions particle,
			double centerX,
			double centerY,
			double centerZ,
			double spreadXZ,
			double spreadY,
			int count,
			double upwardSpeed,
			boolean verticalOnly
	) {
		RandomSource random = level.getRandom();
		for (int i = 0; i < count; i++) {
			double x = centerX + (random.nextDouble() - 0.5) * spreadXZ * 2.0;
			double y = centerY + random.nextDouble() * spreadY;
			double z = centerZ + (random.nextDouble() - 0.5) * spreadXZ * 2.0;
			double xSpeed = verticalOnly ? 0.0 : (random.nextDouble() - 0.5) * 0.01;
			double zSpeed = verticalOnly ? 0.0 : (random.nextDouble() - 0.5) * 0.01;
			double ySpeed = upwardSpeed + random.nextFloat() / 500.0F;
			level.sendParticles(particle, x, y, z, 0, xSpeed, ySpeed, zSpeed, 1.0);
		}
	}
}
