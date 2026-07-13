package com.firewood.mixin;

import com.firewood.balance.FirewoodBalance;
import com.firewood.potion.SmokePotionUtils;
import com.firewood.registry.ModParticles;
import com.firewood.world.SmokeParticleEffects;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.item.alchemy.PotionContents;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AreaEffectCloud.class)
public abstract class AreaEffectCloudMixin {
	@Shadow
	private PotionContents potionContents;

	@Inject(method = "setPotionContents", at = @At("TAIL"))
	private void firewood$smokeCloudParticleOnSet(PotionContents contents, CallbackInfo ci) {
		firewood$applySmokeParticle();
	}

	@Inject(method = "updateParticle", at = @At("TAIL"))
	private void firewood$smokeCloudParticleOnUpdate(CallbackInfo ci) {
		firewood$applySmokeParticle();
	}

	@Inject(method = "tick", at = @At("TAIL"))
	private void firewood$serverSmokePlume(CallbackInfo ci) {
		AreaEffectCloud cloud = (AreaEffectCloud) (Object) this;
		if (cloud.level().isClientSide() || !(cloud.level() instanceof ServerLevel serverLevel)) {
			return;
		}
		if (!SmokePotionUtils.usesSmokeParticles(this.potionContents) || cloud.isWaiting()) {
			return;
		}
		if (cloud.tickCount % FirewoodBalance.LINGERING_SMOKE_CLOUD_PARTICLE_INTERVAL != 0) {
			return;
		}

		float radius = cloud.getRadius();
		if (radius <= 0.0F) {
			return;
		}

		int count = Mth.clamp((int) (radius * 3.0F), 2, 10);
		SmokeParticleEffects.spawnCloudPlume(serverLevel, cloud.getX(), cloud.getY() + 0.05, cloud.getZ(), radius, count);
	}

	@Inject(method = "clientTick", at = @At("HEAD"), cancellable = true)
	private void firewood$skipFlatClientSmoke(CallbackInfo ci) {
		AreaEffectCloud cloud = (AreaEffectCloud) (Object) this;
		if (SmokePotionUtils.usesSmokeParticles(this.potionContents) || firewood$usesCustomSmokeParticle(cloud)) {
			ci.cancel();
		}
	}

	private void firewood$applySmokeParticle() {
		if (SmokePotionUtils.usesSmokeParticles(this.potionContents)) {
			AreaEffectCloud cloud = (AreaEffectCloud) (Object) this;
			cloud.getEntityData().set(AreaEffectCloudAccessor.firewood$dataParticle(), ModParticles.FIREWOOD_SMOKE);
		}
	}

	private boolean firewood$usesCustomSmokeParticle(AreaEffectCloud cloud) {
		ParticleOptions particle = cloud.getEntityData().get(AreaEffectCloudAccessor.firewood$dataParticle());
		return particle == ModParticles.FIREWOOD_SMOKE || particle == ModParticles.FIREWOOD_SIGNAL_SMOKE;
	}
}
