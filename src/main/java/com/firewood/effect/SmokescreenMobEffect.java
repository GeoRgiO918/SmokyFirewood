package com.firewood.effect;

import com.firewood.balance.FirewoodBalance;
import com.firewood.world.SmokeParticleEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public final class SmokescreenMobEffect extends MobEffect {
	public SmokescreenMobEffect() {
		super(MobEffectCategory.NEUTRAL, 0x9E9E9E);
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		SmokeParticleEffects.spawnEntityPlume(level, entity, 3 + amplifier);
		return true;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration % FirewoodBalance.SMOKE_POTION_PARTICLE_INTERVAL == 0;
	}
}
