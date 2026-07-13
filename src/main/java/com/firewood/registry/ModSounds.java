package com.firewood.registry;

import com.firewood.Firewood;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static SoundEvent WOOD_SPLIT;

	private ModSounds() {
	}

	public static void register() {
		Identifier id = Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "wood_split");
		WOOD_SPLIT = Registry.register(
				BuiltInRegistries.SOUND_EVENT,
				id,
				SoundEvent.createVariableRangeEvent(id)
		);
	}
}
