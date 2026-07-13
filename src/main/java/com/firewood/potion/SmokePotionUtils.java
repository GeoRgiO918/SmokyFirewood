package com.firewood.potion;

import com.firewood.registry.ModEffects;

import net.minecraft.core.Holder;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.alchemy.PotionContents;

public final class SmokePotionUtils {
	private SmokePotionUtils() {
	}

	public static boolean usesSmokeParticles(PotionContents contents) {
		for (MobEffectInstance instance : contents.getAllEffects()) {
			if (isSmokeRelatedEffect(instance.getEffect())) {
				return true;
			}
		}
		return false;
	}

	public static boolean isSmokeRelatedEffect(Holder<MobEffect> effect) {
		return effect.is(ModEffects.SMOKESCREEN) || effect.is(ModEffects.SMOKE_INHALATION);
	}
}
