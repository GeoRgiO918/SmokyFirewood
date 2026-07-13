package com.firewood.world;

import com.firewood.balance.FirewoodBalance;
import com.firewood.FirewoodConfig;
import com.firewood.registry.ModBlocks;
import com.firewood.registry.ModEffects;
import com.firewood.registry.ModParticles;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.HashMap;
import java.util.Map;

public final class BurnerEffects {
	private static final float LOAD_EPSILON = 1.0E-4F;
	private static long lastSmokeLoadTick = Long.MIN_VALUE;
	private static final Map<CapLoadKey, Float> smokeLoadByCap = new HashMap<>();
	private static final Map<ResourceKey<Level>, ServerLevel> capEmissionLevels = new HashMap<>();

	private record CapLoadKey(ResourceKey<Level> dimension, BlockPos capPos) {
	}

	private BurnerEffects() {
	}

	public static void applySmokeAndHazard(ServerLevel level, BlockPos burnerPos, BlockPos exhaustPos, boolean burning) {
		applySmokeAndHazard(level, burnerPos, exhaustPos, burning, true, false);
	}

	public static void applyCampfireSmokeAndHazard(ServerLevel level, BlockPos burnerPos, BlockPos exhaustPos, boolean burning) {
		applySmokeAndHazard(level, burnerPos, exhaustPos, burning, true, true);
	}

	public static void applySmokeAndHazard(
			ServerLevel level,
			BlockPos burnerPos,
			BlockPos exhaustPos,
			boolean burning,
			boolean emitCapParticles,
			boolean vanillaSourceSmoke
	) {
		if (!burning) {
			return;
		}

		long time = level.getGameTime();
		if (time % FirewoodBalance.SMOKE_PARTICLE_INTERVAL_TICKS != 0) {
			return;
		}

		VentilationHelper.SmokeFlowResult smoke = vanillaSourceSmoke
				? VentilationHelper.traceSmokeFlow(level, exhaustPos)
				: VentilationHelper.traceBurnerSmokeFlow(level, burnerPos, exhaustPos);
		boolean ventOk = smoke.ventedToSky();
		boolean blocked = smoke.blocked();
		BlockPos blockedPos = smoke.blockedPos();
		boolean applyHazardTick = time % FirewoodBalance.HAZARD_EFFECT_INTERVAL_TICKS == 0;
		resetSmokeLoadCacheIfNeeded(time);

		double sourceX = burnerPos.getX() + 0.5;
		double sourceZ = burnerPos.getZ() + 0.5;
		double sourceY = burnerPos.getY() + 1.05;
		boolean sourceInsidePipe = ModBlocks.isSmokeNode(level.getBlockState(exhaustPos));
		boolean sourceDucted = sourceInsidePipe
				|| (!vanillaSourceSmoke && VentilationHelper.hasSmokeConnection(level, burnerPos, exhaustPos));
		BlockPos firstPipeEntry = smoke.firstPipeEntry();
		boolean emitModSourcePlume = !vanillaSourceSmoke;
		boolean horizontalPipeEntry = isHorizontalPipeEntry(burnerPos, exhaustPos, firstPipeEntry);
		boolean hasVisibleGapBeforePipe = firstPipeEntry == null
				|| (!sourceInsidePipe && firstPipeEntry.getY() > exhaustPos.getY());
		if (emitModSourcePlume && !sourceDucted && hasVisibleGapBeforePipe) {
			spawnCampfirePlume(level, ModParticles.FIREWOOD_SMOKE, sourceX, sourceY, sourceZ, 2, 0.07);
			if (applyHazardTick && !blocked) {
				applySmokeInhalationInBox(level, smokePlumeBox(sourceX, sourceY, sourceZ));
			}
		}
		if (emitModSourcePlume && firstPipeEntry != null && !sourceInsidePipe && !horizontalPipeEntry && hasVisibleGapBeforePipe) {
			double intakeX = firstPipeEntry.getX() + 0.5;
			double intakeZ = firstPipeEntry.getZ() + 0.5;
			double intakeY = firstPipeEntry.getY() + 0.12;
			spawnCampfirePlume(level, ModParticles.FIREWOOD_SMOKE, intakeX, intakeY, intakeZ, 1, 0.05);
		} else if (vanillaSourceSmoke && applyHazardTick && !sourceInsidePipe && !blocked) {
			applySmokeInhalationInBox(level, smokePlumeBox(sourceX, sourceY, sourceZ));
		}

		// Emit from all valid cap outlets regardless of what happens later in upper segments.
		if (!smoke.outletCaps().isEmpty()) {
			float capLimit = Math.max(0.1F, FirewoodConfig.maxSmokeLoadPerCap);
			float perCapSourceLoad = FirewoodConfig.smokeLoadPerSource / smoke.outletCaps().size();
			boolean overloaded = false;
			for (BlockPos outletCap : smoke.outletCaps()) {
				float totalCapLoad = addSmokeLoad(level, outletCap, perCapSourceLoad);
				if (totalCapLoad > capLimit + LOAD_EPSILON) {
					overloaded = true;
				}
				if (applyHazardTick) {
					double cx = outletCap.getX() + 0.5;
					double ez = outletCap.getZ() + 0.5;
					double py = outletCap.getY() + 0.95;
					applySmokeInhalationInBox(level, smokePlumeBox(cx, py, ez));
				}
			}
			if (emitCapParticles) {
				scheduleCapSmokeEmission(level);
			}
			if (overloaded) {
				blocked = true;
				if (blockedPos == null) {
					blockedPos = firstPipeEntry != null ? firstPipeEntry.below() : exhaustPos;
				}
			}
		} else if (ventOk && smoke.skySamplePos() != null && !sourceDucted) {
			// Direct open-sky venting without pipe outlet.
			if (emitModSourcePlume) {
				double cx = smoke.skySamplePos().getX() + 0.5;
				double ez = smoke.skySamplePos().getZ() + 0.5;
				double py = smoke.skySamplePos().getY() + 0.95;
				spawnCampfirePlume(level, ModParticles.FIREWOOD_SIGNAL_SMOKE, cx, py + 0.2, ez, FirewoodBalance.VENTED_SIGNAL_SMOKE_PARTICLES, 0.07);
				spawnCampfirePlume(level, ModParticles.FIREWOOD_SMOKE, cx, py, ez, FirewoodBalance.VENTED_SMOKE_PARTICLES, 0.07);
				if (applyHazardTick) {
					applySmokeInhalationInBox(level, smokePlumeBox(cx, py, ez));
				}
			}
		}

		if (emitCapParticles && blocked && blockedPos != null) {
			BlockPos trappedVisualPos = trappedSmokeVisualPos(burnerPos, blockedPos, vanillaSourceSmoke);
			double cx = trappedVisualPos.getX() + 0.5;
			double ez = trappedVisualPos.getZ() + 0.5;
			double py = trappedVisualPos.getY() + 0.15;
			// Trapped smoke: denser and wider sideways spread under the obstacle.
			level.sendParticles(
					ModParticles.FIREWOOD_SMOKE,
					cx,
					py,
					ez,
					FirewoodBalance.TRAPPED_SMOKE_PARTICLES + FirewoodBalance.TRAPPED_SMOKE_BURST_PARTICLES,
					0.38,
					0.12,
					0.38,
					0.005
			);
		}

		if (!blocked) {
			return;
		}

		if (emitCapParticles && FirewoodConfig.extraSmokeWhenTrapped) {
			if (blockedPos == null) {
				return;
			}
			BlockPos trappedVisualPos = trappedSmokeVisualPos(burnerPos, blockedPos, vanillaSourceSmoke);
			double cx = trappedVisualPos.getX() + 0.5;
			double ez = trappedVisualPos.getZ() + 0.5;
			double py = trappedVisualPos.getY() + 0.15;
			level.sendParticles(
					ParticleTypes.LARGE_SMOKE,
					cx,
					py + 0.05,
					ez,
					FirewoodBalance.EXTRA_TRAPPED_LARGE_SMOKE_PARTICLES + FirewoodBalance.EXTRA_TRAPPED_LARGE_SMOKE_BURST_PARTICLES,
					0.5,
					0.22,
					0.5,
					0.008
			);
		}

		if (!applyHazardTick) {
			return;
		}
		if (blockedPos == null) {
			return;
		}

		BlockPos hazardOrigin = trappedSmokeVisualPos(burnerPos, blockedPos, vanillaSourceSmoke);
		AABB trappedSmokeZone = new AABB(hazardOrigin).inflate(
				FirewoodConfig.hazardHorizontalRadius,
				FirewoodConfig.hazardVerticalRadius,
				FirewoodConfig.hazardHorizontalRadius
		);
		applySmokeInhalationInBox(level, trappedSmokeZone);
	}

	private static BlockPos trappedSmokeVisualPos(BlockPos burnerPos, BlockPos blockedPos, boolean vanillaSourceSmoke) {
		if (!vanillaSourceSmoke || blockedPos.getY() <= burnerPos.getY()) {
			return blockedPos;
		}
		return burnerPos;
	}

	private static boolean isHorizontalPipeEntry(BlockPos burnerPos, BlockPos exhaustPos, BlockPos firstPipeEntry) {
		if (firstPipeEntry == null) {
			return false;
		}
		if (firstPipeEntry.getY() > exhaustPos.getY()) {
			return false;
		}
		return firstPipeEntry.getX() != burnerPos.getX() || firstPipeEntry.getZ() != burnerPos.getZ();
	}

	private static void resetSmokeLoadCacheIfNeeded(long tick) {
		if (lastSmokeLoadTick != tick) {
			lastSmokeLoadTick = tick;
			smokeLoadByCap.clear();
		}
	}

	private static float addSmokeLoad(ServerLevel level, BlockPos capPos, float sourceShare) {
		CapLoadKey key = new CapLoadKey(level.dimension(), capPos.immutable());
		float total = smokeLoadByCap.getOrDefault(key, 0.0F) + sourceShare;
		smokeLoadByCap.put(key, total);
		return total;
	}

	private static void scheduleCapSmokeEmission(ServerLevel level) {
		capEmissionLevels.put(level.dimension(), level);
	}

	/**
	 * Emit cap smoke once per tick after all sources have accumulated load.
	 * Without this, N sources each spawn at every cap and visually multiply density.
	 */
	public static void flushCapSmokeEmissions(ServerLevel level) {
		if (!capEmissionLevels.containsKey(level.dimension())) {
			return;
		}
		capEmissionLevels.remove(level.dimension());

		ResourceKey<Level> dimension = level.dimension();
		for (Map.Entry<CapLoadKey, Float> entry : smokeLoadByCap.entrySet()) {
			CapLoadKey key = entry.getKey();
			if (!key.dimension().equals(dimension)) {
				continue;
			}
			emitCapSmoke(level, key.capPos(), entry.getValue());
		}
	}

	private static void emitCapSmoke(ServerLevel level, BlockPos outletCap, float totalCapLoad) {
		SimpleParticleType signalParticle = ModParticles.smokeByIntensity(totalCapLoad, true);
		SimpleParticleType smokeParticle = ModParticles.smokeByIntensity(totalCapLoad, false);
		double cx = outletCap.getX() + 0.5;
		double ez = outletCap.getZ() + 0.5;
		double py = outletCap.getY() + 0.95;
		int signalCount = scaledSignalParticleCount(FirewoodBalance.VENTED_SIGNAL_SMOKE_PARTICLES, totalCapLoad);
		int smokeCount = scaledSmokeParticleCount(FirewoodBalance.VENTED_SMOKE_PARTICLES, totalCapLoad);
		if (signalCount > 0) {
			spawnCampfirePlume(level, signalParticle, cx, py + 0.2, ez, signalCount, 0.07);
		}
		spawnCampfirePlume(level, smokeParticle, cx, py, ez, smokeCount, 0.07);
	}

	private static int scaledParticleCount(int baseCount, float smokeLoad) {
		float multiplier = Mth.clamp(smokeLoad, 1.0F, 8.0F);
		return Math.max(1, Mth.ceil(baseCount * multiplier));
	}

	private static int scaledSmokeParticleCount(int baseCount, float smokeLoad) {
		if (smokeLoad <= 1.0F) {
			return 1;
		}
		return scaledParticleCount(baseCount, smokeLoad);
	}

	private static int scaledSignalParticleCount(int baseCount, float smokeLoad) {
		if (smokeLoad < 4.0F) {
			return 0;
		}
		float scaledLoad = 1.0F + (smokeLoad - 4.0F) * 0.5F;
		return scaledParticleCount(baseCount, scaledLoad);
	}

	private static void spawnCampfirePlume(
			ServerLevel level,
			ParticleOptions particle,
			double baseX,
			double baseY,
			double baseZ,
			int count,
			double upwardSpeed
	) {
		RandomSource random = level.getRandom();
		for (int i = 0; i < count; i++) {
			double x = baseX + (random.nextDouble() - 0.5) * 0.14;
			double y = baseY + random.nextDouble() * 0.35;
			double z = baseZ + (random.nextDouble() - 0.5) * 0.14;
			double xSpeed = (random.nextDouble() - 0.5) * 0.01;
			double zSpeed = (random.nextDouble() - 0.5) * 0.01;
			double ySpeed = upwardSpeed + random.nextFloat() / 500.0F;
			level.sendParticles(particle, x, y, z, 0, xSpeed, ySpeed, zSpeed, 1.0);
		}
	}

	private static AABB smokePlumeBox(double x, double y, double z) {
		return new AABB(
				x - 0.7,
				y - 0.2,
				z - 0.7,
				x + 0.7,
				y + 1.8,
				z + 0.7
		);
	}

	private static void applySmokeInhalationInBox(ServerLevel level, AABB box) {
		for (LivingEntity livingEntity : level.getEntitiesOfClass(LivingEntity.class, box, LivingEntity::isAlive)) {
			if (livingEntity.getType() == EntityType.BEE) {
				continue;
			}
			livingEntity.addEffect(new MobEffectInstance(
					ModEffects.SMOKE_INHALATION,
					FirewoodBalance.SMOKE_INHALATION_DURATION_TICKS,
					FirewoodBalance.SMOKE_INHALATION_AMPLIFIER,
					false,
					false,
					true
			));
		}
	}
}
