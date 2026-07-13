package com.firewood.registry;

import com.firewood.Firewood;
import com.firewood.recipe.ChippedSmokingRecipe;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

public final class ModRecipes {
	public static RecipeType<ChippedSmokingRecipe> CHIPPED_SMOKING;
	public static RecipeSerializer<ChippedSmokingRecipe> CHIPPED_SMOKING_SERIALIZER;

	private ModRecipes() {
	}

	public static void register() {
		ResourceKey<RecipeType<?>> typeKey = ResourceKey.create(
				net.minecraft.core.registries.Registries.RECIPE_TYPE,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chipped_smoking")
		);
		CHIPPED_SMOKING = Registry.register(
				BuiltInRegistries.RECIPE_TYPE,
				typeKey,
				new RecipeType<ChippedSmokingRecipe>() {
					@Override
					public String toString() {
						return typeKey.identifier().toString();
					}
				}
		);

		ResourceKey<RecipeSerializer<?>> serializerKey = ResourceKey.create(
				net.minecraft.core.registries.Registries.RECIPE_SERIALIZER,
				Identifier.fromNamespaceAndPath(Firewood.MOD_ID, "chipped_smoking")
		);
		var streamCodec = ByteBufCodecs.fromCodecWithRegistries(ChippedSmokingRecipe.MAP_CODEC.codec());
		CHIPPED_SMOKING_SERIALIZER = Registry.register(
				BuiltInRegistries.RECIPE_SERIALIZER,
				serializerKey,
				new RecipeSerializer<>(ChippedSmokingRecipe.MAP_CODEC, streamCodec)
		);
	}
}
