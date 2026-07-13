package com.firewood.mixin;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.entity.AreaEffectCloud;

@Mixin(AreaEffectCloud.class)
public interface AreaEffectCloudAccessor {
	@Accessor("DATA_PARTICLE")
	static EntityDataAccessor<ParticleOptions> firewood$dataParticle() {
		throw new AssertionError();
	}
}
