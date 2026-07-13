package com.firewood.recipe;

import net.minecraft.world.item.ItemStack;

/**
 * Temporary context for {@link ChippedSmokingRecipe#matches} during cached recipe lookup.
 */
public final class ChippedSmokingMatchContext {
	private static final ThreadLocal<ItemStack> CHIPS = new ThreadLocal<>();

	private ChippedSmokingMatchContext() {
	}

	public static void setChipStack(ItemStack chips) {
		CHIPS.set(chips);
	}

	public static void clear() {
		CHIPS.remove();
	}

	public static ItemStack getChipStack() {
		return CHIPS.get();
	}
}
