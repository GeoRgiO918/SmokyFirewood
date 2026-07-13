package com.firewood.world;

import com.firewood.balance.FirewoodBalance;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;

public final class HiveSmokerHelper {
	private record SmokedHiveKey(ResourceKey<Level> dimension, BlockPos pos) {
	}

	private static final Map<SmokedHiveKey, Long> smokedUntilTick = new HashMap<>();

	private HiveSmokerHelper() {
	}

	public static void smokeHive(Level level, BlockPos pos, long untilTick) {
		pruneExpired(level.getGameTime());
		smokedUntilTick.put(new SmokedHiveKey(level.dimension(), pos.immutable()), untilTick);
	}

	public static boolean isSmoked(Level level, BlockPos pos) {
		long now = level.getGameTime();
		pruneExpired(now);
		Long until = smokedUntilTick.get(new SmokedHiveKey(level.dimension(), pos.immutable()));
		return until != null && now < until;
	}

	public static void spawnBurstSmoke(ServerLevel level, BlockPos pos) {
		RandomSource random = level.getRandom();
		for (int i = 0; i < 10; i++) {
			spawnSmokeParticle(level, pos, random, 0.12, 0.08);
		}
	}

	public static void tickSmokeParticles(ServerLevel level) {
		long now = level.getGameTime();
		if (now % FirewoodBalance.BEE_SMOKER_PARTICLE_INTERVAL_TICKS != 0) {
			return;
		}

		pruneExpired(now);
		ResourceKey<Level> dimension = level.dimension();
		List<BlockPos> activeHives = new ArrayList<>();
		for (Map.Entry<SmokedHiveKey, Long> entry : smokedUntilTick.entrySet()) {
			SmokedHiveKey key = entry.getKey();
			if (key.dimension().equals(dimension) && now < entry.getValue()) {
				activeHives.add(key.pos());
			}
		}

		RandomSource random = level.getRandom();
		for (BlockPos pos : activeHives) {
			spawnSmokeParticle(level, pos, random, 0.07, 0.05);
			if (random.nextFloat() < 0.35f) {
				spawnSmokeParticle(level, pos, random, 0.05, 0.04);
			}
		}
	}

	private static void spawnSmokeParticle(ServerLevel level, BlockPos pos, RandomSource random, double upwardSpeed, double spread) {
		double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.55;
		double y = pos.getY() + 0.15 + random.nextDouble() * 0.55;
		double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.55;
		level.sendParticles(
				ParticleTypes.CAMPFIRE_COSY_SMOKE,
				x,
				y,
				z,
				1,
				(random.nextDouble() - 0.5) * spread,
				upwardSpeed,
				(random.nextDouble() - 0.5) * spread,
				0.01
		);
		if (random.nextFloat() < 0.4f) {
			level.sendParticles(
					ParticleTypes.SMOKE,
					x,
					y,
					z,
					1,
					(random.nextDouble() - 0.5) * spread * 0.5,
					upwardSpeed * 0.5,
					(random.nextDouble() - 0.5) * spread * 0.5,
					0.005
			);
		}
	}

	private static void pruneExpired(long now) {
		Iterator<Map.Entry<SmokedHiveKey, Long>> iterator = smokedUntilTick.entrySet().iterator();
		while (iterator.hasNext()) {
			if (iterator.next().getValue() <= now) {
				iterator.remove();
			}
		}
	}
}
