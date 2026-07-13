package com.firewood.client;

import net.minecraft.core.BlockPos;

import java.util.function.Consumer;

/**
 * Set from the client initializer so common code can open the minigame without referencing client classes.
 */
public final class SplittingUiBridge {
	public static Consumer<BlockPos> OPEN_MINIGAME = pos -> {
	};

	private SplittingUiBridge() {
	}
}
