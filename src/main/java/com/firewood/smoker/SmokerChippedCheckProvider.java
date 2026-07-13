package com.firewood.smoker;

import com.firewood.recipe.ChippedSmokingRecipe;

import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;

public interface SmokerChippedCheckProvider {
	RecipeManager.CachedCheck<SingleRecipeInput, ChippedSmokingRecipe> firewood$getChippedSmokingCheck();
}
