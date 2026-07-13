package com.firewood.registry;

import com.firewood.Firewood;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;
import net.minecraft.core.Registry;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

public final class ModParticles {
	public enum SmokeShade {
		BASE,
		DARK,
		MEGA_DARK
	}

	public static SimpleParticleType FIREWOOD_SMOKE_LIGHT;
	public static SimpleParticleType FIREWOOD_SMOKE;
	public static SimpleParticleType FIREWOOD_SMOKE_DARK;
	public static SimpleParticleType FIREWOOD_SIGNAL_SMOKE_LIGHT;
	public static SimpleParticleType FIREWOOD_SIGNAL_SMOKE;
	public static SimpleParticleType FIREWOOD_SIGNAL_SMOKE_DARK;

	private ModParticles() {
	}

	public static void register() {
		FIREWOOD_SMOKE_LIGHT = registerSimple("firewood_smoke_light");
		FIREWOOD_SMOKE = registerSimple("firewood_smoke");
		FIREWOOD_SMOKE_DARK = registerSimple("firewood_smoke_dark");
		FIREWOOD_SIGNAL_SMOKE_LIGHT = registerSimple("firewood_signal_smoke_light");
		FIREWOOD_SIGNAL_SMOKE = registerSimple("firewood_signal_smoke");
		FIREWOOD_SIGNAL_SMOKE_DARK = registerSimple("firewood_signal_smoke_dark");
	}

	public static SimpleParticleType smokeByIntensity(float smokeLoad, boolean signal) {
		return switch (smokeShadeByLoad(smokeLoad)) {
			case BASE -> signal ? FIREWOOD_SIGNAL_SMOKE : FIREWOOD_SMOKE;
			case DARK -> signal ? FIREWOOD_SIGNAL_SMOKE_LIGHT : FIREWOOD_SMOKE_LIGHT;
			case MEGA_DARK -> signal ? FIREWOOD_SIGNAL_SMOKE_DARK : FIREWOOD_SMOKE_DARK;
		};
	}

	public static SmokeShade smokeShadeByLoad(float smokeLoad) {
		if (smokeLoad >= 8.0F) {
			return SmokeShade.MEGA_DARK;
		}
		if (smokeLoad >= 4.0F) {
			return SmokeShade.DARK;
		}
		return SmokeShade.BASE;
	}

	private static SimpleParticleType registerSimple(String path) {
		return Registry.register(
				BuiltInRegistries.PARTICLE_TYPE,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, path),
				FabricParticleTypes.simple()
		);
	}
}
