package com.firewood.firewood;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class FirewoodStackHelper {
	private FirewoodStackHelper() {
	}

	public static boolean isStrippedLog(BlockState state) {
		Block b = state.getBlock();
		return b == Blocks.STRIPPED_OAK_LOG || b == Blocks.STRIPPED_SPRUCE_LOG || b == Blocks.STRIPPED_BIRCH_LOG
				|| b == Blocks.STRIPPED_JUNGLE_LOG || b == Blocks.STRIPPED_ACACIA_LOG || b == Blocks.STRIPPED_DARK_OAK_LOG
				|| b == Blocks.STRIPPED_MANGROVE_LOG || b == Blocks.STRIPPED_CHERRY_LOG || b == Blocks.STRIPPED_PALE_OAK_LOG;
	}
}
