package com.firewood.mixin;

import com.firewood.recipe.ChippedSmokingRecipe;
import com.firewood.registry.ModRecipes;
import com.firewood.smoker.SmokerChippedCheckProvider;
import com.firewood.smoker.SmokerWoodChipsAccess;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SmokerBlockEntity.class)
public class SmokerBlockEntityMixin implements SmokerWoodChipsAccess, SmokerChippedCheckProvider {
	@Unique
	private static final String firewood$WOOD_CHIPS_TAG = "FirewoodWoodChips";

	@Unique
	private ItemStack firewood$woodChips = ItemStack.EMPTY;

	@Unique
	private RecipeManager.CachedCheck<SingleRecipeInput, ChippedSmokingRecipe> firewood$cachedChippedSmoking;

	@Override
	public ItemStack firewood$getWoodChips() {
		return firewood$woodChips;
	}

	@Override
	public void firewood$setWoodChips(ItemStack stack) {
		firewood$woodChips = stack.copy();
		SmokerBlockEntity smoker = (SmokerBlockEntity) (Object) this;
		if (smoker.hasLevel()) {
			smoker.setChanged();
		}
	}

	@Override
	public RecipeManager.CachedCheck<SingleRecipeInput, ChippedSmokingRecipe> firewood$getChippedSmokingCheck() {
		return firewood$cachedChippedSmoking;
	}

	@Inject(method = "<init>", at = @At("TAIL"))
	private void firewood$initChippedSmokingCheck(net.minecraft.core.BlockPos pos, net.minecraft.world.level.block.state.BlockState state, CallbackInfo ci) {
		firewood$cachedChippedSmoking = RecipeManager.createCheck(ModRecipes.CHIPPED_SMOKING);
	}
}
