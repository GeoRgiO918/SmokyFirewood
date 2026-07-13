package com.firewood.mixin;

import com.firewood.recipe.ChippedSmokingMatchContext;
import com.firewood.recipe.ChippedSmokingRecipe;
import com.firewood.smoker.SmokerChippedCheckProvider;
import com.firewood.smoker.SmokerWoodChipsAccess;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.SmokerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(AbstractFurnaceBlockEntity.class)
public abstract class AbstractFurnaceBlockEntityMixin {
	@Unique
	private static final String firewood$WOOD_CHIPS_TAG = "FirewoodWoodChips";

	@Unique
	private static final ThreadLocal<AbstractFurnaceBlockEntity> firewood$currentTickFurnace = new ThreadLocal<>();

	@Unique
	private RecipeHolder<ChippedSmokingRecipe> firewood$lastChippedRecipe;

	@SuppressWarnings("unchecked")
	@Unique
	private static Optional<RecipeHolder<?>> firewood$castRecipeHolderOptional(Optional<?> optional) {
		return (Optional<RecipeHolder<?>>) (Object) optional;
	}

	@Inject(method = "serverTick", at = @At("HEAD"))
	private static void firewood$pushCurrentFurnace(
			ServerLevel level,
			BlockPos pos,
			BlockState state,
			AbstractFurnaceBlockEntity blockEntity,
			CallbackInfo ci
	) {
		firewood$currentTickFurnace.set(blockEntity);
		((AbstractFurnaceBlockEntityMixin) (Object) blockEntity).firewood$lastChippedRecipe = null;
	}

	@Inject(method = "serverTick", at = @At("RETURN"))
	private static void firewood$popCurrentFurnace(
			ServerLevel level,
			BlockPos pos,
			BlockState state,
			AbstractFurnaceBlockEntity blockEntity,
			CallbackInfo ci
	) {
		firewood$currentTickFurnace.remove();
	}

	@Inject(method = "saveAdditional", at = @At("TAIL"))
	private void firewood$saveSmokerWoodChips(ValueOutput output, CallbackInfo ci) {
		AbstractFurnaceBlockEntity self = (AbstractFurnaceBlockEntity) (Object) this;
		if (!(self instanceof SmokerBlockEntity) || !(self instanceof SmokerWoodChipsAccess chipsAccess)) {
			return;
		}
		ItemStack stack = chipsAccess.firewood$getWoodChips();
		if (!stack.isEmpty()) {
			output.storeNullable(firewood$WOOD_CHIPS_TAG, ItemStack.CODEC, stack);
		}
	}

	@Inject(method = "loadAdditional", at = @At("TAIL"))
	private void firewood$loadSmokerWoodChips(ValueInput input, CallbackInfo ci) {
		AbstractFurnaceBlockEntity self = (AbstractFurnaceBlockEntity) (Object) this;
		if (!(self instanceof SmokerBlockEntity) || !(self instanceof SmokerWoodChipsAccess chipsAccess)) {
			return;
		}
		ItemStack chips = input.read(firewood$WOOD_CHIPS_TAG, ItemStack.CODEC).orElse(ItemStack.EMPTY);
		chipsAccess.firewood$setWoodChips(chips);
	}

	/**
	 * Prefer the mod's {@code chipped_smoking} recipe type when the smoker has wood chips so the result item comes from datapack,
	 * not from {@code minecraft:smoking} + post-processing.
	 */
	@Redirect(
			method = "serverTick",
			at = @At(
					value = "INVOKE",
					target = "Lnet/minecraft/world/item/crafting/RecipeManager$CachedCheck;getRecipeFor(Lnet/minecraft/world/item/crafting/RecipeInput;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional;"
			)
	)
	private static Optional<RecipeHolder<?>> firewood$redirectSmokerRecipeLookup(
			RecipeManager.CachedCheck<?, ?> cachedCheck,
			RecipeInput recipeInput,
			ServerLevel level
	) {
		SingleRecipeInput singleInput = (SingleRecipeInput) recipeInput;
		@SuppressWarnings("unchecked")
		RecipeManager.CachedCheck<SingleRecipeInput, ?> smokingCheck =
				(RecipeManager.CachedCheck<SingleRecipeInput, ?>) (Object) cachedCheck;
		AbstractFurnaceBlockEntity furnace = firewood$currentTickFurnace.get();
		AbstractFurnaceBlockEntityMixin self = (AbstractFurnaceBlockEntityMixin) (Object) furnace;
		self.firewood$lastChippedRecipe = null;

		if (furnace instanceof SmokerBlockEntity && furnace instanceof SmokerWoodChipsAccess chipsAccess) {
			ItemStack chipStack = chipsAccess.firewood$getWoodChips();
			if (!chipStack.isEmpty()) {
				if (furnace instanceof SmokerChippedCheckProvider chippedProvider) {
					ChippedSmokingMatchContext.setChipStack(chipStack);
					try {
						Optional<RecipeHolder<ChippedSmokingRecipe>> chipped = chippedProvider.firewood$getChippedSmokingCheck()
								.getRecipeFor(singleInput, level);
						if (chipped.isPresent()) {
							self.firewood$lastChippedRecipe = chipped.get();
							return Optional.of(chipped.get());
						}
					} finally {
						ChippedSmokingMatchContext.clear();
					}
				}
			}
		}
		return firewood$castRecipeHolderOptional(smokingCheck.getRecipeFor(singleInput, level));
	}

	@Inject(
			method = "serverTick",
			at = @At(
					value = "INVOKE",
					shift = At.Shift.AFTER,
					target = "Lnet/minecraft/world/level/block/entity/AbstractFurnaceBlockEntity;burn(Lnet/minecraft/core/NonNullList;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)V"
			)
	)
	private static void firewood$consumeWoodChipsAfterChippedCook(
			ServerLevel level,
			BlockPos pos,
			BlockState state,
			AbstractFurnaceBlockEntity blockEntity,
			CallbackInfo ci
	) {
		if (!(blockEntity instanceof SmokerWoodChipsAccess chipsAccess)) {
			return;
		}
		RecipeHolder<ChippedSmokingRecipe> chippedHolder = ((AbstractFurnaceBlockEntityMixin) (Object) blockEntity).firewood$lastChippedRecipe;
		if (chippedHolder == null) {
			return;
		}
		ItemStack chips = chipsAccess.firewood$getWoodChips();
		int toShrink = Math.min(chippedHolder.value().chipsConsumed(), chips.getCount());
		if (toShrink <= 0) {
			return;
		}
		chips.shrink(toShrink);
		chipsAccess.firewood$setWoodChips(chips);
		blockEntity.setChanged();
	}
}
