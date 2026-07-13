package com.firewood.recipe;

import com.firewood.registry.ModRecipes;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeBookCategories;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Smoker recipe with a separate {@code chip} ingredient (extra UI slot).
 */
public class ChippedSmokingRecipe extends AbstractCookingRecipe {
	public static final MapCodec<ChippedSmokingRecipe> MAP_CODEC = RecordCodecBuilder.mapCodec(
			instance -> instance.group(
					Recipe.CommonInfo.MAP_CODEC.forGetter(r -> new Recipe.CommonInfo(r.showNotification())),
					AbstractCookingRecipe.CookingBookInfo.MAP_CODEC.forGetter(
							r -> new AbstractCookingRecipe.CookingBookInfo(r.category(), r.group())
					),
					Ingredient.CODEC.fieldOf("ingredient").forGetter(ChippedSmokingRecipe::ingredientForCodec),
					Ingredient.CODEC.fieldOf("chip").forGetter(ChippedSmokingRecipe::chipIngredient),
					ItemStackTemplate.CODEC.fieldOf("result").forGetter(ChippedSmokingRecipe::resultForCodec),
					Codec.FLOAT.fieldOf("experience").orElse(0.35f).forGetter(AbstractCookingRecipe::experience),
					Codec.INT.fieldOf("cookingtime").orElse(100).forGetter(AbstractCookingRecipe::cookingTime),
					Codec.INT.optionalFieldOf("chips_consumed", 1).forGetter(ChippedSmokingRecipe::chipsConsumed)
			).apply(instance, ChippedSmokingRecipe::new)
	);

	private final Ingredient chipIngredient;
	private final int chipsConsumed;

	public ChippedSmokingRecipe(
			Recipe.CommonInfo commonInfo,
			AbstractCookingRecipe.CookingBookInfo bookInfo,
			Ingredient ingredient,
			Ingredient chipIngredient,
			ItemStackTemplate result,
			float experience,
			int cookingTime,
			int chipsConsumed
	) {
		super(commonInfo, bookInfo, ingredient, result, experience, cookingTime);
		this.chipIngredient = chipIngredient;
		this.chipsConsumed = Math.max(1, chipsConsumed);
	}

	private Ingredient ingredientForCodec() {
		return input();
	}

	private ItemStackTemplate resultForCodec() {
		return result();
	}

	public Ingredient chipIngredient() {
		return chipIngredient;
	}

	public int chipsConsumed() {
		return chipsConsumed;
	}

	@Override
	public boolean matches(SingleRecipeInput input, Level level) {
		ItemStack chips = ChippedSmokingMatchContext.getChipStack();
		if (chips == null || chips.isEmpty()) {
			return false;
		}
		return matchesWithChips(input, chips, level);
	}

	public boolean matchesWithChips(SingleRecipeInput input, ItemStack chips, Level level) {
		if (chips.isEmpty()) {
			return false;
		}
		return super.matches(input, level) && chipIngredient.test(chips);
	}

	@Override
	public PlacementInfo placementInfo() {
		return PlacementInfo.create(List.of(input(), chipIngredient));
	}

	@Override
	protected net.minecraft.world.item.Item furnaceIcon() {
		return Items.SMOKER;
	}

	@Override
	public RecipeBookCategory recipeBookCategory() {
		return RecipeBookCategories.SMOKER_FOOD;
	}

	@Override
	public RecipeSerializer<? extends AbstractCookingRecipe> getSerializer() {
		return ModRecipes.CHIPPED_SMOKING_SERIALIZER;
	}

	@Override
	public net.minecraft.world.item.crafting.RecipeType<? extends AbstractCookingRecipe> getType() {
		return ModRecipes.CHIPPED_SMOKING;
	}
}
