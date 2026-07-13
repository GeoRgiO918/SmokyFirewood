package com.firewood.registry;

import com.firewood.Firewood;
import com.firewood.balance.FirewoodBalance;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.Potion;

public final class ModPotions {
	public static Holder.Reference<Potion> SMOKE;
	public static Holder.Reference<Potion> CARBON_MONOXIDE;

	private ModPotions() {
	}

	public static void register() {
		SMOKE = registerPotion(
				"smoke",
				new MobEffectInstance(
						ModEffects.SMOKESCREEN,
						FirewoodBalance.SMOKE_POTION_DURATION_TICKS,
						0,
						false,
						true,
						true
				)
		);
		CARBON_MONOXIDE = registerPotion(
				"carbon_monoxide",
				new MobEffectInstance(
						ModEffects.SMOKE_INHALATION,
						FirewoodBalance.CARBON_MONOXIDE_POTION_DURATION_TICKS,
						0,
						false,
						true,
						true
				)
		);
	}

	private static Holder.Reference<Potion> registerPotion(String path, MobEffectInstance effect) {
		ResourceKey<Potion> key = ResourceKey.create(
				Registries.POTION,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, path)
		);
		return Registry.registerForHolder(
				BuiltInRegistries.POTION,
				key,
				new Potion(path, effect)
		);
	}
}
