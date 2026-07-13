package com.firewood.effect;

import com.firewood.balance.FirewoodBalance;
import com.firewood.registry.ModEffects;
import com.firewood.world.SmokeParticleEffects;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

public final class SmokeInhalationMobEffect extends MobEffect {
	public SmokeInhalationMobEffect() {
		super(MobEffectCategory.HARMFUL, 0x252525);
	}

	@Override
	public boolean applyEffectTick(ServerLevel level, LivingEntity entity, int amplifier) {
		SmokeParticleEffects.spawnEntityPlume(level, entity, 2 + amplifier);
		MobEffectInstance active = entity.getEffect(ModEffects.SMOKE_INHALATION);
		if (active != null && active.getDuration() % FirewoodBalance.SMOKE_INHALATION_DAMAGE_INTERVAL == 0) {
			float damage = 1.0f + (amplifier * 0.5f);
			entity.hurtServer(level, level.damageSources().magic(), damage);
		}
		return true;
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
		return duration % FirewoodBalance.SMOKE_POTION_PARTICLE_INTERVAL == 0;
	}
}
