package com.firewood.client.particle;

import com.firewood.registry.ModParticles;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.RandomSource;

public final class FirewoodSmokeParticle extends SingleQuadParticle {
	private static final int COSY_LIFETIME_MIN = 80;
	private static final int COSY_LIFETIME_SPREAD = 50;
	private static final int SIGNAL_LIFETIME_MIN = 280;
	private static final int SIGNAL_LIFETIME_SPREAD = 50;
	private static final float FADE_STEP = 0.015F;
	private static final int FADE_LEAD_MIN = 45;
	private static final int FADE_LEAD_SPREAD = 16;

	private final int fadeLeadTicks;

	private FirewoodSmokeParticle(
			ClientLevel level,
			double x,
			double y,
			double z,
			double velocityX,
			double velocityY,
			double velocityZ,
			boolean signal,
			float grayTint,
			SpriteSet sprites,
			RandomSource providerRandom
	) {
		super(level, x, y, z, sprites.get(providerRandom));
		this.scale(3.0F);
		this.setSize(0.25F, 0.25F);
		this.gravity = 3.0E-6F;
		this.fadeLeadTicks = FADE_LEAD_MIN + this.random.nextInt(FADE_LEAD_SPREAD);
		this.xd = velocityX;
		this.yd = velocityY + this.random.nextFloat() / 500.0F;
		this.zd = velocityZ;
		if (signal) {
			this.lifetime = SIGNAL_LIFETIME_MIN + this.random.nextInt(SIGNAL_LIFETIME_SPREAD);
			this.age = 0;
			this.setAlpha(0.95F);
		} else {
			this.lifetime = COSY_LIFETIME_MIN + this.random.nextInt(COSY_LIFETIME_SPREAD);
			this.age = 0;
			this.setAlpha(0.9F);
		}
		this.setColor(grayTint, grayTint, grayTint);
	}

	@Override
	public void tick() {
		this.xo = this.x;
		this.yo = this.y;
		this.zo = this.z;
		if (this.age++ >= this.lifetime || this.alpha <= 0.0F) {
			this.remove();
			return;
		}

		this.xd += this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1.0F : -1.0F);
		this.zd += this.random.nextFloat() / 5000.0F * (this.random.nextBoolean() ? 1.0F : -1.0F);
		this.yd -= this.gravity;
		this.move(this.xd, this.yd, this.zd);
		if (this.age >= this.lifetime - this.fadeLeadTicks && this.alpha > 0.01F) {
			this.setAlpha(this.alpha - FADE_STEP);
		}
	}

	@Override
	protected Layer getLayer() {
		return Layer.TRANSLUCENT;
	}

	public static final class CosyProvider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public CosyProvider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(
				SimpleParticleType type,
				ClientLevel level,
				double x,
				double y,
				double z,
				double velocityX,
				double velocityY,
				double velocityZ,
				RandomSource random
		) {
			float grayTint = grayByType(type, 0.72F, 1.0F, 0.35F);
			return new FirewoodSmokeParticle(level, x, y, z, velocityX, velocityY, velocityZ, false, grayTint, this.sprites, random);
		}
	}

	public static final class SignalProvider implements ParticleProvider<SimpleParticleType> {
		private final SpriteSet sprites;

		public SignalProvider(SpriteSet sprites) {
			this.sprites = sprites;
		}

		@Override
		public Particle createParticle(
				SimpleParticleType type,
				ClientLevel level,
				double x,
				double y,
				double z,
				double velocityX,
				double velocityY,
				double velocityZ,
				RandomSource random
		) {
			float grayTint = grayByType(type, 0.76F, 1.0F, 0.40F);
			return new FirewoodSmokeParticle(level, x, y, z, velocityX, velocityY, velocityZ, true, grayTint, this.sprites, random);
		}
	}

	private static float grayByType(SimpleParticleType type, float light, float normal, float dark) {
		if (type == ModParticles.FIREWOOD_SMOKE_LIGHT || type == ModParticles.FIREWOOD_SIGNAL_SMOKE_LIGHT) {
			return light;
		}
		if (type == ModParticles.FIREWOOD_SMOKE_DARK || type == ModParticles.FIREWOOD_SIGNAL_SMOKE_DARK) {
			return dark;
		}
		return normal;
	}
}
