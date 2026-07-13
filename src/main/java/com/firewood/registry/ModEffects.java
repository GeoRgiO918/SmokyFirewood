package com.firewood.registry;

import com.firewood.Firewood;
import com.firewood.balance.FirewoodBalance;
import com.firewood.effect.SmokeInhalationMobEffect;
import com.firewood.effect.SmokescreenMobEffect;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffect;

public final class ModEffects {
	public static Holder.Reference<MobEffect> SMOKESCREEN;
	public static Holder.Reference<MobEffect> SMOKE_INHALATION;

	private ModEffects() {
	}

	public static void register() {
		SMOKESCREEN = registerEffect("smokescreen", new SmokescreenMobEffect());
		SMOKE_INHALATION = registerEffect("smoke_inhalation", new SmokeInhalationMobEffect());
	}

	private static Holder.Reference<MobEffect> registerEffect(String path, MobEffect effect) {
		ResourceKey<MobEffect> key = ResourceKey.create(
				Registries.MOB_EFFECT,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, path)
		);
		return Registry.registerForHolder(BuiltInRegistries.MOB_EFFECT, key, effect);
	}
}
